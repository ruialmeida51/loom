package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.domain.run.EscapingCat
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.PaleColour
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameMusic
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import kotlin.math.abs
import kotlin.time.Duration

private const val TRAIL_HOLDS = 0.7f
private const val SWIPE = 26f
private const val WIPES_FROM = 0.22f
private const val WIPES_FOR = 0.3f
private const val OPENS_IN = 0.25f
private const val DUST_EVERY = 0.05f
private const val PURRS = 0.4f
private const val COINS_A_SECOND = 14
private const val RUNS = 0.4f
private const val FISH_TO_A_NOTE = 12

private val WipeColour = Color(0xFF1D1535)

/**
 * One level. A press jumps and holding it jumps higher, a press in the air dashes, and a swipe down
 * slams or slides.
 *
 * @param paused it waits for a tap.
 * @param onAdvance moves the run on and says what happened in it.
 */
internal class RunScene(
    private val run: EscapeRun,
    pictures: RunPictures,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    private val music: GameMusic,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    private val paused: () -> Boolean,
    private val shouts: () -> RunShouts,
    private val onAdvance: (seconds: Float) -> List<EscapeNewsDomain>,
    private val onPress: () -> Unit,
    private val onRelease: () -> Unit,
    private val onSwipeDown: () -> Unit,
) : GameScene, BoardTouch {

    private val camera = RunCamera()
    private val place = PlaceDrawing(sheet = pictures.place, place = run.level.place)
    private val roofs = RoofDrawing(pictures)
    private val street = StreetDrawing(run, pictures, letters, shouts)
    private val things = ThingDrawing(run = run, pictures = pictures)
    private val chaser = ChaserDrawing(pictures)
    private val home = HomeDrawing(run = run, pictures = pictures, letters = letters)
    private val cat = RunnerDrawing(
        run = run,
        pictures = pictures,
        cat = CatDrawing(sheet = pictures.things, runner = runner, worn = worn),
    )
    private val effects = RunEffects(run, camera, roofs, cat, pictures, letters, shouts)
    private var seconds = 0f
    private var trail = 0
    private var trailLeft = 0f
    private var dustLeft = 0f
    private var opens = 0f
    private var from: Offset? = null

    // A board that is made again goes on where the run is, and so does what it looks at.
    private var isChaseAnnounced = isInChase()

    init {
        camera.jumpTo(run)
    }

    override val restsFor: Duration
        get() = when {
            paused() || run.isOver -> Duration.INFINITE
            run.phase == RunPhaseDomain.READY -> GameScene.DRIFT
            else -> Duration.ZERO
        }

    override fun onFrame(seconds: Float) {
        if (paused()) return
        this.seconds += seconds
        trailLeft -= seconds
        opens = (opens - seconds / OPENS_IN).coerceAtLeast(0f)
        if (trailLeft <= 0) trail = 0
        val before = secondsAtHome()
        for (news in onAdvance(seconds)) hear(news)
        tellTale(from = before, to = secondsAtHome())
        if (!isChaseAnnounced && isInChase()) beginChase()
        music.changeIntensity(if (isInChase()) 1f else RUNS)
        leaveDust(seconds)
        cat.onFrame(seconds)
        camera.follow(run = run, seconds = seconds)
        effects.onFrame(seconds)
    }

    override fun onDown(at: Offset) {
        from = at
        onPress()
    }

    override fun onMove(at: Offset) {
        val start = from ?: return
        val moved = at - start
        if (moved.y < SWIPE || moved.y < abs(moved.x)) return
        from = null
        onSwipeDown()
    }

    override fun onUp(at: Offset) = onCancel()

    override fun onCancel() {
        from = null
        onRelease()
    }

    override fun DrawScope.draw(area: Rect) {
        camera.lookAt(area = area, isHome = run.phase.gotAway)
        with(place) { draw(area = area, camera = camera, seconds = seconds) }
        with(roofs) { draw(run = run, camera = camera, area = area, seconds = seconds) }
        with(street) {
            drawSigns(camera = camera, area = area)
            drawStall(camera)
        }
        with(chaser) { draw(run = run, camera = camera, seconds = seconds) }
        with(things) { draw(camera = camera, area = area, seconds = seconds) }
        with(home) { draw(camera) }
        with(cat) { draw(camera = camera, seconds = seconds) }
        with(effects) { draw() }
        if (run.phase == RunPhaseDomain.READY) drawTitle()
        drawWipe(area)
        if (paused()) drawPaused(area)
    }

    private fun hear(news: EscapeNewsDomain) {
        if (news is EscapeNewsDomain.FishCaught) {
            trail++
            trailLeft = TRAIL_HOLDS
        }
        if (news == EscapeNewsDomain.StartedAgain) {
            opens = 1f
            isChaseAnnounced = false
        }
        sounds.hear(news = news, trail = trail)
        effects.show(news = news, seconds = seconds)
    }

    private fun isInChase() = run.cat.x in run.level.chase && !run.isOver

    private fun beginChase() {
        isChaseAnnounced = true
        sounds.play(GameSoundDomain.ROAR)
        val lines = shouts().chases
        effects.shout(lines[(run.level.number - 1) % lines.size])
    }

    private fun leaveDust(seconds: Float) {
        dustLeft -= seconds
        val slides = run.phase == RunPhaseDomain.RUNNING && run.cat.sliding > 0
        if (!slides || dustLeft > 0) return
        dustLeft = DUST_EVERY
        effects.dust()
    }

    private fun secondsAtHome(): Float =
        if (run.phase == RunPhaseDomain.HOME) run.phaseSeconds else 0f

    // Every noise of what happens at home once, in time with what is drawn.
    private fun tellTale(from: Float, to: Float) {
        if (to <= from) return
        val tale = run.tale
        fun isNow(at: Float) = at > from && at <= to
        val fish = tale.fishAt(to)
        val isNextCoin = (to * COINS_A_SECOND).toInt() != (from * COINS_A_SECOND).toInt()
        if (fish != tale.fishAt(from) && isNextCoin) {
            sounds.play(sound = GameSoundDomain.COIN, step = fish / FISH_TO_A_NOTE, volume = PURRS)
        }
        val secrets = tale.secretsAt(to)
        if (secrets > tale.secretsAt(from) && secrets <= run.secrets.size) {
            sounds.play(sound = GameSoundDomain.CHIME, step = secrets)
        }
        if (isNow(tale.pawAt) || isNow(tale.secondPawAt)) {
            sounds.play(sound = GameSoundDomain.LAND, volume = PURRS)
        }
        if (isNow(tale.fallsAt)) effects.push(run.level.loot)
        if (isNow(tale.breaksAt)) {
            camera.jolt(points = 6f)
            sounds.play(GameSoundDomain.CRASH)
        }
    }

    private fun DrawScope.drawTitle() = with(letters) {
        val lines = listOf(
            Triple(shouts().level, 190f, 44f),
            Triple(shouts().loot.getValue(run.level.loot), 232f, 18f),
            Triple(shouts().start, 690f, 24f),
        )
        for ((text, y, size) in lines) {
            write(
                text = text,
                at = Offset(x = 195f, y = y),
                size = size,
                colour = PaleColour,
                outline = OutlineColour,
            )
        }
    }

    // A circle closes on the cat when it is caught, and opens where it goes on.
    private fun DrawScope.drawWipe(area: Rect) {
        val closed = if (run.phase == RunPhaseDomain.LOST) {
            ((run.phaseSeconds - WIPES_FROM) / WIPES_FOR).coerceIn(0f, 1f)
        } else {
            opens
        }
        if (closed == 0f) return
        val middle = camera.spot(x = run.seen.x, height = run.seen.height + EscapingCat.MIDDLE)
        val radius = (1 - closed) * (area.width + area.height) * 0.6f
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(area)
            addOval(Rect(center = middle, radius = radius))
        }
        drawPath(path = path, color = WipeColour)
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
