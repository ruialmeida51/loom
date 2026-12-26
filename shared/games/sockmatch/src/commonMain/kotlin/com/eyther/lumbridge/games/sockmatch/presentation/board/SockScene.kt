package com.eyther.lumbridge.games.sockmatch.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SleepingCatDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.domain.wash.bestSock
import com.eyther.lumbridge.games.sockmatch.presentation.theme.GoldColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.InkColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.NeonColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.PinkColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.RaspberryColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.RopeColour
import com.eyther.lumbridge.games.sockmatch.presentation.theme.wool
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.time.Duration

private const val CATCH_UP = 12.4f
private const val TAP_ACROSS = 30f
private const val TAP_DOWN = 34f
private const val CAT_ACROSS = 60f
private const val CAT_DOWN = 32f
private const val WHIRL_SECONDS = 0.6f
private const val POKED_SECONDS = 1.5f
private const val STRONGEST_SHAKE = 7f
private const val SHAKE_FADES = 26f
private const val HIGHEST_START = 320f
private const val LOWEST_START = 60f
private const val HALF_TURN = 57.29578f

private val GoldScraps = listOf(Color(0xFFF2B632), Color(0xFFFFE9A0), Color.White)

private val MultiplierPlace = Offset(x = 346f, y = 742f)
private val NeonGlow = Brush.radialGradient(
    colors = listOf(NeonColour.copy(alpha = 0.75f), Color.Transparent),
    center = MultiplierPlace,
    radius = 50f,
)

/**
 * The pile, the line and the chair. The rules live elsewhere: this only lets the eye follow
 * every sock to where it now is.
 *
 * @param takeNews what happened since the last frame.
 */
internal class SockScene(
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    private val wash: () -> WashDomain,
    private val shouts: () -> SockShouts,
    private val takeNews: () -> List<SockNewsDomain>,
    private val onSock: (id: Int) -> Unit,
    private val onCat: () -> Unit,
    things: Set<LaunderetteThingDomain>,
) : GameScene, BoardTouch {

    private val room = LaunderetteDrawing(sprites = sprites, things = things)
    private val confetti = Confetti()
    private val words = FloatingWords(letters = letters, outline = InkColour)
    private val luck = Dice(seed = 1)
    private val places = mutableMapOf<Int, SockPlace>()
    private var folds = emptyList<FoldDrawing>()
    private var seconds = 0f
    private var whirl = 0f
    private var poked = 0f
    private var shake = 0f
    private var leaving: SleepingCatDomain? = null
    private var left = 0f
    private var gliding = true
    private var shown: WashDomain? = null
    private var rope = Path()
    private var ropeArea: Rect? = null

    // The drums, the sign and the washing on the line never stand still.
    override val restsFor: Duration
        get() {
            val changed = wash() !== shown
            val socksMove = gliding || folds.isNotEmpty() || whirl > 0 || leaving != null
            val effectsPlay = !confetti.settled || !words.settled || shake > 0
            return if (changed || socksMove || effectsPlay) Duration.ZERO else GameScene.DRIFT
        }

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
        takeNews().forEach(::show)
        glide(seconds)
        for (fold in folds) if (fold.onFrame(seconds)) celebrate(fold.fold)
        folds = folds.filterNot(FoldDrawing::finished)
        whirl = (whirl - seconds).coerceAtLeast(0f)
        poked = (poked - seconds).coerceAtLeast(0f)
        shake = (shake - seconds * SHAKE_FADES).coerceAtLeast(0f)
        left += seconds * 1.6f
        if (left > 1) leaving = null
        confetti.onFrame(seconds)
        words.onFrame(seconds)
    }

    override fun DrawScope.draw(area: Rect) {
        val jolt = Offset(
            x = sin(seconds * 91) * shake / 2,
            y = cos(seconds * 77) * shake / 2,
        )
        translate(left = jolt.x, top = jolt.y) {
            with(room) { draw(area = area, margin = STRONGEST_SHAKE, seconds = seconds) }
            drawMultiplier()
            drawPile()
            drawCats()
            drawLine(area)
            drawChair()
            for (fold in folds) with(fold) { draw(sprites) }
            with(confetti) { draw() }
            with(words) { draw() }
        }
    }

    override fun onDown(at: Offset) {
        val current = wash()
        val cat = current.cat
        if (cat != null && abs(cat.x - at.x) < CAT_ACROSS && abs(cat.y - at.y) < CAT_DOWN) {
            poked = POKED_SECONDS
            sounds.play(GameSoundDomain.MEOW)
            onCat()
            return
        }
        val sock = current.pile
            .filter { abs(it.x - at.x) < TAP_ACROSS && abs(it.y - at.y) < TAP_DOWN }
            .maxByOrNull(SockDomain::layer) ?: return
        if (sock.id in current.covered) {
            // It tries.
            places[sock.id]?.let { place -> place.turn += 14 }
            sounds.play(GameSoundDomain.TAP)
        } else {
            take(sock)
        }
    }

    /** For somebody who cannot see the pile. False when no sock is left. */
    fun takeBestSock(): Boolean {
        val sock = wash().bestSock() ?: return false
        take(sock)
        return true
    }

    private fun take(sock: SockDomain) {
        sounds.play(sound = GameSoundDomain.PICK_UP, step = wash().line.size)
        onSock(sock.id)
    }

    private fun show(news: SockNewsDomain) {
        sounds.hear(news)
        when (news) {
            is SockNewsDomain.Folded -> {
                val from = news.socks.map { sock ->
                    (places[sock.id] ?: SockPlace.inPile(sock)).at
                }
                folds = folds + FoldDrawing(fold = news, from = from)
            }
            is SockNewsDomain.CatLeft -> {
                leaving = news.cat
                left = 0f
            }
            is SockNewsDomain.Tumbled -> whirl = WHIRL_SECONDS
            is SockNewsDomain.Loaded, is SockNewsDomain.Named, is SockNewsDomain.HelperFound,
            is SockNewsDomain.Chaired -> Unit
        }
    }

    private fun celebrate(fold: SockNewsDomain.Folded) {
        sounds.hear(fold = fold, streak = wash().streak)
        val middle = Offset(x = 195f, y = 640f)
        shake = if (fold.gold || fold.emptied) STRONGEST_SHAKE else 2f
        confetti.burst(
            at = middle,
            count = if (fold.gold) 70 else 22,
            colours = if (fold.gold) GoldScraps else fold.socks.first().kind.wool + Color.White,
            speed = if (fold.gold) 330f else 210f,
        )
        words.say(
            text = "+${fold.points}",
            at = middle - Offset(x = 0f, y = 34f),
            colour = if (fold.gold) GoldColour else Color.White,
            size = 24 + (fold.points * 0.2f).coerceAtMost(26f),
            life = 0.9f,
        )
        val above = middle - Offset(x = 0f, y = 84f)
        when {
            fold.emptied -> words.say(
                text = shouts().clear,
                at = above,
                colour = Color(0xFF7CF0DE),
                size = 30f,
                life = 1.1f,
            )
            fold.neat ->
                words.say(text = shouts().neat, at = above, colour = PinkColour, size = 22f)
        }
    }

    private fun glide(seconds: Float) {
        val current = wash()
        shown = current
        gliding = false
        val part = 1 - exp(-CATCH_UP * seconds)
        for (sock in current.pile) glide(sock.id, SockPlace.inPile(sock), part)
        current.line.forEachIndexed { peg, sock -> glide(sock.id, SockPlace.onLine(peg), part) }
        current.chair.forEachIndexed { index, sock ->
            glide(sock.id, SockPlace.onChair(index = index, count = current.chair.size), part)
        }
    }

    // New washing falls in from above.
    private fun glide(id: Int, goal: SockPlace, part: Float) {
        val place = places.getOrPut(id) {
            SockPlace(
                x = goal.x,
                y = -luck.between(from = LOWEST_START, to = HIGHEST_START),
                scale = goal.scale,
                turn = goal.turn,
            )
        }
        if (place.glideTo(goal = goal, part = part)) gliding = true
    }

    private fun DrawScope.drawHung(sock: SockDomain, wobble: Float = 0f) {
        val place = places[sock.id] ?: return
        drawSock(
            sprites = sprites,
            kind = sock.kind,
            at = place.at,
            scale = place.scale,
            turn = place.turn + wobble,
            gold = sock.gold,
            insideOut = sock.insideOut,
            shaded = sock.id in wash().covered,
        )
    }

    private fun DrawScope.drawPile() {
        for (sock in wash().pile.sortedBy(SockDomain::layer)) {
            val wobble = if (whirl > 0) sin(seconds * 40 + sock.id) * HALF_TURN / 2 else 0f
            drawHung(sock = sock, wobble = wobble)
        }
    }

    private fun DrawScope.drawCats() {
        wash().cat?.let { cat ->
            val at = Offset(x = cat.x, y = cat.y)
            drawCat(sprites = sprites, at = at, seconds = seconds, awake = poked > 0)
            if (poked == 0f) {
                val rise = seconds * 10 % 16
                write(
                    text = "z",
                    at = at + Offset(x = sin(seconds) * 4 - 40, y = -42 - rise),
                    size = 16f,
                    colour = Color.White,
                    outline = InkColour,
                )
            }
        }
        leaving?.let { cat ->
            drawCat(
                sprites = sprites,
                at = Offset(x = cat.x + left * 330, y = cat.y - sin(left * 3.1f) * 70),
                seconds = seconds,
                awake = true,
            )
        }
    }

    private fun DrawScope.drawLine(area: Rect) {
        val current = wash()
        drawRoundRect(
            color = Color(0x731E0E28),
            topLeft = Offset(x = 8f, y = 632f),
            size = Size(width = 374f, height = 78f),
            cornerRadius = CornerRadius(18f),
        )
        drawPath(path = ropeAcross(area), color = RopeColour, style = Stroke(width = 3f))
        repeat(SockTuning.PEGS) { peg ->
            val x = SockPlace.pegX(peg)
            drawSprite(
                sprite = sprites[if (peg < current.line.size) "peg" else "peg_free"],
                at = Offset(x = x - 5, y = 641 + SockPlace.sag(x)),
            )
        }
        for (sock in current.line) {
            val pair = current.line.count { it.kind == sock.kind } == 2
            // Two of a kind cannot wait for the third.
            val pace = if (pair) 9f else 1.7f
            val swing = if (pair) 6 else 2
            drawHung(sock = sock, wobble = sin(seconds * pace + sock.id) * swing)
        }
    }

    // Only another screen width changes how far it goes.
    private fun ropeAcross(area: Rect): Path {
        if (area != ropeArea) {
            ropeArea = area
            rope = Path().apply {
                moveTo(area.left, 640f)
                lineTo(-4f, 640f)
                quadraticTo(195f, 660f, 394f, 640f)
                lineTo(area.right, 640f)
            }
        }
        return rope
    }

    private fun DrawScope.drawChair() {
        val chair = wash().chair
        if (chair.isEmpty()) {
            val streak = wash().streak
            write(
                text = if (streak == 0) shouts().hint else shouts().streak,
                at = Offset(x = 170f, y = 741f),
                size = 14f,
                colour = PinkColour,
            )
            return
        }
        drawSprite(sprite = sprites["chair"], at = Offset.Zero)
        for (sock in chair) drawHung(sock)
    }

    private fun DrawScope.drawMultiplier() {
        val lit = isLit(seconds)
        if (lit) drawCircle(brush = NeonGlow, radius = 50f, center = MultiplierPlace)
        write(
            text = shouts().multiplier,
            at = MultiplierPlace,
            size = 26 + wash().multiplier * 2.2f,
            colour = if (lit) PinkColour else Color(0xFF8A4A68),
            outline = RaspberryColour,
        )
    }

    private fun DrawScope.write(
        text: String,
        at: Offset,
        size: Float,
        colour: Color,
        outline: Color? = null,
    ) = with(letters) {
        write(text = text, at = at, size = size, colour = colour, outline = outline)
    }
}
