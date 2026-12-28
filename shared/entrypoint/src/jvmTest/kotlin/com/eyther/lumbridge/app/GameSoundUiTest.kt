package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.data.local.PlatformStorage
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Everything that can be heard goes off from inside every game, on any phone. */
@OptIn(ExperimentalTestApi::class)
class GameSoundUiTest {

    @BeforeTest
    @AfterTest
    fun soundAndMusicAreOn() {
        for (key in listOf("sound", "music", "volumes")) PlatformStorage.put(key = keyOf(key), value = null)
    }

    @Test
    fun theSwitchFitsInQuietColours() = fits(Game.QUIET_COLOURS)

    @Test
    fun theSwitchFitsInDustStorm() = fits(Game.DUST_STORM)

    @Test
    fun theSwitchFitsInButtonBox() = fits(Game.BUTTON_BOX)

    @Test
    fun theSwitchFitsInButtonBoxWithoutABottom() = fits(Game.BOTTOMLESS_BOX)

    @Test
    fun theSwitchFitsInSockMatch() = fits(Game.SOCK_MATCH)

    @Test
    fun theSwitchFitsInTheCatDidIt() = fits(Game.CAT_RUNNER)

    @Test
    fun theSwitchFitsInUpTheStairs() = fits(Game.UP_THE_STAIRS)

    @Test
    fun theVolumesInAGameAreThoseOfTheGamesPage() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openGames()
            sound().performClick()
            awaitTag("music_volume")
            onNodeWithTag("music_volume")
                .performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
            capture("games-volumes")
            closeSheet()

            onNodeWithTag("open_quiet_colours").performClick()
            awaitTag("open_current_picture")
            sound().performClick()
            awaitTag("music_volume")
            assertEquals(0f, progressOf("music_volume"))
            assertTrue(progressOf("effects_volume") > 0f)
        }

    // Nothing may happen behind the volumes that somebody would want to see.
    @Test
    fun theNightWaitsWhileTheVolumesAreOpen() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openGames()
            play(Game.DUST_STORM)
            sound().performClick()
            awaitTag("music_volume")
            waitForIdle()
            val before = board(Game.DUST_STORM)
            mainClock.advanceTimeBy(2_000)
            assertTrue(before.contentEquals(board(Game.DUST_STORM)), "The night went on")
        }

    private fun fits(game: Game) {
        for (shape in Shape.entries) {
            soundAndMusicAreOn()
            fits(game = game, shape = shape)
        }
    }

    private fun fits(game: Game, shape: Shape) {
        val original = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag(shape.language))
        val pixels = Size(
            width = shape.width * shape.pixels,
            height = shape.height * shape.pixels,
        )
        val density = Density(density = shape.pixels, fontScale = shape.fontScale)
        try {
            runSkikoComposeUiTest(size = pixels, density = density) {
                openGames()
                play(game)
                capture("games-sound-${game.name.lowercase()}-${shape.name.lowercase()}")
                checkTopBar(where = "$game $shape")

                sound().assertContentDescriptionEquals(
                    if (shape.language == "pt-PT") "Som e música" else "Sound and music",
                )
                val heard = sound().captureToImage().toPixelMap().buffer
                sound().performClick()
                awaitTag("sound_on")
                capture("games-volumes-${game.name.lowercase()}-${shape.name.lowercase()}")
                onNodeWithTag("sound_on").performClick()
                closeSheet()
                // The board may be resting; the picture on the button has to change all the same.
                val muted = sound().captureToImage().toPixelMap().buffer
                assertFalse(heard.contentEquals(muted), "$game $shape: the icon stays")
                val saved = checkNotNull(PlatformStorage.get(keyOf("volumes")))
                assertTrue("\"on\":false" in saved, saved)
            }
        } finally {
            Locale.setDefault(original)
        }
    }

    private fun SkikoComposeUiTest.checkTopBar(where: String) {
        val screen = onAllNodes(isRoot()).onFirst().fetchSemanticsNode().boundsInRoot
        val sound = sound().assertIsDisplayed().fetchSemanticsNode()
        val place = sound.boundsInRoot
        val least = 44f * density.density
        assertTrue(place.width >= least && place.height >= least, "$where: small $place")
        assertTrue(place.right <= screen.right && place.top >= 0f, "$where: outside $place")

        val covered = onAllNodes(hasClickAction()).fetchSemanticsNodes()
            .filter { it.id != sound.id && !it.isAround(sound) }
            .filter { it.config.getOrNull(SemanticsActions.OnClick)?.label != null || it.isSmall() }
            .filter { it.boundsInRoot.overlaps(place) }
        assertTrue(covered.isEmpty(), "$where: covers ${covered.map { it.config }}")

        val cut = onAllNodes(hasLaidOutText, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.positionInRoot.y < TOP_BAR * density.density }
            .map { it to it.layout() }
            .filter { (_, text) -> text.layoutInput.text.any(Char::isDigit) }
            .filter { (node, text) -> text.isCut() || node.boundsInRoot.width < node.size.width }
            .map { (_, text) -> text.layoutInput.text.text }
        assertTrue(cut.isEmpty(), "$where: cuts $cut")
    }

    // A board takes taps all over and lies under everything.
    private fun SemanticsNode.isSmall(): Boolean = size.height < BOARD * layoutInfo.density.density

    private fun SemanticsNode.isAround(other: SemanticsNode): Boolean =
        generateSequence(other.parent) { it.parent }.any { it.id == id }

    private fun SemanticsNode.layout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first()
    }

    private fun TextLayoutResult.isCut(): Boolean =
        lineCount > 1 || multiParagraph.intrinsics.maxIntrinsicWidth > size.width + 1

    private fun SkikoComposeUiTest.play(game: Game) {
        PlatformStorage.put(key = keyOf(game.key), value = game.save)
        onNodeWithTag("games_content").performScrollToNode(hasTestTag(game.card))
        onNodeWithTag(game.card).performClick()
        awaitTag(game.start)
        val start = onNodeWithTag(game.start)
        // Only some of the pages before a game scroll.
        runCatching { start.performScrollTo() }
        start.performClick()
        awaitTag(game.board)
        repeat(DRAWING_ROUNDS) {
            Thread.sleep(DRAWING_PAUSE)
            mainClock.advanceTimeBy(100)
        }
    }

    private fun SkikoComposeUiTest.openGames() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_content").performScrollToNode(hasTestTag("open_games"))
        onNodeWithTag("open_games").performClick()
        awaitTag("games_content")
    }

    private fun SkikoComposeUiTest.sound() = onNodeWithTag("game_sound")

    private fun SkikoComposeUiTest.awaitTag(tag: String) =
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }

    private fun SkikoComposeUiTest.closeSheet() {
        onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.Dismiss))
            .performSemanticsAction(SemanticsActions.Dismiss)
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty()
        }
    }

    private fun SkikoComposeUiTest.progressOf(tag: String): Float =
        onNodeWithTag(tag).fetchSemanticsNode()
            .config[SemanticsProperties.ProgressBarRangeInfo]
            .current

    private fun SkikoComposeUiTest.board(game: Game): IntArray =
        onNodeWithTag(game.board).captureToImage().toPixelMap().buffer

    private enum class Shape(
        val width: Float,
        val height: Float,
        val pixels: Float,
        val fontScale: Float,
        val language: String,
    ) {
        PHONE(width = 412f, height = 860f, pixels = 1f, fontScale = 1f, language = "en-GB"),
        SMALL(width = 320f, height = 640f, pixels = 2f, fontScale = 1.3f, language = "pt-PT"),
        SIDEWAYS(width = 640f, height = 320f, pixels = 2f, fontScale = 1.3f, language = "en-GB"),
    }

    private enum class Game(
        val key: String,
        val card: String,
        val start: String,
        val board: String,
        val save: String? = null,
    ) {
        QUIET_COLOURS(
            key = "quiet-colours",
            card = "open_quiet_colours",
            start = "open_current_picture",
            board = "colour_1",
        ),
        DUST_STORM(
            key = "dust-storm",
            card = "open_dust_storm",
            start = "storm_start",
            board = "storm_board",
            save = """{"night":{"hero":"MOSS","life":150,"seconds":505,"level":31,"crumbs":90,
                "weapons":[{"weapon":"SPINES","level":1}],"bosses":2,"cleared":310,
                "buttons":1284}}""",
        ),
        BUTTON_BOX(
            key = "button-box",
            card = "open_button_box",
            start = "box_open_drawer",
            board = "box_board",
            save = """{"drawer":23}""",
        ),
        BOTTOMLESS_BOX(
            key = "button-box",
            card = "open_button_box",
            start = "box_open_bottomless",
            board = "box_board",
            save = """{"drawer":23}""",
        ),
        SOCK_MATCH(
            key = "sock-match",
            card = "open_sock_match",
            start = "sock_wash",
            board = "sock_board",
            save = """{"nextWash":128}""",
        ),
        CAT_RUNNER(
            key = "cat-runner-levels",
            card = "open_cat_runner",
            start = "cat_run",
            board = "cat_board",
        ),
        UP_THE_STAIRS(
            key = "up-the-stairs",
            card = "open_up_the_stairs",
            start = "stairs_go",
            board = "stairs_hand",
            save = StairsSaves.fullHouse(),
        ),
    }

    private companion object {
        const val TOP_BAR = 56f
        const val BOARD = 120f
        const val DRAWING_ROUNDS = 4
        const val DRAWING_PAUSE = 150L

        val hasLaidOutText = SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)

        fun keyOf(name: String): String = "game.${DemoHouseholdStore.USER}.$name"
    }
}
