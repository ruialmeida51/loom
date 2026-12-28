package com.eyther.lumbridge.games.catrunner.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.LevelExplorer
import com.eyther.lumbridge.games.catrunner.domain.give
import com.eyther.lumbridge.games.catrunner.domain.level.LevelBuilder
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.StandKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.ThingKindDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.presentation.board.RunPictures
import com.eyther.lumbridge.games.catrunner.presentation.board.RunScene
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberCatSheet
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberPlaceSheet
import com.eyther.lumbridge.games.catrunner.presentation.text.runShouts
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameMusic
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import org.jetbrains.skia.EncodedImageFormat

private const val STEPS_PER_FRAME = 2
private const val FRAMES_MOST = 60 * 60 * 4
private const val LOADING_ROUNDS = 40
private const val LOADING_PAUSE = 50L
private const val LEVELS_TO_A_PLACE = 3

/** Plays a level in each place over the real board, and keeps a picture of all there is to see. */
class RunPicturesTest {
    private val taken = mutableSetOf<String>()

    @Test
    fun everyPlaceAndEverythingInItIsDrawn() {
        val levels = PlaceDomain.entries.indices.map { it * LEVELS_TO_A_PLACE + 1 }
        for (level in levels) play(level)

        val places = PlaceDomain.entries.flatMap { place ->
            listOf("place", "chase", "counts", "breaks").map { "$it-${place.name.lowercase()}" }
        }
        val things = ThingKindDomain.entries.map { "thing-${it.name.lowercase()}" }
        val stands = StandKindDomain.entries.map { "stand-${it.name.lowercase()}" }
        assertEquals(emptySet(), (places + things + stands).toSet() - taken)
    }

    private fun play(number: Int) {
        val level = LevelBuilder(number).build()
        val way = LevelExplorer(level).also { it.explore() }.wayHome
        val run = EscapeRun(level)
        var scene: RunScene? = null
        var frame by mutableStateOf(0)
        val stage = ImageComposeScene(width = 780, height = 1688, density = Density(2f)) {
            Board(run = run, player = Player(run, way), frame = { frame }, onScene = { scene = it })
        }
        repeat(LOADING_ROUNDS) {
            if (scene != null) return@repeat
            stage.render()
            Thread.sleep(LOADING_PAUSE)
        }
        val playing = checkNotNull(scene)
        // The board has to stay awake until the results can show.
        while (frame < FRAMES_MOST && playing.restsFor != Duration.INFINITE) {
            playing.onFrame(STEPS_PER_FRAME * FeelTuning.STEP)
            frame++
            for (name in shown(run)) take(name = name, stage = stage)
        }
        stage.close()
        assertTrue(run.isOver, "Level $number ends")
    }

    // Whatever is worth a picture right now.
    private fun shown(run: EscapeRun): List<String> = buildList {
        val place = run.level.place.name.lowercase()
        val near = run.cat.x + 50..run.cat.x + 150
        val things = run.level.things.filter { it.x in near && !run.isGone(it) }
        for (thing in things) add("thing-${thing.kind.name.lowercase()}")
        for (stand in run.level.houses + run.level.ledges) {
            if (stand.x in near) add("stand-${stand.kind.name.lowercase()}")
        }
        if (run.cat.x > run.level.lanterns.first() && things.any { it.kind.hurts }) {
            add("place-$place")
        }
        if (run.cat.x in run.level.chase && things.any { it.kind == ThingKindDomain.CRATE }) {
            add("chase-$place")
        }
        if (run.cat.slams) add("slam-$place")
        if (run.cat.dashing > 0) add("dash-$place")
        if (run.phase == RunPhaseDomain.ESCAPING) add("leap-$place")
        if (run.phase != RunPhaseDomain.HOME) return@buildList
        if (run.phaseSeconds > run.tale.pawAt) add("counts-$place")
        if (run.phaseSeconds > run.tale.fallsAt + 0.4f) add("breaks-$place")
    }

    private fun take(name: String, stage: ImageComposeScene) {
        if (!taken.add(name)) return
        val folder = System.getProperty("loom.screenshots.dir") ?: return
        val picture = stage.render().encodeToData(EncodedImageFormat.PNG) ?: return
        File(folder).mkdirs()
        File(folder, "games-cat-$name.png").writeBytes(picture.bytes)
    }

    /** Does again what the explorer found out. */
    private class Player(private val run: EscapeRun, way: LevelExplorer.Way) {
        private val inputs = ArrayDeque(way.inputs)
        private var steps = 0

        fun step() {
            while (inputs.isNotEmpty() && inputs.first().first <= steps) {
                run.give(inputs.removeFirst().second)
            }
            run.advance(FeelTuning.STEP)
            steps++
        }
    }

    @Composable
    private fun Board(
        run: EscapeRun,
        player: Player,
        frame: () -> Int,
        onScene: (scene: RunScene) -> Unit,
    ) {
        val sheet = rememberCatSheet() ?: return
        val placeSheet = rememberPlaceSheet(run.level.place) ?: return
        val letters = rememberBoardLetters()
        val shouts = runShouts(run.level.number)
        val scene = remember(sheet, placeSheet, letters, shouts) {
            RunScene(
                run = run,
                pictures = RunPictures(things = sheet, place = placeSheet),
                letters = letters,
                sounds = GameSounds { _, _, _ -> },
                music = GameMusic(),
                runner = RunnerDomain.BLACK_CAT,
                worn = null,
                paused = { false },
                shouts = { shouts },
                onAdvance = {
                    repeat(STEPS_PER_FRAME) { player.step() }
                    run.takeNews()
                },
                onPress = {},
                onRelease = {},
                onSwipeDown = {},
            )
        }
        onScene(scene)
        val area = PlayArea(top = 0f, bottom = 844f)
        BoardPicture(modifier = Modifier.fillMaxSize(), playArea = area) { shown ->
            frame()
            with(scene) { draw(shown) }
        }
    }
}
