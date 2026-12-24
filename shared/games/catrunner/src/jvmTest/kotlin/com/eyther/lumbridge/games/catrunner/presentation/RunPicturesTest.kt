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
import com.eyther.lumbridge.games.catrunner.domain.model.DistrictDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RoofKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.presentation.board.CAT_SPRITES
import com.eyther.lumbridge.games.catrunner.presentation.board.RunScene
import com.eyther.lumbridge.games.catrunner.presentation.text.runShouts
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.skia.EncodedImageFormat

private const val FURTHEST = 2_300
private const val STEPS_PER_FRAME = 1
private const val FRAMES_MOST = 60 * 60 * 5
private const val LOADING_ROUNDS = 40
private const val LOADING_PAUSE = 50L

/** Plays one long run over the real board, and keeps a picture of everything there is to see. */
class RunPicturesTest {
    private val taken = mutableSetOf<String>()

    @Test
    fun everyPlacePowerAndChaseIsDrawn() {
        val seed = generateSequence(1) { it + 1 }.first(::getsFarEnough)
        val run = RoofRun(seed)
        val bot = PersonBot(run = run, seed = seed, misses = 0f, late = 0f)
        var scene: RunScene? = null
        var frame by mutableStateOf(0)
        val stage = ImageComposeScene(width = 780, height = 1688, density = Density(2f)) {
            Board(run = run, bot = bot, frame = { frame }, onScene = { scene = it })
        }
        repeat(LOADING_ROUNDS) {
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

        val places = DistrictDomain.entries.map { "place-${it.name.lowercase()}" }
        val powers = PowerDomain.entries.map { "power-${it.name.lowercase()}" }
        val expected = places + powers + CHASES + STEPS
        assertEquals(emptySet(), expected.toSet() - taken)
    }

    // Whatever is worth a picture right now.
    private fun shown(run: RoofRun): List<String> = buildList {
        val stretch = run.stretch
        val inside = (run.cat.x - stretch.start) / (stretch.end - stretch.start)
        val district = stretch.district.name.lowercase()
        if (inside in 0.02f..0.06f) add("arrive-$district")
        if (inside in 0.3f..0.6f && run.roofs.any { it.obstacles.isNotEmpty() }) {
            add("place-$district")
        }
        for (power in run.powers) {
            if (power.lasts - power.left > 1.6f) add("power-${power.power.name.lowercase()}")
        }
        val chase = run.chase
        if (chase != null) {
            val since = run.cat.x - chase.stretch.chaseFrom
            if (since > run.speed * 1.5f) add("chase-$district")
            if (since > run.speed * 4) add("chase-later")
        }
        for (kind in RoofKindDomain.entries) {
            val isNear = run.roofs.any { roof ->
                roof.kind == kind && roof.middle - run.cat.x in 60f..160f
            }
            if (isNear) add("step-${kind.name.lowercase()}")
        }
        if (stretch.place == PlaceDomain.GARDENS && inside > 0.12f) add("washing")
    }

    private fun take(name: String, stage: ImageComposeScene) {
        if (!taken.add(name)) return
        val folder = System.getProperty("loom.screenshots.dir") ?: return
        val picture = stage.render().encodeToData(EncodedImageFormat.PNG) ?: return
        File(folder).mkdirs()
        File(folder, "games-cat-$name.png").writeBytes(picture.bytes)
    }

    private fun getsFarEnough(seed: Int): Boolean {
        val run = RoofRun(seed)
        val bot = PersonBot(run = run, seed = seed, misses = 0f, late = 0f)
        val powers = mutableSetOf<PowerDomain>()
        repeat(FRAMES_MOST) {
            if (run.over) return false
            if (run.counts.metres >= FURTHEST) return powers.size == PowerDomain.entries.size
            bot.step()
            powers += run.powers.map { it.power }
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
        val sprites = rememberSpriteSheet(file = CAT_SPRITES, read = Res::readBytes) ?: return
        val letters = rememberBoardLetters()
        val shouts = runShouts()
        val scene = remember(sprites, letters, shouts) {
            RunScene(
                run = run,
                sprites = sprites,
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

    private companion object {
        val CHASES = listOf("chase-old_town", "chase-later")
        val STEPS = RoofKindDomain.entries.map { "step-${it.name.lowercase()}" }
    }
}
