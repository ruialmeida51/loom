package com.eyther.lumbridge.games.tidyup.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardTouch
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.tidyup.domain.cupboard.after
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain
import com.eyther.lumbridge.games.tidyup.presentation.theme.CandleGlow
import com.eyther.lumbridge.games.tidyup.presentation.theme.ChainColour
import com.eyther.lumbridge.games.tidyup.presentation.theme.InkColour
import com.eyther.lumbridge.games.tidyup.presentation.theme.colours
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.time.Duration

private const val CATCH_UP = 11.5f
private const val HOLD_UP = 26f
private const val DRAG_STARTS = 9f
private const val REACH = 40f
private const val FIND_REACH = 32f
private const val DOORS_START = 0.9f
private const val DOORS_TAKE = 0.75f
private const val DOORS_SHUT = DOORS_START + DOORS_TAKE
private const val HOP_PACE = 1.5f
private const val HOP_ENDS = 1.6f
private const val SHOWS_CHAIN_FROM = 3
private const val LETTER_WIDTH = 6.7f
private const val MOVES_IN_SECONDS = 0.42f
private const val BOARD_WIDTH = 390f
private const val CUT_LEFT = 20f
private const val CUT_WIDTH = 350f
private const val LIGHT_STEP = 0.01f
private const val NEAR_ENOUGH = 0.1f

private val Sparks = listOf(Color(0xFFFFE9A0), Color.White, Color(0xFFE8A62C))
private val Party = listOf(
    Color(0xFFD9594C),
    Color(0xFFEDBB45),
    Color(0xFF6DAE7A),
    Color(0xFF5B86C4),
    Color(0xFF8C7BC0),
    Color(0xFFE790AA),
)

/**
 * One cupboard, played with one finger: a tap turns a thing and a drag carries it. When it is
 * finished the doors close, and it opens again to show how it was before.
 *
 * @param comparing the finger moves the line between before and after.
 * @param onShut the doors have closed.
 */
internal class TidyScene(
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val sounds: GameSounds,
    private val cupboard: () -> CupboardDomain,
    private val comparing: () -> Boolean,
    private val shouts: () -> TidyShouts,
    private val takeNews: () -> List<TidyNewsDomain>,
    private val onMove: (move: TidyMoveDomain) -> Unit,
    private val onFind: () -> Unit,
    private val onShut: () -> Unit,
) : GameScene, BoardTouch {

    private val places = ShelfPlaces(cupboard().shelves.size)
    private val case = CaseDrawing(
        colours = cupboard().room.colours,
        places = places,
        shelves = cupboard().shelves.size,
    )
    private val drawing = ThingDrawing(sprites)
    private val confetti = Confetti()
    private val words = FloatingWords(letters = letters, outline = InkColour)
    private val standing = mutableMapOf<Int, StandingThing>()
    private val lights = FloatArray(cupboard().shelves.size)
    private val hops = FloatArray(cupboard().shelves.size) { HOP_ENDS }
    private var seconds = 0f
    private var finishedFor = 0f
    private var held: HeldThing? = null
    private var touched = Offset(x = 195f, y = 300f)
    private var findAt: Float = 195f
    private var cut = 0.5f
    private var settling = true
    private var shown: CupboardDomain? = null

    override val restsFor: Duration
        get() {
            val current = cupboard()
            val shutting = current.finished && !comparing() && finishedFor < DOORS_SHUT
            val movingIn = seconds < MOVES_IN_SECONDS
            val busy = shutting || movingIn || settling || current !== shown
            return when {
                busy || !confetti.settled || !words.settled -> Duration.ZERO
                isAnythingAlive(current) -> GameScene.DRIFT
                else -> Duration.INFINITE
            }
        }

    override fun onFrame(seconds: Float) {
        this.seconds += seconds
        takeNews().forEach(::show)
        val current = cupboard()
        shown = current
        settling = false
        current.shelves.indices.forEach { shelf -> settle(current, shelf, seconds) }
        confetti.onFrame(seconds)
        words.onFrame(seconds)
        if (!current.finished || comparing()) return
        val before = finishedFor
        finishedFor += seconds
        if (before < DOORS_SHUT && finishedFor >= DOORS_SHUT) {
            sounds.play(GameSoundDomain.WIN)
            onShut()
        }
    }

    override fun DrawScope.draw(area: Rect) {
        if (comparing()) {
            drawComparison(area)
            return
        }
        // A new cupboard is pushed in from the side.
        val away = (1 - seconds / MOVES_IN_SECONDS).coerceIn(0f, 1f)
        translate(left = away * away * BOARD_WIDTH, top = 0f) {
            drawCupboard(
                area = area.translate(translateX = -away * away * BOARD_WIDTH, translateY = 0f),
                movingIn = away > 0,
            )
        }
        if (away > 0) return
        val shut = ((finishedFor - DOORS_START) / DOORS_TAKE).coerceIn(0f, 1f)
        if (shut > 0) with(case) { drawDoors(shut) }
        drawHeld()
        val chain = cupboard().chain
        if (chain >= SHOWS_CHAIN_FROM && !cupboard().finished) {
            write(
                text = shouts().chain,
                at = Offset(x = 326f, y = 796f),
                size = 17f,
                colour = ChainColour,
            )
        }
        with(confetti) { draw() }
        with(words) { draw() }
    }

    override fun onDown(at: Offset) {
        if (comparing()) {
            moveCut(at)
            return
        }
        val current = cupboard()
        if (current.finished) return
        touched = at
        if (isFindAt(at)) {
            onFind()
            return
        }
        val shelf = places.shelfAt(at.y)
        val things = current.shelves[shelf].things
        val across = places.across(things)
        val nearest = things.indices
            .minByOrNull { index -> abs(across[index] - at.x) - things[index].width / 3 }
            ?: return
        if (abs(across[nearest] - at.x) - things[nearest].width / 3 > REACH) return
        held = HeldThing(
            thing = things[nearest],
            from = at,
            at = at,
            shelf = shelf,
            place = nearest,
        )
        sounds.play(GameSoundDomain.PICK_UP)
    }

    override fun onMove(at: Offset) {
        if (comparing()) {
            moveCut(at)
            return
        }
        val current = held ?: return
        val moved = current.moved || (at - current.from).getDistance() > DRAG_STARTS
        if (!moved) {
            held = current.copy(at = at)
            return
        }
        val shelf = places.shelfAt(at.y)
        val others = cupboard().shelves[shelf].things - current.thing
        held = current.copy(
            at = at,
            moved = true,
            shelf = shelf,
            place = places.across(others).count { it < at.x },
        )
    }

    override fun onUp(at: Offset) {
        val current = held ?: return
        held = null
        sounds.play(GameSoundDomain.PUT_DOWN)
        val shelf = cupboard().shelves.indexOfFirst { current.thing in it.things }
        if (cupboard().hidden.behind == current.thing.id && cupboard().hidden.shelf == null) {
            findAt = current.from.x.coerceIn(50f, 340f)
        }
        if (!current.moved) {
            touched = Offset(x = current.from.x, y = places.floor(shelf))
            if (current.thing.kind.idea.isTurned) onMove(TidyMoveDomain.Turn(current.thing.id))
            return
        }
        touched = Offset(x = at.x, y = places.floor(current.shelf))
        // The place was counted without the thing itself, so it moves up behind it.
        val own = cupboard().shelves[shelf].things.indexOf(current.thing)
        val behind = shelf == current.shelf && current.place > own
        val place = if (behind) current.place + 1 else current.place
        if (shelf == current.shelf && current.place == own) return
        onMove(
            TidyMoveDomain.Stand(
                thing = current.thing.id,
                shelf = current.shelf,
                place = place,
            ),
        )
    }

    override fun onCancel() {
        held = null
    }

    private fun isAnythingAlive(current: CupboardDomain): Boolean {
        val hidden = current.hidden
        val shining = hidden.shelf != null && !hidden.taken
        return shining || current.shelves.indices.any { shelf ->
            current.shelves[shelf].things.any { drawing.isAlive(thing = it, lit = lights[shelf]) }
        }
    }

    private fun moveCut(at: Offset) {
        cut = ((at.x - CUT_LEFT) / CUT_WIDTH).coerceIn(0.02f, 0.98f)
    }

    private fun isFindAt(at: Offset): Boolean {
        val hidden = cupboard().hidden
        val shelf = hidden.shelf ?: return false
        return !hidden.taken && (at - findSpot(shelf)).getDistance() < FIND_REACH
    }

    private fun findSpot(shelf: Int) = Offset(x = findAt, y = places.floor(shelf) - 22)

    private fun show(news: TidyNewsDomain) {
        sounds.hear(news)
        when (news) {
            is TidyNewsDomain.PutRight -> {
                val at = Offset(x = touched.x, y = places.floor(news.shelf))
                words.say(
                    text = "+${news.points}",
                    at = at - Offset(x = 0f, y = 60f),
                    colour = ChainColour,
                    size = 18 + (news.chain * 1.5f).coerceAtMost(18f),
                )
                confetti.burst(
                    at = at - Offset(x = 0f, y = 26f),
                    count = 8,
                    colours = Sparks,
                    speed = 110f,
                )
            }
            is TidyNewsDomain.ShelfTidy -> {
                val at = Offset(x = 195f, y = places.floor(news.shelf))
                hops[news.shelf] = 0f
                confetti.burst(
                    at = at - Offset(x = 0f, y = 50f),
                    count = 40,
                    colours = Party,
                    speed = 260f,
                )
                words.say(
                    text = shouts().tidy[news.shelf % shouts().tidy.size],
                    at = at - Offset(x = 0f, y = 96f),
                    colour = Color.White,
                    size = 22f,
                    life = 1.3f,
                )
            }
            is TidyNewsDomain.Found -> confetti.burst(
                at = touched,
                count = 40,
                colours = Party,
                speed = 240f,
            )
        }
    }

    private fun settle(current: CupboardDomain, shelf: Int, seconds: Float) {
        val goal = if (current.isTidy(shelf)) 1f else 0f
        lights[shelf] += (goal - lights[shelf]) * (seconds * 5).coerceAtMost(1f)
        if (abs(goal - lights[shelf]) < LIGHT_STEP) lights[shelf] = goal else settling = true
        hops[shelf] = (hops[shelf] + seconds * HOP_PACE).coerceAtMost(HOP_ENDS)
        if (hops[shelf] < HOP_ENDS) settling = true
        val part = 1 - exp(-CATCH_UP * seconds)
        val carried = held?.let { if (it.moved) it else null }
        val things = current.shelves[shelf].things.filter { it.id != carried?.thing?.id }
        val across = places.across(
            things = things,
            gap = if (carried?.shelf == shelf) carried.place else null,
            gapWidth = carried?.thing?.width ?: 0f,
        )
        val floor = places.floor(shelf)
        things.forEachIndexed { index, thing ->
            val at = Offset(x = across[index], y = floor)
            val stands = standing.getOrPut(thing.id) {
                StandingThing(at = at, tilt = thing.tilt)
            }
            if (stands.glideTo(at = at, tilt = thing.tilt, part = part)) settling = true
        }
        if (carried != null) {
            val stands = standing[carried.thing.id] ?: return
            val moves = stands.glideTo(
                at = carried.at + Offset(x = 0f, y = HOLD_UP),
                tilt = carried.thing.tilt,
                part = (part * 1.8f).coerceAtMost(1f),
            )
            if (moves) settling = true
        }
    }

    private fun DrawScope.drawCupboard(area: Rect, movingIn: Boolean = false) {
        with(case) { if (movingIn) paint(area) else draw(area) }
        val current = cupboard()
        current.shelves.forEachIndexed { index, shelf ->
            drawLight(shelf = index, lit = lights[index])
            if (current.hidden.shelf == index && !current.hidden.taken) drawFind(index)
            shelf.things.forEachIndexed { place, thing ->
                val stands = standing[thing.id]
                val carried = held?.moved == true && held?.thing?.id == thing.id
                if (stands != null && !carried) {
                    val way = (hops[index] - place * 0.07f).coerceIn(0f, 0.5f) * 2
                    drawThing(
                        thing = thing,
                        at = stands.at - Offset(x = 0f, y = sin(way * PI.toFloat()) * 16),
                        lit = lights[index],
                        tilt = stands.tilt,
                    )
                }
            }
            drawPlate(shelf = index, idea = shelf.idea, lit = lights[index] > 0.5f)
        }
    }

    private fun DrawScope.drawComparison(area: Rect) {
        drawCupboard(area)
        val x = CUT_LEFT + cut * CUT_WIDTH
        clipRect(left = area.left, top = area.top, right = x, bottom = area.bottom) {
            with(case) { draw(area) }
            cupboard().before.forEachIndexed { index, shelf ->
                val floor = places.floor(index)
                val across = places.across(shelf.things)
                shelf.things.forEachIndexed { place, thing ->
                    drawThing(
                        thing = thing,
                        at = Offset(x = across[place], y = floor),
                        lit = 0f,
                        tilt = thing.tilt,
                    )
                }
                drawPlate(shelf = index, idea = shelf.idea, lit = false)
            }
            drawRect(
                color = Color(0x1F140A1E),
                topLeft = area.topLeft,
                size = area.size,
            )
        }
        drawCutLine(x)
        drawLabel(text = shouts().before, at = Offset(x = 58f, y = 108f))
        drawLabel(text = shouts().after, at = Offset(x = 336f, y = 108f))
        with(confetti) { draw() }
    }

    private fun DrawScope.drawCutLine(x: Float) {
        drawRect(
            color = Color.White,
            topLeft = Offset(x = x - 2, y = 60f),
            size = Size(width = 4f, height = 716f),
        )
        val knob = Offset(x = x, y = 410f)
        drawCircle(color = InkColour, radius = 23f, center = knob)
        drawCircle(color = Color.White, radius = 21f, center = knob)
        for (side in listOf(-1, 1)) {
            val tip = knob + Offset(x = side * 12f, y = 0f)
            for (end in listOf(-8f, 8f)) {
                drawLine(
                    color = InkColour,
                    start = tip,
                    end = knob + Offset(x = side * 5f, y = end),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }

    private fun DrawScope.drawLabel(text: String, at: Offset) {
        val width = 26 + text.length * LETTER_WIDTH
        drawRoundRect(
            color = Color(0xFF22302A),
            topLeft = at - Offset(x = width / 2, y = 14f),
            size = Size(width = width, height = 28f),
            cornerRadius = CornerRadius(14f),
        )
        write(text = text, at = at, size = 14f, colour = Color.White)
    }

    private fun DrawScope.drawPlate(shelf: Int, idea: IdeaDomain, lit: Boolean) {
        val text = shouts().ideas.getValue(idea)
        val width = 24 + text.length * LETTER_WIDTH
        val corner = Offset(x = 195 - width / 2, y = places.floor(shelf) - 1)
        val size = Size(width = width, height = 19f)
        drawRoundRect(
            color = if (lit) Color(0xFFFFE08A) else Color(0xFFD8B25C),
            topLeft = corner,
            size = size,
            cornerRadius = CornerRadius(5f),
        )
        drawRoundRect(
            color = InkColour,
            topLeft = corner,
            size = size,
            cornerRadius = CornerRadius(5f),
            style = Stroke(width = 1.4f),
        )
        write(
            text = text,
            at = Offset(x = 195f, y = corner.y + 9.5f),
            size = 12.5f,
            colour = Color(0xFF2E2010),
        )
    }

    private fun DrawScope.drawLight(shelf: Int, lit: Float) {
        if (lit < 0.02f) return
        val top = places.floor(shelf) - places.apart + 13
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(CandleGlow, Color(0x14FFBE5A)),
                center = Offset(x = 195f, y = top + 50),
                radius = 190f,
            ),
            topLeft = Offset(x = 27f, y = top),
            size = Size(width = 336f, height = places.apart - 13),
            alpha = lit * 0.75f,
        )
    }

    private fun DrawScope.drawFind(shelf: Int) {
        val at = findSpot(shelf)
        val shine = 26 + 4 * sin(seconds * 4)
        drawCircle(color = CandleGlow, radius = shine, center = at, alpha = 0.6f)
        drawSprite(
            sprite = sprites["find_${cupboard().hidden.find.name.lowercase()}"],
            at = at,
        )
    }

    private fun DrawScope.drawHeld() {
        val current = held ?: return
        if (!current.moved) return
        val stands = standing[current.thing.id] ?: return
        drawOval(
            color = Color.Black,
            topLeft = stands.at + Offset(x = -22f, y = 1f),
            size = Size(width = 44f, height = 10f),
            alpha = 0.22f,
        )
        withTransform(
            transformBlock = {
                val lean = (current.at.x - stands.at.x).coerceIn(-15f, 15f)
                rotate(degrees = lean, pivot = stands.at)
                scale(scaleX = 1.1f, scaleY = 1.1f, pivot = stands.at)
            },
        ) {
            drawThing(
                thing = current.thing,
                at = stands.at - Offset(x = 0f, y = 12f),
                lit = 0f,
                tilt = stands.tilt,
            )
        }
    }

    private fun DrawScope.drawThing(
        thing: StoodThingDomain,
        at: Offset,
        lit: Float,
        tilt: Float,
    ) = with(drawing) {
        draw(thing = thing, at = at, seconds = seconds, lit = lit, tilt = tilt)
    }

    private fun DrawScope.write(text: String, at: Offset, size: Float, colour: Color) =
        with(letters) { write(text = text, at = at, size = size, colour = colour) }

    private class StandingThing(var at: Offset, var tilt: Float) {
        /** @return whether it still has some way to go that can be seen. */
        fun glideTo(at: Offset, tilt: Float, part: Float): Boolean {
            this.at += (at - this.at) * part
            this.tilt += (tilt - this.tilt) * part
            val left = maxOf((at - this.at).getDistance(), abs(tilt - this.tilt))
            return left > NEAR_ENOUGH
        }
    }
}
