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
import androidx.compose.ui.test.onFirst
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
import kotlin.test.assertTrue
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
    fun aDrawerOfTheButtonBoxIsPlayedToTheEnd() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = BOX_KEY, value = """{"drawer":3}""")
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_button_box"))
            capture("games-list-box")
            onNodeWithTag("open_button_box").performClick()
            awaitTag("box_open_drawer")
            capture("games-box")
            onNodeWithTag("box_open_drawer").performClick()
            awaitTag("box_board")
            mainClock.advanceTimeBy(1_000)
            capture("games-box-drawer")
            var moves = 0
            while (onAllNodesWithTag("box_done").fetchSemanticsNodes().isEmpty()) {
                assertTrue(moves++ < 120, "The drawer never ends")
                onNodeWithTag("box_board").fetchSemanticsNode()
                    .config[SemanticsActions.CustomActions]
                    .single()
                    .action()
                mainClock.advanceTimeBy(400)
                if (moves == 4) capture("games-box-move")
                mainClock.advanceTimeBy(2_000)
            }
            capture("games-box-done")
            onNodeWithTag("box_next").performClick()
            mainClock.advanceTimeBy(1_000)
            capture("games-box-spooky")
            onNodeWithTag("box_leave").performClick()
            awaitTag("box_open_bottomless")
            onNodeWithTag("box_open_bottomless").performClick()
            awaitTag("box_board")
            mainClock.advanceTimeBy(1_000)
            capture("games-box-bottomless")
        }

    @Test
    fun aNightOfDustStormWalksItself() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STORM_KEY, value = STORM_SAVE)
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_dust_storm"))
            capture("games-list-storm")
            onNodeWithTag("open_dust_storm").performClick()
            awaitTag("storm_start")
            capture("games-storm")
            onNodeWithTag("storm_open_shop").performScrollTo().performClick()
            awaitTag("storm_shop")
            capture("games-storm-shop")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("storm_open_finds")
            onNodeWithTag("storm_open_finds").performScrollTo().performClick()
            awaitTag("storm_finds")
            capture("games-storm-finds")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("storm_start")
            onNodeWithTag("storm_start").performClick()
            awaitTag("storm_board")
            playNight(seconds = 6)
            capture("games-storm-night")
            onNodeWithTag("storm_pause_button").performClick()
            awaitTag("storm_pause")
            capture("games-storm-pause")
            onNodeWithTag("storm_leave").performClick()
            awaitTag("storm_start")
            assertTrue(PlatformStorage.get(STORM_KEY).orEmpty().contains("night"))
        }

    @Test
    fun aNightOfDustStormEndsUnderTheSofa() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STORM_KEY, value = STORM_LAST_BREATH)
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_dust_storm"))
            onNodeWithTag("open_dust_storm").performClick()
            awaitTag("storm_start")
            capture("games-storm-bright")
            onNodeWithTag("storm_start").performClick()
            awaitTag("storm_board")
            var steps = 0
            while (onAllNodesWithTag("storm_over").fetchSemanticsNodes().isEmpty()) {
                assertTrue(steps++ < 60, "Nothing ever reaches the hero")
                mainClock.advanceTimeBy(500)
                if (steps == 1) capture("games-storm-bright-night")
            }
            capture("games-storm-over")
            onNodeWithTag("storm_again").performClick()
            waitForIdle()
            onNodeWithTag("storm_pause_button").assertExists()
        }

    // Takes whatever is offered, so the night goes on.
    private fun SkikoComposeUiTest.playNight(seconds: Int) {
        repeat(seconds * 5) {
            mainClock.advanceTimeBy(200)
            if (onAllNodesWithTag("storm_pick").fetchSemanticsNodes().isNotEmpty()) {
                capture("games-storm-level")
                onAllNodesWithTag("storm_pick").onFirst().performClick()
            }
            if (onAllNodesWithTag("storm_chest_close").fetchSemanticsNodes().isNotEmpty()) {
                mainClock.advanceTimeBy(3_000)
                capture("games-storm-chest")
                onNodeWithTag("storm_chest_close").performClick()
            }
        }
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
    fun upTheStairsClimbsFromTheDoorsIntoAFight() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = null)
            openStairs(theme = "LIGHT")
            capture("games-stairs-menu")
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_door_1")
            mainClock.advanceTimeBy(500)
            capture("games-stairs-doors")
            onNodeWithTag("stairs_door_1").performClick()
            awaitTag("stairs_fight")
            mainClock.advanceTimeBy(1_500)
            capture("games-stairs-fight")
            tapMiddleCard()
            mainClock.advanceTimeBy(200)
            capture("games-stairs-card")
            tapMiddleCard()
            mainClock.advanceTimeBy(500)
            capture("games-stairs-played")
            onNodeWithTag("stairs_end_turn").performClick()
            mainClock.advanceTimeBy(700)
            capture("games-stairs-their-turn")
            onNodeWithTag("stairs_pause").performClick()
            onNodeWithTag("stairs_stop").performClick()
            awaitTag("stairs_new")
            onNodeWithTag("stairs_new").performClick()
            capture("games-stairs-start-over")
            onNodeWithTag("dialog_dismiss").performClick()
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_door_1")
        }

    @Test
    fun upTheStairsMeetsItsRoomsAndItsFirstBossInTheDark() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = stairsUnderWay())
            openStairs(theme = "DARK")
            capture("games-stairs-menu-dark")
            onNodeWithTag("stairs_unlocks").performScrollTo().performClick()
            awaitTag("stairs_unlocks_content")
            capture("games-stairs-unlocks")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("stairs_go")
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_door_1")
            onNodeWithTag("stairs_door_1").performClick()
            awaitTag("stairs_drink")
            capture("games-stairs-tea")
            onNodeWithTag("stairs_drink").performClick()
            awaitTag("stairs_door_2")
            onNodeWithTag("stairs_door_2").performClick()
            awaitTag("stairs_leave_room")
            capture("games-stairs-swaps")
            onNodeWithTag("stairs_leave_room").performClick()
            awaitTag("stairs_doors")
            mainClock.advanceTimeBy(500)
            capture("games-stairs-boss-door")
            onNodeWithTag("stairs_door_1").performClick()
            awaitTag("stairs_fight")
            mainClock.advanceTimeBy(1_500)
            capture("games-stairs-boss")
            onNodeWithTag("stairs_cards").performClick()
            awaitTag("stairs_cards_close")
            capture("games-stairs-deck")
        }

    @Test
    fun warOfTheShedsIsFoughtFromTheMenu() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = SHEDS_KEY, value = null)
            openSheds(theme = "LIGHT")
            capture("games-sheds-menu")
            onNodeWithTag("shed_feud_squabble").performClick()
            awaitTag("shed_board")
            mainClock.advanceTimeBy(600)
            capture("games-sheds-start")
            repeat(2) { onNodeWithTag("shed_send_quick").performClick() }
            onNodeWithTag("shed_send_far").performClick()
            mainClock.advanceTimeBy(9_000)
            capture("games-sheds-battle")
            onNodeWithTag("shed_leave").performClick()
            awaitTag("shed_carry_on")
            onNodeWithTag("shed_feud_war").performScrollTo().performClick()
            capture("games-sheds-start-over")
            onNodeWithTag("dialog_dismiss").performClick()
            onNodeWithTag("shed_carry_on").performScrollTo().performClick()
            awaitTag("shed_board")
        }

    @Test
    fun theWholeStreetWantsTheLadderInTheDark() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = SHEDS_KEY, value = SHEDS_DOWN_THE_STREET)
            openSheds(theme = "DARK")
            onNodeWithTag("shed_street").performScrollTo()
            capture("games-sheds-menu-dark")
            onNodeWithTag("shed_street").performClick()
            awaitTag("shed_board")
            repeat(2) { onNodeWithTag("shed_send_big").performClick() }
            onNodeWithTag("shed_send_far").performClick()
            onNodeWithTag("shed_send_quick").performClick()
            mainClock.advanceTimeBy(14_000)
            capture("games-sheds-street")
            onNodeWithTag("shed_age").performClick()
            mainClock.advanceTimeBy(600)
            capture("games-sheds-new-age")
        }

    private fun SkikoComposeUiTest.openSheds(theme: String) {
        openGames(theme = theme)
        onNodeWithTag("games_content")
            .performScrollToNode(hasTestTag("open_war_of_the_sheds"))
        waitForPictures()
        capture("games-list-sheds")
        onNodeWithTag("open_war_of_the_sheds").performClick()
        awaitTag("shed_menu_content")
        waitForPictures()
    }

    private fun SkikoComposeUiTest.openStairs(theme: String) {
        openGames(theme = theme)
        onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_up_the_stairs"))
        waitForPictures()
        capture("games-list-stairs")
        onNodeWithTag("open_up_the_stairs").performClick()
        awaitTag("stairs_menu")
        waitForPictures()
    }

    private fun SkikoComposeUiTest.tapMiddleCard() =
        onNodeWithTag("stairs_fight").performTouchInput {
            click(Offset(x = centerX, y = height * CARDS_AT))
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

    private fun stairsUnderWay(): String {
        val deck = listOf("POKE", "POKE", "NEEDLES", "CACTUS_HUG", "KETTLE_SONG", "SWISH", "POUR")
            .joinToString(",") { """{"card":"$it","sharp":${it == "POKE"}}""" }
        return """
            {"hero":"MOSS","unlocked":["PIP","PAPER_CLIP"],"best":21,"beaten":18,"bosses":3,
            "highestMultiplier":7,"hardestHit":212,"keepsakesFound":9,"wins":2,"creaks":2,
            "climb":{"hero":"MOSS","seed":5,"life":41,"mostLife":70,"deck":[$deck],
            "rooms":[["PLAIN","PLAIN","PLAIN"],["BREATHING","COFFIN","PLAIN"],
            ["WORKBENCH","TEA","AJAR"],["PLAIN","BREATHING","SWAP_TABLE"]],
            "path":[1,1],"keepsakes":["SKELETON_KEY","ARCADE_TOKEN","GHOST_PEPPER"],
            "buttons":140,"stairs":2}}
        """.trimIndent()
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
        const val STORM_KEY = "game.${DemoHouseholdStore.USER}.dust-storm"
        const val STORM_NIGHT = """{"hero":"MOSS","life":150,"seconds":505,"level":31,"crumbs":900,
            "weapons":[{"weapon":"SPINES","level":5,"evolved":true},
            {"weapon":"LIGHT","level":5,"evolved":true},
            {"weapon":"DUCKS","level":5,"evolved":true},
            {"weapon":"STEAM","level":4},{"weapon":"TOAST","level":5}],
            "items":{"MITTENS":2,"SPRING":3,"HONEY":2,"FAIRY_LIGHTS":2,"SPOON":2},
            "bosses":2,"cleared":2600,"swaps":2}"""
        const val STORM_SAVE = """{"buttons":384,"upgrades":{"ARMS":3,"VEST":2,"FEET":1,"NOT_YET":1},
            "longest":742,"cleared":5120,"chests":14,"beaten":["BIG_BUN","LEFT_SOCK"],
            "evolved":["SPINES","DUCKS","LIGHT"],"walksAlone":true,"night":$STORM_NIGHT}"""
        const val STORM_LAST_BREATH = """{"bright":true,"cleared":399,"night":{"hero":"MOSS","life":1,
            "seconds":230,"level":9,"crumbs":0,"weapons":[{"weapon":"SPINES","level":1}],"bosses":1,
            "cleared":310,"buttons":12}}"""
        const val BOX_KEY = "game.${DemoHouseholdStore.USER}.button-box"
        const val PIECES_OF_TEATIME = 52
        const val DRAWING_ROUNDS = 6
        const val STAIRS_KEY = "game.${DemoHouseholdStore.USER}.up-the-stairs"
        const val SHEDS_KEY = "game.${DemoHouseholdStore.USER}.war-of-the-sheds"
        const val SHEDS_DOWN_THE_STREET = """
            {"wins":{"SQUABBLE":2,"FEUD":1},"quickest":{"SQUABBLE":247,"FEUD":391},"bestStreet":3,
            "street":{"number":3,"age":"PAWS","coins":2600,"experience":1600,
            "turrets":["PAWS","HAUNT"],"places":2,"lifePart":0.8}}
        """
        const val CARDS_AT = 0.9f
        const val DRAWING_PAUSE = 150L
    }
}
