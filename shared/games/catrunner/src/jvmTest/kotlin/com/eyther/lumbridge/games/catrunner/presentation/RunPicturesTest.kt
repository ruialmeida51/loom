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
import com.eyther.lumbridge.games.catrunner.domain.PersonBot
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.model.ObstacleKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.board.RunPictures
import com.eyther.lumbridge.games.catrunner.presentation.board.RunScene
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberCatSheet
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberPlaceSheet
import com.eyther.lumbridge.games.catrunner.presentation.text.runShouts
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.skia.EncodedImageFormat

private const val FURTHEST = 620
private const val STEPS_PER_FRAME = 2
private const val FRAMES_MOST = 60 * 60 * 3
private const val LOADING_ROUNDS = 40
private const val LOADING_PAUSE = 50L

/** Plays one run in each place over the real board, and keeps a picture of all there is to see. */
class RunPicturesTest {
    private val taken = mutableSetOf<String>()

    @Test
    fun everyPlacePowerAndChaseIsDrawn() {
        for (place in PlaceDomain.entries) play(place)

        val places = PlaceDomain.entries.flatMap { place ->
            listOf("place", "chase", "fatima").map { "$it-${place.name.lowercase()}" }
        }
        val powers = PowerDomain.entries.map { "power-${it.name.lowercase()}" }
        val steps = RoofKindDomain.entries.map { "step-${it.name.lowercase()}" }
        val things = ObstacleKindDomain.entries.map { "thing-${it.name.lowercase()}" }
        assertEquals(emptySet(), (places + powers + steps + things).toSet() - taken)
    }

    private fun play(place: PlaceDomain) {
        val seed = generateSequence(1) { it + 1 }.first { getsFarEnough(it, place) }
        val run = RoofRun(seed = seed, place = place)
        val bot = PersonBot(run = run, seed = seed, misses = 0f, late = 0f)
        var scene: RunScene? = null
        var frame by mutableStateOf(0)
        val stage = ImageComposeScene(width = 780, height = 1688, density = Density(2f)) {
            Board(run = run, bot = bot, frame = { frame }, onScene = { scene = it })
        }
        repeat(LOADING_ROUNDS) {
            if (scene != null) return@repeat
            stage.render()
            Thread.sleep(LOADING_PAUSE)
        }
        val playing = checkNotNull(scene)
        while (frame < FRAMES_MOST && run.counts.metres < FURTHEST) {
            playing.onFrame(STEPS_PER_FRAME * RunTuning.STEP)
            frame++
            for (name in shown(run)) take(name = name, stage = stage)
        }
        stage.close()
    }

    // Whatever is worth a picture right now.
    private fun shown(run: RoofRun): List<String> = buildList {
        val place = run.place.name.lowercase()
        val ahead = run.roofs.flatMap { it.obstacles }.filter { it.x - run.cat.x in 60f..200f }
        if (run.counts.metres < 6) add("arrive-$place")
        if (run.counts.metres > 40 && ahead.isNotEmpty()) add("place-$place")
        if (run.counts.metres > 60 && ahead.any { it.x - run.cat.x < 74 }) add("near-$place")
        if (!run.cat.onRoof && run.counts.metres > 50) add("jump-$place")
        for (obstacle in ahead) add("thing-${obstacle.kind.name.lowercase()}")
        for (power in run.powers) {
            if (power.lasts - power.left > 1.6f) add("power-${power.power.name.lowercase()}")
        }
        if (run.chase != null && ahead.any { it.kind == ObstacleKindDomain.CRATE }) {
            add("chase-$place")
        }
        if (run.chase != null && run.roofs.any { roof -> roof.obstacles.any { it.passed } }) {
            add("fatima-$place")
        }
        for (kind in RoofKindDomain.entries) {
            val isNear = run.roofs.any { roof ->
                roof.kind == kind && roof.middle - run.cat.x in 60f..160f
            }
            if (isNear) add("step-${kind.name.lowercase()}")
        }
    }

    private fun take(name: String, stage: ImageComposeScene) {
        if (!taken.add(name)) return
        val folder = System.getProperty("loom.screenshots.dir") ?: return
        val picture = stage.render().encodeToData(EncodedImageFormat.PNG) ?: return
        File(folder).mkdirs()
        File(folder, "games-cat-$name.png").writeBytes(picture.bytes)
    }

    private fun getsFarEnough(seed: Int, place: PlaceDomain): Boolean {
        val run = RoofRun(seed = seed, place = place)
        val bot = PersonBot(run = run, seed = seed, misses = 0f, late = 0f)
        repeat(FRAMES_MOST * STEPS_PER_FRAME) {
            if (run.over) return false
            if (run.counts.metres >= FURTHEST) return true
            bot.step()
        }
        return false
    }

    @Composable
    private fun Board(
        run: RoofRun,
        bot: PersonBot,
        frame: () -> Int,
        onScene: (scene: RunScene) -> Unit,
    ) {
        val sheet = rememberCatSheet() ?: return
        val placeSheet = rememberPlaceSheet(run.place) ?: return
        val letters = rememberBoardLetters()
        val shouts = runShouts()
        val scene = remember(sheet, placeSheet, letters, shouts) {
            RunScene(
                run = run,
                pictures = RunPictures(things = sheet, place = placeSheet),
                letters = letters,
                sounds = GameSounds { _, _, _ -> },
                runner = RunnerDomain.BLACK_CAT,
                worn = null,
                best = 300,
                paused = { false },
                shouts = { shouts },
                onAdvance = {
                    repeat(STEPS_PER_FRAME) { bot.step() }
                    run.takeNews()
                },
                onPress = {},
                onRelease = {},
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
