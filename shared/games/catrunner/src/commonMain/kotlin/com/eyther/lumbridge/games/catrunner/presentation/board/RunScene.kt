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
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PaleColour
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import kotlin.time.Duration

private const val GETS_READY = 0.6f
private const val FLASHES = 12
private const val TRAIL_HOLDS = 0.7f
private const val SHADOWS = 2
private const val HURT_FOR = 0.45f
private const val HALF_CAT = 24f
private const val SOUND_UNDER = 0.5f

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
    private val pictures: RunPictures,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    best: Int,
    private val paused: () -> Boolean,
    private val shouts: () -> RunShouts,
    private val onAdvance: (seconds: Float) -> List<RunNewsDomain>,
    private val onPress: () -> Unit,
    private val onRelease: () -> Unit,
) : GameScene, BoardTouch {

    private val camera = RunCamera()
    private val place = PlaceDrawing(sheet = pictures.place, place = run.place)
    private val powers = PowerDrawing(pictures)
    private val loose = LooseDrawing(pictures)
    private val roofs = RoofDrawing(pictures, letters) { shouts().signs.getValue(run.place) }
    private val obstacles = ObstacleDrawing(pictures)
    private val chase = ChaseDrawing(pictures)
    private val drawing = CatDrawing(sheet = pictures.things, runner = runner, worn = worn)
    private val gauges = RunGauges(pictures, letters, best)
    private val effects = RunEffects(run, pictures, roofs, camera, letters, shouts)
    private val banner = RunBanner(at = 316f, letterSize = 34f)
    private val hint = RunBanner(at = 354f, letterSize = 19f)
    private var seconds = 0f
    private var overFor = 0f
    private var landedFor = 1f
    private var hurtFor = HURT_FOR
    private var trail = 0
    private var trailLeft = 0f

    init {
        camera.follow(run.seen.x)
    }

    override val restsFor: Duration
        get() = if (paused() || overFor > TUMBLES_FOR) Duration.INFINITE else Duration.ZERO

    override fun onFrame(seconds: Float) {
        if (paused()) return
        // Says where it is before anything has to be jumped.
        if (this.seconds == 0f) sayWhere()
        this.seconds += seconds
        if (this.seconds < GETS_READY) return
        trailLeft -= seconds
        if (trailLeft <= 0) trail = 0
        landedFor += seconds
        hurtFor += seconds
        for (news in onAdvance(seconds)) show(news)
        if (run.over) {
            if (overFor == 0f) sounds.play(GameSoundDomain.LOSE)
            overFor += seconds
        }
        camera.follow(run.seen.x)
        camera.onFrame(seconds)
        chase.onFrame(run = run, seconds = seconds)?.let { landed ->
            sounds.play(sound = GameSoundDomain.THUMP, volume = SOUND_UNDER)
            effects.land(landed)
        }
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
        with(place) { draw(area = area, x = camera.x, seconds = seconds) }
        for (roof in run.roofs) with(roofs) { draw(roof, camera, area, run.seconds) }
        with(gauges) { drawBest(camera, PaleColour, shouts().best) }
        for (thing in run.loose) with(loose) { draw(thing, camera, area, seconds) }
        for (roof in run.roofs) {
            with(obstacles) { draw(roof, camera, area, run.speed, run.seconds) }
        }
        with(chase) { draw(run, camera, area) }
        drawCat()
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

    private fun sayWhere() {
        banner.say(shouts().places.getValue(run.place))
        hint.say(shouts().hints.getValue(run.place))
    }

    private fun show(news: RunNewsDomain) {
        if (news is RunNewsDomain.FishCaught) {
            trail++
            trailLeft = TRAIL_HOLDS
        }
        sounds.hear(news = news, combo = run.combo, trail = trail)
        effects.show(news)
        when (news) {
            is RunNewsDomain.Landed -> landedFor = 0f
            is RunNewsDomain.Hurt -> hurtFor = 0f
            is RunNewsDomain.ChaseBegan -> {
                banner.say(shouts().chased, colour = DangerColour)
                // The first time it is more use to know what to do.
                val lines = shouts().chases
                hint.say(
                    if (news.index == 0) {
                        shouts().jumpTheCrates
                    } else {
                        lines[(news.index - 1) % lines.size]
                    },
                )
            }
            is RunNewsDomain.GotAway -> {
                val lines = shouts().escapes
                hint.say(lines[news.index % lines.size])
            }
            else -> Unit
        }
    }

    private fun DrawScope.drawCat() {
        val cat = run.seen
        val at = camera.spot(x = cat.x, y = cat.y)
        if (run.over) {
            drawTumble(at)
            return
        }
        // It flickers while nothing can hurt it.
        if (run.safeFor > 0 && (seconds * FLASHES).toInt() % 2 == 1) return
        val middle = at - Offset(x = 0f, y = HALF_CAT)
        val pose = when {
            hurtFor < HURT_FOR -> CatPose.HURT
            else -> CatPose.of(cat = cat, landedFor = landedFor)
        }
        val frame = CatPose.frameAt(cat.x)
        with(powers) { drawBehind(run, feet = at, middle = middle, seconds = seconds) }
        with(drawing) {
            if (run.has(PowerDomain.DASH)) {
                repeat(SHADOWS) { index ->
                    val behind = Offset(x = (index + 1) * 20f, y = 0f)
                    draw(at - behind, pose, frame, alpha = 0.36f - index * 0.14f)
                }
            }
            draw(at = at, pose = pose, frame = frame)
        }
        with(powers) { drawBubble(run, middle = middle, seconds = seconds) }
    }

    private fun DrawScope.drawTumble(at: Offset) {
        val up = overFor * 1.4f - 0.45f
        val gone = Offset(x = overFor * 40, y = -60 + up * up * 260)
        with(drawing) { draw(at = at + gone, pose = CatPose.HURT) }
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
