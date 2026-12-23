package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
            openGames(theme = "LIGHT")
            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("quiet_colours_gallery")
            onNodeWithTag("quiet_colours_gallery").performScrollToNode(hasTestTag("picture_tea"))
            onNodeWithTag("picture_tea").performClick()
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
        const val PIECES_OF_TEATIME = 52
        const val DRAWING_ROUNDS = 6
        const val DRAWING_PAUSE = 150L
    }
}
