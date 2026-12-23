package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.data.local.PlatformStorage
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.time.Clock

@OptIn(ExperimentalTestApi::class)
class GamesUiTest {

    @Test
    fun aPictureOpensFromHouseAndIsColouredByDragging() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openGames(theme = "LIGHT")
            capture("games")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("open_current_picture")
            waitForPictures()
            capture("games-gallery")
            onNodeWithTag("open_current_picture").performClick()
            awaitTag("colour_1")
            waitForPictures()
            capture("games-painting")
            onNodeWithTag("quiet_colours_painting").performTouchInput {
                swipe(
                    start = Offset(x = centerX, y = height * 0.2f),
                    end = Offset(x = centerX * 1.6f, y = height * 0.24f),
                    durationMillis = 600,
                )
            }
            waitForPictures()
            capture("games-painted")
            onNodeWithContentDescription("Show me a hidden piece").performClick()
            waitForPictures()
            capture("games-hint")
            onNodeWithText("Whole picture").assertIsDisplayed().performClick()
            waitForPictures()
            onNodeWithText("Whole picture").assertDoesNotExist()
        }

    @Test
    fun patternsTurnSixAtATime() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openGames(theme = "DARK")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("quiet_colours_gallery")
            onNodeWithTag("quiet_colours_gallery").performScrollToNode(hasTestTag("open_patterns"))
            onNodeWithTag("open_patterns").performClick()
            awaitTag("picture_pattern-1")
            waitForPictures()
            capture("games-patterns-dark")
            onNodeWithTag("more_patterns").performClick()
            awaitTag("picture_pattern-7")
            onNodeWithTag("picture_pattern-7").performClick()
            awaitTag("colour_1")
            waitForPictures()
            capture("games-pattern-dark")
        }

    @Test
    fun aFinishedPictureCanBeWatchedAgainAndLeadsToTheNext() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(
                key = "game.${DemoHouseholdStore.USER}.quiet-colours.painted.tea",
                value = (0 until PIECES_OF_TEATIME).joinToString(","),
            )
            openGames(theme = "LIGHT")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("quiet_colours_gallery")
            waitForPictures()
            onNodeWithTag("quiet_colours_gallery").performScrollToNode(hasTestTag("picture_tea"))
            onNodeWithTag("picture_tea").performClick()
            awaitTag("next_picture")
            waitForPictures()
            capture("games-finished")
            onNodeWithText("Watch again").performClick()
            waitForPictures()
            onNodeWithText("Colour again").performClick()
            onNodeWithTag("confirm_start_over").assertIsDisplayed()
            capture("games-start-over")
            onNodeWithText("Keep").performClick()
            onNodeWithTag("next_picture").performClick()
            awaitTag("colour_1")
        }

    @Test
    fun aPhoneOnItsSideShowsTheFinishedPictureAndScreenReadersCanColour() =
        runSkikoComposeUiTest(size = Size(1480f, 680f), density = Density(2f)) {
            val saved = "game.${DemoHouseholdStore.USER}.quiet-colours.painted.tea"
            PlatformStorage.put(key = saved, value = (1 until PIECES_OF_TEATIME).joinToString(","))
            PlatformStorage.put(
                key = "game.${DemoHouseholdStore.USER}.quiet-colours.last",
                value = "tea",
            )
            openGames(theme = "LIGHT")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("quiet_colours_gallery")
            // The one that was started is on top, ready to carry on with.
            onNodeWithTag("open_current_picture").performScrollTo().performClick()
            waitForPictures()
            capture("games-on-its-side")
            val colourPiece = SemanticsMatcher("can colour a piece") { node ->
                node.config.getOrNull(SemanticsActions.CustomActions).orEmpty().any {
                    it.label == "Colour a piece"
                }
            }
            while (onAllNodes(colourPiece).fetchSemanticsNodes().isNotEmpty()) {
                onNode(colourPiece).fetchSemanticsNode()
                    .config[SemanticsActions.CustomActions]
                    .single()
                    .action()
                waitForPictures()
            }
            awaitTag("next_picture")
            waitForPictures()
            capture("games-finished-on-its-side")
        }

    @Test
    fun littleNestGuardPlaysFromTheStoryToABattle() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = NEST_KEY, value = null)
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_nest_guard"))
            capture("games-list")
            onNodeWithTag("open_nest_guard").performClick()
            awaitTag("nest_carry_on")
            capture("games-nest-new-house")
            onNodeWithTag("nest_carry_on").performScrollTo().performClick()
            awaitTag("nest_story")
            repeat(2) { onNodeWithTag("nest_story").performClick() }
            mainClock.advanceTimeBy(800)
            capture("games-nest-story")
            onNodeWithTag("nest_skip").performClick()
            awaitTag("nest_board")
            mainClock.advanceTimeBy(5_000)
            capture("games-nest-battle")
            onNodeWithTag("nest_level_moss").performClick()
            mainClock.advanceTimeBy(22_000)
            capture("games-nest-later")
            onNodeWithTag("nest_leave").performClick()
            awaitTag("nest_carry_on")
        }

    @Test
    fun littleNestGuardShowsAHouseWellUnderWay() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = NEST_KEY, value = nestUnderWay(climbing = false))
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_nest_guard"))
            onNodeWithTag("open_nest_guard").performClick()
            awaitTag("nest_carry_on")
            capture("games-nest-house")
            onNodeWithTag("nest_heroes").performScrollTo().performClick()
            awaitTag("nest_heroes_content")
            capture("games-nest-finds")
            onNodeWithTag("nest_tricks").performClick()
            capture("games-nest-tricks")
        }

    @Test
    fun littleNestGuardClimbsTheStairsInTheDark() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = NEST_KEY, value = nestUnderWay(climbing = true))
            openGames(theme = "DARK")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_nest_guard"))
            onNodeWithTag("open_nest_guard").performClick()
            awaitTag("nest_carry_on")
            capture("games-nest-house-dark")
            onNodeWithTag("nest_carry_on").performScrollTo().performClick()
            awaitTag("nest_board")
            mainClock.advanceTimeBy(6_000)
            capture("games-nest-stairs")
        }

    @Test
    fun sockMatchFoldsAWash() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = SOCK_KEY, value = null)
            openGames(theme = "LIGHT")
            openGame(card = "open_sock_match", page = "sock_wash")
            capture("games-sock-front")
            onNodeWithTag("sock_wash").performClick()
            awaitTag("sock_board")
            mainClock.advanceTimeBy(1_500)
            capture("games-sock-wash")
            onNodeWithTag("sock_helper_drum_ball").performClick()
            mainClock.advanceTimeBy(300)
            capture("games-sock-fold")
            onNodeWithTag("game_leave").performClick()
            awaitTag("sock_front")
            onNodeWithText("Carry on").assertIsDisplayed()
        }

    @Test
    fun sockMatchNamesSocksAndNeverRunsOut() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = SOCK_KEY, value = SOCKS_UNDER_WAY)
            openGames(theme = "DARK")
            openGame(card = "open_sock_match", page = "sock_drawer")
            capture("games-sock-front-dark")
            onNodeWithTag("sock_drawer").performScrollTo().performClick()
            awaitTag("sock_drawer_page")
            capture("games-sock-drawer")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("sock_things")
            onNodeWithTag("sock_things").performScrollTo().performClick()
            awaitTag("sock_things_page")
            capture("games-sock-things")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("sock_endless")
            onNodeWithTag("sock_endless").performScrollTo().performClick()
            awaitTag("sock_board")
            mainClock.advanceTimeBy(1_500)
            tapAllOver(tag = "sock_board")
            mainClock.advanceTimeBy(1_000)
            capture("games-sock-endless")
        }

    @Test
    fun tidyUpShowsBeforeAndAfter() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = TIDY_KEY, value = null)
            openGames(theme = "LIGHT")
            openGame(card = "open_tidy_up", page = "tidy_open")
            capture("games-tidy-front")
            onNodeWithTag("tidy_open").performClick()
            awaitTag("tidy_board")
            mainClock.advanceTimeBy(1_500)
            capture("games-tidy-messy")
            repeat(MOST_HELP_FROM_BRAM) {
                if (onAllNodesWithTag("tidy_next").fetchSemanticsNodes().isEmpty()) {
                    onNodeWithTag("tidy_bram").performClick()
                    mainClock.advanceTimeBy(2_500)
                }
            }
            capture("games-tidy-before-and-after")
            onNodeWithTag("tidy_next").performClick()
            mainClock.advanceTimeBy(1_500)
            onNodeWithTag("tidy_bram").assertIsDisplayed()
        }

    @Test
    fun tidyUpKeepsWhatWasFoundAndGoesOnForEver() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = TIDY_KEY, value = CUPBOARDS_UNDER_WAY)
            openGames(theme = "DARK")
            openGame(card = "open_tidy_up", page = "tidy_finds")
            capture("games-tidy-front-dark")
            onNodeWithTag("tidy_finds").performScrollTo().performClick()
            awaitTag("tidy_finds_page")
            capture("games-tidy-finds")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("tidy_open")
            onNodeWithTag("tidy_open").performClick()
            awaitTag("tidy_board")
            mainClock.advanceTimeBy(1_500)
            onNodeWithTag("tidy_bram").performClick()
            mainClock.advanceTimeBy(600)
            capture("games-tidy-arcade")
            onNodeWithTag("game_leave").performClick()
            awaitTag("tidy_wall")
            onNodeWithTag("tidy_wall").performScrollTo().performClick()
            awaitTag("tidy_board")
            mainClock.advanceTimeBy(1_500)
            capture("games-tidy-wall")
        }

    @Test
    fun theCatRunsUntilItIsCaught() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = CAT_KEY, value = null)
            openGames(theme = "LIGHT")
            openGame(card = "open_cat_runner", page = "cat_run")
            capture("games-cat-front")
            onNodeWithTag("cat_run").performClick()
            awaitTag("cat_board")
            mainClock.advanceTimeBy(1_500)
            capture("games-cat-run")
            repeat(LONGEST_RUN) {
                if (onAllNodesWithTag("cat_results").fetchSemanticsNodes().isEmpty()) {
                    mainClock.advanceTimeBy(1_000)
                }
            }
            capture("games-cat-results")
            onNodeWithTag("cat_again").performScrollTo().performClick()
            mainClock.advanceTimeBy(1_200)
            onNodeWithTag("cat_board").performTouchInput { click(center) }
            mainClock.advanceTimeBy(100)
            capture("games-cat-jump")
        }

    @Test
    fun theCatSpendsItsFishOnDisguises() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = CAT_KEY, value = CAT_UNDER_WAY)
            openGames(theme = "DARK")
            openGame(card = "open_cat_runner", page = "cat_disguises")
            onNodeWithTag("cat_disguises").performScrollTo().performClick()
            awaitTag("cat_disguises_page")
            onNodeWithTag("disguise_WITCH").performClick()
            capture("games-cat-disguises")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("cat_charges")
            capture("games-cat-front-dark")
            onNodeWithTag("cat_charges").performScrollTo().performClick()
            awaitTag("cat_charges_page")
            capture("games-cat-charges")
        }

    private fun SkikoComposeUiTest.openGame(card: String, page: String) {
        onNodeWithTag("games_content").performScrollToNode(hasTestTag(card))
        waitForPictures()
        capture("games-card-$card")
        onNodeWithTag(card).performClick()
        awaitTag(page)
    }

    private fun SkikoComposeUiTest.tapAllOver(tag: String) {
        for (down in listOf(0.28f, 0.42f, 0.55f, 0.66f)) {
            for (across in listOf(0.2f, 0.4f, 0.6f, 0.8f)) {
                onNodeWithTag(tag).performTouchInput {
                    click(Offset(x = width * across, y = height * down))
                }
                mainClock.advanceTimeBy(250)
            }
        }
    }

    private fun SkikoComposeUiTest.openGames(theme: String) {
        ThemePreferences.set(theme)
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_content").performScrollToNode(hasTestTag("open_games"))
        capture("games-house-$theme")
        onNodeWithTag("open_games").performClick()
        awaitTag("open_quiet_colours")
        waitForPictures()
    }

    private fun SkikoComposeUiTest.awaitTag(tag: String) =
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }

    // Pictures are drawn off the main thread, which the test clock does not wait for.
    private fun SkikoComposeUiTest.waitForPictures() {
        repeat(DRAWING_ROUNDS) {
            Thread.sleep(DRAWING_PAUSE)
            waitForIdle()
        }
    }

    private fun nestUnderWay(climbing: Boolean): String {
        val now = Clock.System.now().epochSeconds
        return """
            {"buttons":268,"team":["PIP","MOSS","WICK","BRAM"],"room":"LIVING_ROOM","wave":7,
            "heroes":{
            "PIP":{"level":7,"tricks":["ROLLING_BOIL","SCALDING"],"gear":["COSY"]},
            "MOSS":{"level":10,"tricks":["TWO_SPINES","GROWTH_SPURT"],"gear":["THIMBLE"]},
            "WICK":{"level":6,"tricks":["WARM_GLOW","NIGHT_LIGHT"]},
            "BRAM":{"level":6,"tricks":["STIFF_BRISTLES","DUSTPAN"]}},
            "found":["THIMBLE","COSY","BELL"],"fixes":["JAR"],"helpers":["LUNCH","SPINE"],
            "springCleans":1,"climb":{"floor":21,"best":26,"climbing":$climbing},
            "earnedUntil":$now}
        """.trimIndent()
    }

    private companion object {
        const val NEST_KEY = "game.${DemoHouseholdStore.USER}.nest-guard"
        const val SOCK_KEY = "game.${DemoHouseholdStore.USER}.sock-match"
        val SOCKS_UNDER_WAY = """
            {"nextWash":10,"buttons":164,"mostFolds":212,"things":["FERN","RADIO","NEON_SIGN"],
            "drawer":{"STRIPES":5,"GHOSTS":8,"BATS":11,"PUMPKINS":14,"CATS":17,"FROGS":20,
            "DUCKS":3,"HEARTS":1}}
        """.trimIndent()
        const val TIDY_KEY = "game.${DemoHouseholdStore.USER}.tidy-up"
        val CUPBOARDS_UNDER_WAY = """
            {"nextCupboard":5,"thingsPutRight":81,"wallLength":0,
            "finds":["DUCK","KEY","TOOTH","MUSIC","EYE"]}
        """.trimIndent()
        const val MOST_HELP_FROM_BRAM = 20
        const val CAT_KEY = "game.${DemoHouseholdStore.USER}.cat-runner"
        val CAT_UNDER_WAY = """
            {"fish":386,"best":1204,"runs":41,"pigeons":17,"missions":[
            {"kind":"FAR","level":3},{"kind":"CLOSE","level":1},{"kind":"COMBO","level":1}],
            "nextMission":"PIGEONS","missionsDone":9,"disguises":["BOW","COSY"],"worn":"COSY",
            "loot":{"VASE":22,"GERANIUM":31,"GNOME":19,"URN":7,"PUMPKIN":9,"ROBOT":1}}
        """.trimIndent()
        const val LONGEST_RUN = 60
        const val PIECES_OF_TEATIME = 52
        const val DRAWING_ROUNDS = 6
        const val DRAWING_PAUSE = 150L
    }
}
