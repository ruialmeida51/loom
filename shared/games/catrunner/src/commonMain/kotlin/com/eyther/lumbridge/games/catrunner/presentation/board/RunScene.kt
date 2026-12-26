package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.DangerColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.EyeColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PaleColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PraiseColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.colour
import com.eyther.lumbridge.games.catrunner.presentation.theme.lightAt
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import kotlin.math.sin
import kotlin.time.Duration

private const val GETS_READY = 0.6f
private const val CAT_SCALE = 1.12f
private const val STRIDE = 17f
private const val FLASHES = 12
private const val TRAIL_HOLDS = 0.7f
private const val SHADOWS = 3

// By then the cat is out of sight, behind the page that says how it went.
private const val TUMBLES_FOR = 2f

/**
 * One run. A press jumps, and holding it jumps higher.
 *
 * @param paused it waits for a tap.
 * @param onAdvance moves the run on and says what happened in it.
 */
internal class RunScene(
    private val run: RoofRun,
    sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    private val runner: RunnerDomain,
    private val worn: DisguiseDomain?,
    best: Int,
    private val paused: () -> Boolean,
    private val shouts: () -> RunShouts,
    private val onAdvance: (seconds: Float) -> List<RunNewsDomain>,
    private val onPress: () -> Unit,
    private val onRelease: () -> Unit,
) : GameScene, BoardTouch {

    private val camera = Camera()
    private val sky = SkyDrawing()
    private val backdrop = Backdrop(sky)
    private val badges = PowerBadge(sprites)
    private val powers = PowerDrawing(sprites, sky, badges)
    private val loose = LooseDrawing(sprites, sky, badges)
    private val roofs = RoofDrawing(sprites, letters) { shouts().signs }
    private val chase = ChaseDrawing(sprites, letters)
    private val drawing = CatDrawing(sprites)
    private val gauges = RunGauges(sprites, letters, best)
    private val effects = RunEffects(run, sprites, roofs, camera, letters, shouts)
    private val banner = RunBanner(at = 316f, letterSize = 34f)
    private val hint = RunBanner(at = 354f, letterSize = 19f)
    private var seconds = 0f
    private var overFor = 0f
    private var light = lightAt(stretch = run.stretch, x = run.cat.x)
    private var stretch = run.stretch
    private var trail = 0
    private var trailLeft = 0f

    init {
        camera.follow(cat = run.cat, seconds = 1f, chased = false)
    }

    override val restsFor: Duration
        get() = if (paused() || overFor > TUMBLES_FOR) Duration.INFINITE else Duration.ZERO

    override fun onFrame(seconds: Float) {
        if (paused()) return
        this.seconds += seconds
        if (this.seconds < GETS_READY) return
        trailLeft -= seconds
        if (trailLeft <= 0) trail = 0
        for (news in onAdvance(seconds)) show(news)
        if (run.over) {
            if (overFor == 0f) sounds.play(GameSoundDomain.LOSE)
            overFor += seconds
        } else {
            camera.follow(cat = run.cat, seconds = seconds, chased = run.chase != null)
        }
        light = lightAt(stretch = run.stretch, x = run.cat.x)
        arrive()
        if (chase.onFrame(run = run, seconds = seconds)) {
            sounds.play(sound = GameSoundDomain.THUMP, volume = 0.5f)
            effects.land(chase.landedAt(camera, run))
        }
        backdrop.onFrame(look = light.look, seconds = seconds)
        effects.onFrame(seconds)
        banner.onFrame(seconds)
        hint.onFrame(seconds)
    }

    override fun onDown(at: Offset) {
        if (!paused() && run.cat.onRoof) sounds.play(GameSoundDomain.JUMP)
        onPress()
    }

    override fun onUp(at: Offset) = onRelease()

    override fun onCancel() = onRelease()

    override fun DrawScope.draw(area: Rect) {
        with(backdrop) { draw(area, camera, light, seconds) }
        for (roof in run.roofs) {
            with(roofs) { draw(roof, camera, area, run.seconds) }
        }
        with(gauges) { drawBest(camera, light.colours.window, shouts().best) }
        for (thing in run.loose) with(loose) { draw(thing, camera, area, seconds) }
        with(chase) { draw(run, camera, area, seconds) }
        drawCat(area)
        with(sky) {
            drawMist(area = area, light = light)
            drawRain(area = area, light = light, seconds = seconds)
            drawSnow(area = area, light = light, seconds = seconds)
        }
        with(effects) { draw() }
        with(gauges) {
            drawLives(run.lives)
            drawCombo(run)
        }
        with(powers) { drawLeft(run.powers, seconds) }
        with(banner) { draw(letters) }
        with(hint) { draw(letters) }
        if (paused()) drawPaused(area)
    }

    // A place says its name and how it is played.
    private fun arrive() {
        val here = run.stretch
        if (here.index == stretch.index) return
        stretch = here
        banner.say(shouts().districts.getValue(here.district))
        hint.say(shouts().hints.getValue(here.place))
    }

    private fun show(news: RunNewsDomain) {
        if (news is RunNewsDomain.FishCaught) {
            trail++
            trailLeft = TRAIL_HOLDS
        }
        sounds.hear(news = news, combo = run.combo, trail = trail)
        effects.show(news)
        when (news) {
            is RunNewsDomain.ChaseBegan -> {
                val lines = shouts().chases
                banner.say(shouts().chased, colour = DangerColour)
                hint.say(shouts().jumpTheCrates)
                chase.say(lines[news.stretch.index % lines.size])
            }
            is RunNewsDomain.GotAway -> {
                val lines = shouts().escapes
                chase.say(lines[news.stretch.index % lines.size])
            }
            else -> Unit
        }
    }

    private fun DrawScope.drawCat(area: Rect) {
        // It flickers while nothing can hurt it.
        val hidden = run.safeFor > 0 && (seconds * FLASHES).toInt() % 2 == 1
        if (hidden && !run.over) return
        val cat = run.cat
        val dashes = run.has(PowerDomain.DASH)
        val at = Offset(x = camera.catAt, y = camera.down(cat.y))
        val scale = camera.zoom * CAT_SCALE
        val middle = at - Offset(x = 0f, y = 20 * scale)
        val pose = CatPose(
            stride = cat.x / STRIDE,
            look = runner.look,
            inAir = !cat.onRoof,
            fall = cat.fall,
            worn = worn,
            rim = when {
                dashes -> PowerDomain.DASH.colour
                light.sun > 0.4f || light.snow > 0.4f -> PaleColour
                else -> light.colours.trim
            },
            eyes = if (dashes) listOf(PraiseColour, EyeColour)[(seconds * 9).toInt() % 2] else null,
            blinks = sin(seconds * 1.1f) > 0.985f,
        )
        if (run.over) {
            drawTumble(at = at, scale = scale, pose = pose)
            return
        }
        with(powers) { drawBehind(run, middle, area, scale, seconds) }
        with(drawing) {
            if (dashes) {
                repeat(SHADOWS) { index ->
                    val behind = Offset(x = (index + 1) * 22f * scale, y = 0f)
                    val faint = pose.copy(alpha = 0.34f - index * 0.09f)
                    draw(at = at - behind, scale = scale, pose = faint)
                }
            }
            draw(at = at, scale = scale, pose = pose)
        }
        if (run.has(PowerDomain.SHIELD)) with(powers) { drawShield(middle, scale, seconds) }
    }

    private fun DrawScope.drawTumble(at: Offset, scale: Float, pose: CatPose) {
        val up = overFor * 1.4f - 0.45f
        with(drawing) {
            draw(
                at = at + Offset(x = overFor * 40, y = -60 + up * up * 260),
                scale = scale,
                pose = pose.copy(inAir = true, fall = 0f),
                turn = overFor * 515,
            )
        }
    }

    private fun DrawScope.drawPaused(area: Rect) {
        drawRect(color = Color(0x990C0816), topLeft = area.topLeft, size = area.size)
        with(letters) {
            write(
                text = shouts().carryOn,
                at = Offset(x = 195f, y = 420f),
                size = 26f,
                colour = Color.White,
                outline = OutlineColour,
            )
        }
    }
}
