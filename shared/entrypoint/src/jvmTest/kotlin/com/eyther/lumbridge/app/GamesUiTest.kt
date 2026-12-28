package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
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
import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GamesUiTest {

    @Test
    fun highScoresShowWhoIsBestAtHome() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openGames(theme = "LIGHT")
            onNodeWithTag("open_high_scores").performClick()
            awaitTag("high_scores")
            waitUntil(timeoutMillis = 10_000) {
                onAllNodesWithText("8340 points").fetchSemanticsNodes().isNotEmpty()
            }
            capture("games-high-scores")
            onNodeWithTag("high_scores").performScrollToNode(hasText("1204 m"))
            capture("games-high-scores-end")
        }

    @Test
    fun soundAndMusicAreTurnedOffAndStayOff() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openGames(theme = "DARK")
            capture("games-sound-dark")
            onNodeWithContentDescription("Turn sound off").performClick()
            onNodeWithContentDescription("Turn music off").performClick()
            waitUntil(timeoutMillis = 10_000) {
                onAllNodesWithContentDescription("Turn sound on")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            onNodeWithContentDescription("Turn music on").assertIsDisplayed()
            capture("games-silent-dark")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("open_current_picture")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("open_quiet_colours")
            onNodeWithContentDescription("Turn music on").assertIsDisplayed().performClick()
            onNodeWithContentDescription("Turn sound on").assertIsDisplayed().performClick()
        }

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
                    start = Offset(x = centerX * 0.8f, y = height * 0.83f),
                    end = Offset(x = centerX * 1.1f, y = height * 0.77f),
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
            onNodeWithTag("quiet_colours_gallery").performScrollToNode(hasTestTag("picture_rain"))
            onNodeWithTag("picture_rain").performScrollTo()
            waitForPictures()
            capture("games-hardest-dark")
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
                key = "game.${DemoHouseholdStore.USER}.quiet-colours.painted.island",
                value = (0 until PIECES_OF_ISLAND).joinToString(","),
            )
            openGames(theme = "LIGHT")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("quiet_colours_gallery")
            waitForPictures()
            onNodeWithTag("quiet_colours_gallery").performScrollToNode(hasTestTag("picture_island"))
            onNodeWithTag("picture_island").performClick()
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
            val saved = "game.${DemoHouseholdStore.USER}.quiet-colours.painted.island"
            PlatformStorage.put(key = saved, value = (1 until PIECES_OF_ISLAND).joinToString(","))
            PlatformStorage.put(
                key = "game.${DemoHouseholdStore.USER}.quiet-colours.last",
                value = "island",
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
    fun aDrawerOfTheButtonBoxIsPlayedToTheEnd() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = BOX_KEY, value = """{"drawer":7}""")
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
            onNodeWithTag("box_hint").performClick()
            waitForPictures()
            capture("games-box-hint")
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
            onNodeWithTag("box_hint").assertDoesNotExist()
            onNodeWithTag("box_next").performClick()
            mainClock.advanceTimeBy(1_000)
            capture("games-box-tins")
            onNodeWithTag("box_leave").performClick()
            awaitTag("box_open_bottomless")
            onNodeWithTag("box_open_bottomless").performClick()
            awaitTag("box_board")
            mainClock.advanceTimeBy(1_000)
            capture("games-box-bottomless")
        }

    @Test
    fun aLimitedDrawerThatRunsOutOpensAgain() {
        openDrawer("""{"drawer":3}""") {
            capture("games-box-limited")
            makeBoxMove()
        }
        val played = PlatformStorage.get(BOX_KEY).orEmpty()
        assertTrue(played.contains("\"swaps\":1,"), "The drawer keeps its first swap")
        openDrawer(played.replace(oldValue = "\"swaps\":1,", newValue = "\"swaps\":20,")) {
            makeBoxMove()
            onNodeWithTag("box_ran_out").assertExists()
            capture("games-box-ran-out")
            onNodeWithTag("box_try_again").performClick()
            mainClock.advanceTimeBy(1_000)
            onNodeWithTag("box_ran_out").assertDoesNotExist()
            capture("games-box-again")
        }
        for (drawer in SHOWN_DRAWERS) {
            openDrawer("""{"drawer":$drawer}""") {
                capture("games-box-$drawer")
                onNodeWithTag("box_leave").performClick()
                awaitTag("box_open_drawer")
                capture("games-box-shop-$drawer")
            }
        }
    }

    @Test
    fun theWorkroomOpensBehindTheFullShop() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = BOX_KEY, value = """{"drawer":19}""")
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_button_box"))
            onNodeWithTag("open_button_box").performClick()
            awaitTag("box_room_workroom")
            onNodeWithTag("box_room_workroom").assertIsSelected()
            waitForPictures()
            capture("games-box-workroom")
            onNodeWithTag("box_room_shop").performClick()
            onNodeWithTag("box_room_shop").assertIsSelected()
            waitForPictures()
            capture("games-box-workroom-shop")
        }

    private fun openDrawer(save: String, block: SkikoComposeUiTest.() -> Unit) =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = BOX_KEY, value = save)
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_button_box"))
            onNodeWithTag("open_button_box").performClick()
            awaitTag("box_open_drawer")
            onNodeWithTag("box_open_drawer").performClick()
            awaitTag("box_board")
            mainClock.advanceTimeBy(1_000)
            block()
        }

    private fun SkikoComposeUiTest.makeBoxMove() {
        onNodeWithTag("box_board").fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
            .single()
            .action()
        mainClock.advanceTimeBy(6_000)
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
            for (page in listOf("heroes", "rooms")) {
                onNodeWithTag("storm_open_$page").performScrollTo().performClick()
                awaitTag("storm_$page")
                capture("games-storm-$page")
                onNodeWithContentDescription("Back").performClick()
                awaitTag("storm_open_$page")
            }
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
    fun theFirstNightOfDustStormExplainsItself() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STORM_KEY, value = null)
            openGames(theme = "LIGHT")
            onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_dust_storm"))
            onNodeWithTag("open_dust_storm").performClick()
            awaitTag("storm_start")
            onNodeWithTag("storm_start").performClick()
            awaitTag("storm_board")
            mainClock.advanceTimeBy(600)
            capture("games-storm-first-walk")
            onNodeWithTag("storm_board").performTouchInput {
                down(center)
                moveBy(Offset(x = 60f, y = 0f))
            }
            mainClock.advanceTimeBy(1_200)
            capture("games-storm-first-fires")
            onNodeWithTag("storm_board").performTouchInput { up() }
        }

    @Test
    fun aNightOfDustStormStartsWithABadIdeaInTheKitchen() =
        dustStorm(name = "kitchen", night = STORM_KITCHEN) {
            awaitTag("storm_idea")
            capture("games-storm-idea")
            onAllNodesWithTag("storm_pick").onFirst().performClick()
            mainClock.advanceTimeBy(300)
            onNodeWithTag("storm_refuse").performClick()
            waitForIdle()
            capture("games-storm-refuse")
            onAllNodesWithTag("storm_pick").onFirst().performClick()
            mainClock.advanceTimeBy(300)
        }

    @Test
    fun dustStormGoesUpToTheAttic() = dustStorm(name = "attic", night = STORM_ATTIC)

    @Test
    fun dustStormGoesOutToTheGarden() = dustStorm(name = "garden", night = STORM_GARDEN)

    private fun dustStorm(
        name: String,
        night: String,
        start: SkikoComposeUiTest.() -> Unit = {},
    ) = runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
        PlatformStorage.put(
            key = STORM_KEY,
            value = """{"level":31,"cleared":900,"walksAlone":true,"night":$night}""",
        )
        openGames(theme = "LIGHT")
        onNodeWithTag("games_content").performScrollToNode(hasTestTag("open_dust_storm"))
        onNodeWithTag("open_dust_storm").performClick()
        awaitTag("storm_start")
        onNodeWithTag("storm_start").performClick()
        awaitTag("storm_board")
        start()
        playNight(seconds = 4)
        capture("games-storm-$name")
        playNight(seconds = 4)
        capture("games-storm-$name-later")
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
    fun upTheStairsShowsHowItIsPlayed() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = null)
            openStairs(theme = "LIGHT")
            capture("games-stairs-menu")
            onNodeWithTag("stairs_hero").performScrollTo().performClick()
            awaitTag("stairs_hero_duke")
            capture("games-stairs-heroes")
            onNodeWithTag("stairs_close").performClick()
            onNodeWithTag("stairs_trouble").performScrollTo().performClick()
            awaitTag("stairs_trouble_none")
            capture("games-stairs-trouble")
            onNodeWithTag("stairs_close").performClick()
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_start")
            capture("games-stairs-floor")
            onNodeWithTag("stairs_start").performClick()
            awaitTag("stairs_hand")
            mainClock.advanceTimeBy(800)
            capture("games-stairs-first-hand")
            onNodeWithTag("stairs_hands").performClick()
            awaitTag("stairs_hands_sheet")
            capture("games-stairs-hands")
            onNodeWithTag("stairs_deck_tab").performClick()
            capture("games-stairs-deck")
            onNodeWithTag("stairs_close").performClick()
            onNodeWithTag("stairs_leave").performClick()
            awaitTag("stairs_new")
            onNodeWithTag("stairs_new").performClick()
            capture("games-stairs-start-over")
            onNodeWithTag("dialog_dismiss").performClick()
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_hand")
        }

    @Test
    fun upTheStairsAddsUpAHandAndOpensTheShop() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = StairsSaves.fullHouse())
            openStairs(theme = "DARK")
            capture("games-stairs-menu-dark")
            onNodeWithTag("stairs_unlocks").performScrollTo().performClick()
            awaitTag("stairs_unlocks_content")
            capture("games-stairs-unlocks")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("stairs_go")
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_hand")
            pickFullHouse()
            onNodeWithTag("stairs_value")
                .assertContentDescriptionEquals("Full house. 81 points times 5")
            capture("games-stairs-picking")
            onNodeWithTag("stairs_charm_pepper").performClick()
            awaitTag("stairs_sell")
            capture("games-stairs-charm")
            onNodeWithTag("stairs_close").performClick()
            waitForIdle()
            mainClock.autoAdvance = false
            onNodeWithTag("stairs_play").performClick()
            passTime(2_300)
            capture("games-stairs-counting")
            onNodeWithTag("stairs_counting").performClick()
            passTime(350)
            capture("games-stairs-total")
            mainClock.autoAdvance = true
            awaitTag("stairs_collect")
            capture("games-stairs-paid")
            onNodeWithTag("stairs_collect").performClick()
            awaitTag("stairs_shop")
            capture("games-stairs-shop")
        }

    @Test
    fun upTheStairsSellsThingsBetweenTheStairs() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = StairsSaves.shop())
            openStairs(theme = "DARK")
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_shop")
            onNodeWithTag("stairs_sale_wooden_spoon").performScrollTo().performClick()
            awaitTag("stairs_buy")
            capture("games-stairs-buy")
            onNodeWithTag("stairs_buy").performClick()
            awaitTag("stairs_charm_wooden_spoon")
            capture("games-stairs-shop-bought")
            onNodeWithTag("stairs_go_up").performClick()
            awaitTag("stairs_start")
            capture("games-stairs-floor-big")
            onNodeWithTag("stairs_start").performClick()
            awaitTag("stairs_rule")
            mainClock.advanceTimeBy(800)
            capture("games-stairs-big")
        }

    @Test
    fun upTheStairsUnpacksAParcel() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = StairsSaves.parcel())
            openStairs(theme = "DARK")
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_parcel")
            onNodeWithTag("stairs_item_0").performClick()
            onNodeWithTag("stairs_keep").assertIsNotEnabled()
            onNodeWithTag("stairs_close").performClick()
            onNodeWithTag("stairs_card_31").performClick()
            capture("games-stairs-parcel")
            onNodeWithTag("stairs_item_0").performClick()
            capture("games-stairs-parcel-item")
            onNodeWithTag("stairs_keep").performClick()
            onNodeWithTag("stairs_leave_parcel").performClick()
            awaitTag("stairs_shop")
        }

    @Test
    fun upTheStairsEndsWhenTheHandsAreGone() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = STAIRS_KEY, value = StairsSaves.lastHand())
            openStairs(theme = "DARK")
            onNodeWithTag("stairs_go").performClick()
            awaitTag("stairs_hand")
            onNodeWithTag("stairs_card_41").performClick()
            onNodeWithTag("stairs_play").performClick()
            awaitTag("stairs_again")
            capture("games-stairs-over")
            onNodeWithTag("stairs_again").performClick()
            awaitTag("stairs_start")
        }

    @Test
    fun upTheStairsFitsASmallPhoneAndOneOnItsSide() {
        for ((name, size) in listOf("small" to Size(720f, 1280f), "wide" to Size(1600f, 720f))) {
            runSkikoComposeUiTest(size = size, density = Density(2f, fontScale = 1.3f)) {
                PlatformStorage.put(key = STAIRS_KEY, value = StairsSaves.fullHouse())
                openStairs(theme = "DARK")
                onNodeWithTag("stairs_go").performClick()
                awaitTag("stairs_hand")
                pickFullHouse()
                onNodeWithTag("stairs_play").assertIsDisplayed()
                capture("games-stairs-$name")
            }
        }
    }

    @Test
    fun upTheStairsSpeaksPortuguese() {
        val original = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("pt-PT"))
        try {
            runSkikoComposeUiTest(size = Size(720f, 1480f), density = Density(2f)) {
                PlatformStorage.put(key = STAIRS_KEY, value = StairsSaves.shop())
                openStairs(theme = "DARK")
                capture("games-stairs-menu-pt")
                onNodeWithTag("stairs_go").performClick()
                awaitTag("stairs_shop")
                capture("games-stairs-shop-pt")
                onNodeWithTag("stairs_go_up").performClick()
                awaitTag("stairs_start")
                capture("games-stairs-floor-pt")
                onNodeWithTag("stairs_start").performClick()
                awaitTag("stairs_rule")
                onNodeWithTag("stairs_hands").performClick()
                awaitTag("stairs_hands_sheet")
                capture("games-stairs-hands-pt")
            }
        } finally {
            Locale.setDefault(original)
        }
    }

    // Most of a card is under the next one, but never its corner.
    private fun SkikoComposeUiTest.pickFullHouse() {
        for (card in StairsSaves.FullHouse) {
            onNodeWithTag("stairs_card_$card").performTouchInput {
                click(Offset(x = width * 0.2f, y = height * 0.2f))
            }
        }
    }

    // Little by little, so that every step of what is counted gets drawn.
    private fun SkikoComposeUiTest.passTime(millis: Long) =
        repeat((millis / FRAME).toInt()) {
            mainClock.advanceTimeBy(FRAME)
            waitForIdle()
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
    fun sockMatchIsPlayedWithAScreenReader() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = SOCK_KEY, value = null)
            openGames(theme = "LIGHT")
            openGame(card = "open_sock_match", page = "sock_wash")
            onNodeWithTag("sock_wash").performClick()
            awaitTag("sock_board")
            var taken = 0
            while (onAllNodesWithTag("sock_results").fetchSemanticsNodes().isEmpty()) {
                assertTrue(taken++ < MOST_SOCKS, "The wash never finishes")
                val action = onNodeWithTag("sock_board").fetchSemanticsNode()
                    .config[SemanticsActions.CustomActions].single()
                runOnIdle { action.action() }
                mainClock.advanceTimeBy(300)
            }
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
    fun aShortLineThatComesDownOpensAgain() {
        openWash(number = 3) {
            capture("games-sock-short")
        }
        val played = PlatformStorage.get(SOCK_KEY).orEmpty()
        openWash(save = played.replace(oldValue = "\"loads\":1", newValue = FIVE_ON_THE_LINE)) {
            capture("games-sock-creaks")
            repeat(times = 2) { tapAllOver(tag = "sock_board") }
            mainClock.advanceTimeBy(1_500)
            onNodeWithTag("sock_line_fell").assertExists()
            capture("games-sock-fell")
            onNodeWithTag("sock_try_again").performClick()
            mainClock.advanceTimeBy(1_500)
            onNodeWithTag("sock_line_fell").assertDoesNotExist()
        }
        for (number in TRICK_WASHES) {
            openWash(number = number) { capture("games-sock-trick-$number") }
        }
    }

    private fun openWash(number: Int, block: SkikoComposeUiTest.() -> Unit) =
        openWash(save = """{"nextWash":$number}""", block = block)

    private fun openWash(save: String, block: SkikoComposeUiTest.() -> Unit) =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = SOCK_KEY, value = save)
            openGames(theme = "LIGHT")
            openGame(card = "open_sock_match", page = "sock_wash")
            onNodeWithTag("sock_wash").performClick()
            awaitTag("sock_board")
            mainClock.advanceTimeBy(1_500)
            block()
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
    fun theCatSpendsItsFishInTheShop() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            PlatformStorage.put(key = CAT_KEY, value = CAT_UNDER_WAY)
            openGames(theme = "DARK")
            openGame(card = "open_cat_runner", page = "cat_shop")
            capture("games-cat-front-dark")
            onNodeWithTag("cat_shop").performScrollTo().performClick()
            awaitTag("cat_shop_page")
            onNodeWithTag("upgrade_MAGNET").performClick()
            capture("games-cat-shop")
            onNodeWithTag("cat_runners").performClick()
            onNodeWithTag("runner_GRANNY").performClick()
            capture("games-cat-runners")
            onNodeWithTag("cat_disguises").performClick()
            onNodeWithTag("disguise_BOW").performClick()
            capture("games-cat-disguises")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("cat_run")
            onNodeWithTag("cat_run").performClick()
            awaitTag("cat_board")
            mainClock.advanceTimeBy(1_800)
            capture("games-cat-granny")
            onNodeWithTag("game_leave").performClick()
            awaitTag("cat_charges")
            onNodeWithTag("cat_charges").performScrollTo().performClick()
            awaitTag("cat_charges_page")
            capture("games-cat-charges")
        }

    @Test
    fun theCatShopKeepsItsWordsWithLargeText() =
        runSkikoComposeUiTest(
            size = Size(640f, 1136f),
            density = Density(density = 2f, fontScale = 2f),
        ) {
            PlatformStorage.put(key = CAT_KEY, value = CAT_UNDER_WAY)
            openGames(theme = "LIGHT")
            openGame(card = "open_cat_runner", page = "cat_run")
            capture("games-cat-front-large-text")
            onNodeWithTag("cat_shop").performScrollTo().performClick()
            awaitTag("cat_shop_page")
            onNodeWithTag("upgrade_MAGNET").performScrollTo().performClick()
            capture("games-cat-shop-large-text")
            onNodeWithTag("cat_runners").performScrollTo().performClick()
            onNodeWithTag("runner_GRANNY").performScrollTo()
            capture("games-cat-runners-large-text")
            onNodeWithContentDescription("Back").performClick()
            awaitTag("cat_run")
            onNodeWithTag("cat_run").performClick()
            awaitTag("cat_board")
            mainClock.advanceTimeBy(1_500)
            capture("games-cat-run-small")
        }

    @Test
    fun theCatRunsAcrossAWideScreen() =
        runSkikoComposeUiTest(size = Size(1720f, 824f), density = Density(2f)) {
            PlatformStorage.put(key = CAT_KEY, value = CAT_UNDER_WAY)
            openGames(theme = "LIGHT")
            openGame(card = "open_cat_runner", page = "cat_run")
            onNodeWithTag("cat_run").performClick()
            awaitTag("cat_board")
            mainClock.advanceTimeBy(1_500)
            capture("games-cat-run-wide")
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

    private companion object {
        const val STORM_KEY = "game.${DemoHouseholdStore.USER}.dust-storm"
        const val STORM_NIGHT = """{"hero":"MOSS","life":150,"seconds":505,"level":31,"crumbs":900,
            "weapons":[{"weapon":"SPINES","level":5,"evolved":true},
            {"weapon":"LIGHT","level":5,"evolved":true},
            {"weapon":"DUCKS","level":5,"evolved":true},
            {"weapon":"STEAM","level":4},{"weapon":"TOAST","level":5}],
            "items":{"MITTENS":2,"SPRING":3,"HONEY":2,"FAIRY_LIGHTS":2,"SPOON":2},
            "ideas":["FULL_MOON","MAGNETIC"],"thought":3,
            "bosses":2,"cleared":2600,"swaps":2,"refusals":1}"""
        const val STORM_KITCHEN = """{"hero":"FATIMA","life":300,"room":"KITCHEN","seconds":201,
            "level":17,"crumbs":0,"thought":1,"swaps":2,"refusals":1,"owed":1,"bosses":1,
            "weapons":[{"weapon":"FORKS","level":5},{"weapon":"PUDDLE","level":5},
            {"weapon":"ROBOT","level":4},{"weapon":"TORCH","level":3}],
            "items":{"RUBBER_BAND":1,"COFFEE":2}}"""
        const val STORM_ATTIC = """{"hero":"NUMBER_SIX","life":300,"room":"ATTIC","seconds":359,
            "level":25,"crumbs":0,"thought":3,"bosses":1,
            "weapons":[{"weapon":"TORCH","level":5,"evolved":true},{"weapon":"CUSHION","level":5},
            {"weapon":"HANGER","level":5}],"items":{"BATTERY":1,"CARDIGAN":2}}"""
        const val STORM_GARDEN = """{"hero":"LANDLORD","life":300,"room":"GARDEN","seconds":597,
            "level":40,"crumbs":0,"thought":3,"bosses":2,
            "weapons":[{"weapon":"HANGER","level":5,"evolved":true},
            {"weapon":"ALARM","level":5,"evolved":true},
            {"weapon":"CUSHION","level":5,"evolved":true},
            {"weapon":"PUDDLE","level":5,"evolved":true},
            {"weapon":"BROOM","level":5,"evolved":true}],
            "items":{"HONEY":3,"CARDIGAN":3,"SPOON":3}}"""
        const val STORM_SAVE = """{"buttons":384,"upgrades":{"ARMS":3,"VEST":2,"FEET":1,"NOT_YET":1},
            "longest":742,"cleared":5120,"chests":14,"level":31,"boxes":22,
            "lasted":{"LIVING_ROOM":742,"KITCHEN":402},"beaten":["BIG_BUN","LEFT_SOCK","DUKE"],
            "evolved":["SPINES","DUCKS","LIGHT"],"walksAlone":true,"night":$STORM_NIGHT}"""
        const val STORM_LAST_BREATH = """{"bright":true,"cleared":399,"night":{"hero":"MOSS","life":1,
            "seconds":230,"level":9,"crumbs":0,"weapons":[{"weapon":"SPINES","level":1}],"bosses":1,
            "cleared":310,"buttons":12}}"""
        val SHOWN_DRAWERS = listOf(6, 8, 10, 11, 14, 16, 25)
        const val BOX_KEY = "game.${DemoHouseholdStore.USER}.button-box"
        const val MOST_SOCKS = 200
        const val SOCK_KEY = "game.${DemoHouseholdStore.USER}.sock-match"
        val SOCKS_UNDER_WAY = """
            {"nextWash":10,"buttons":164,"mostFolds":212,"things":["FERN","RADIO","NEON_SIGN"],
            "drawer":{"STRIPES":5,"GHOSTS":8,"BATS":11,"PUMPKINS":14,"CATS":17,"FROGS":20,
            "DUCKS":3,"HEARTS":1},"rares":["TUXEDO","MUMMY","MERMAID","KNIGHT","GALAXY"]}
        """.trimIndent()
        val TRICK_WASHES = listOf(5, 8, 11)

        // One of each, so that nearly any sock brings the line down.
        val FIVE_ON_THE_LINE = listOf("HEARTS", "SAUCERS", "PIRATE", "FISH", "POPCORN")
            .mapIndexed { index, kind ->
                """{"id":${900 + index},"kind":"$kind","x":0,"y":0,"layer":0}"""
            }
            .joinToString(prefix = "\"loads\":1,\"line\":[", postfix = "]")
        const val CAT_KEY = "game.${DemoHouseholdStore.USER}.cat-runner"
        val CAT_UNDER_WAY = """
            {"fish":3386,"best":1204,"runs":41,"pigeons":17,"missions":[
            {"kind":"FAR","level":3},{"kind":"CLOSE","level":1},{"kind":"COMBO","level":1}],
            "nextMission":"PIGEONS","missionsDone":9,"disguises":["BOW","COSY"],"worn":"COSY",
            "loot":{"VASE":22,"GERANIUM":31,"GNOME":19,"URN":7,"PUMPKIN":9,"ROBOT":1}}
        """.trimIndent()
        const val LONGEST_RUN = 60
        const val PIECES_OF_ISLAND = 193
        const val DRAWING_ROUNDS = 6
        const val STAIRS_KEY = "game.${DemoHouseholdStore.USER}.up-the-stairs"
        const val FRAME = 50L
        const val DRAWING_PAUSE = 150L
    }
}
