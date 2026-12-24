package com.eyther.lumbridge.games.quietcolours.presentation.board

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.PicturePainter
import com.eyther.lumbridge.games.quietcolours.presentation.drawing.PictureSheet
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.max
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The picture under the fingers: how it sits, what is moving, and the drawings kept of it.
 *
 * Everything here runs on the main thread, apart from redrawing the whole picture.
 */
@Stable
internal class PaintingBoardState(
    val sheet: PictureSheet,
    painted: List<Int>,
    private val density: Float,
    private val scope: CoroutineScope,
    private val onPaint: (piece: Int) -> Unit,
) {
    private val painter = PicturePainter(sheet = sheet, density = density)
    private val painted = BooleanArray(sheet.spots.size).also { done ->
        painted.forEach { done[it] = true }
    }
    private val still = scope.coroutineContext[MotionDurationScale]?.scaleFactor == 0f

    private var frame: BoardFrame? = null
    private var chosen: Int? = null
    private var held = false
    private var clock: Job? = null
    private var wholeJob: Job? = null
    private var closeJob: Job? = null
    private var flight: BoardMotion.Flight? = null
    private var slide: BoardMotion.Slide? = null
    private var replay: BoardMotion.Replay? = null

    // Not when the phone is set to go without animations.
    val canReplay: Boolean = !still

    var view by mutableStateOf(Viewport(zoom = 1f, x = 0f, y = 0f))
        private set
    var whole by mutableStateOf<BoardPicture?>(null)
        private set
    var close by mutableStateOf<BoardPicture?>(null)
        private set
    var spreads by mutableStateOf<List<BoardMotion.Spread>>(emptyList())
        private set
    var ring by mutableStateOf<BoardMotion.Ring?>(null)
        private set
    var seconds by mutableFloatStateOf(0f)
        private set

    // The kept drawings change in place, which Compose cannot see by itself.
    var revision by mutableIntStateOf(0)
        private set

    fun isPainted(piece: Int): Boolean = painted[piece]

    /** Pixels for each picture unit, as the picture shows now. */
    fun scale(): Float = frame?.scale(view.zoom) ?: 1f

    fun onFrameChanged(newFrame: BoardFrame) {
        val oldFrame = frame
        if (oldFrame == newFrame) return
        frame = newFrame
        if (oldFrame == null) {
            view = newFrame.whole
        } else {
            val target = if (view.zoom <= CLOSE_ZOOM) newFrame.whole else newFrame.settled(view)
            // The same size on the screen as before, which is another zoom in the new frame.
            view = view.copy(zoom = view.zoom * oldFrame.scale(1f) / newFrame.scale(1f))
            flyTo(target)
        }
        redraw()
    }

    fun onChosenChanged(newChosen: Int?) {
        if (chosen == newChosen) return
        chosen = newChosen
        redraw()
    }

    // region Fingers

    fun onPressed() {
        held = true
        flight = null
        slide = null
    }

    fun onReleased(speed: Offset, pivot: Offset) {
        held = false
        val most = FASTEST_SLIDE * density
        slide = BoardMotion.Slide(
            speed = Offset(
                x = speed.x.coerceIn(-most, most),
                y = speed.y.coerceIn(-most, most),
            ),
            pivot = pivot,
        )
        wake()
    }

    /** A finger that only touched. It may have caught the picture sliding, which goes on. */
    fun onTapped() {
        held = false
        if (flight == null) slide = BoardMotion.Slide(speed = Offset.Zero, pivot = Offset.Zero)
        wake()
    }

    fun onDragged(wanted: Viewport, pivot: Offset) {
        view = frame?.stretched(wanted = wanted, pivot = pivot) ?: return
    }

    /** Double tap: in on a place, or back to all of it. */
    fun onDoubleTapped(at: Offset) {
        val current = frame ?: return
        val zoomed = view.zoomedTo(zoom = TAP_ZOOM, pivot = at)
        flyTo(if (view.zoom > ZOOMED_IN) current.whole else current.settled(zoomed))
    }

    /** The piece at a point, whatever its colour. Null outside the picture. */
    fun pieceAt(point: Offset): Int? =
        sheet.pieceAt(x = (point.x - view.x) / scale(), y = (point.y - view.y) / scale())

    /** A piece still to colour. None while the finished picture colours itself again. */
    fun openPieceAt(point: Offset): Int? {
        val piece = pieceAt(point) ?: return null
        val open = replay == null && sheet.spots[piece].colourable && !painted[piece]

        return if (open) piece else null
    }

    /** An empty piece of the chosen colour under the finger, or up to [reach] dp away from it. */
    fun wantedPieceAt(point: Offset, reach: Float): Int? {
        wantedAt(point)?.let { return it }
        var distance = FIRST_RING
        while (distance <= reach) {
            repeat(RING_POINTS) { index ->
                val angle = index * FULL_TURN / RING_POINTS
                val near = Offset(x = cos(angle), y = sin(angle)) * (distance * density)
                wantedAt(point + near)?.let { return it }
            }
            distance += RING_STEP
        }

        return null
    }

    private fun wantedAt(point: Offset): Int? =
        openPieceAt(point)?.let { if (sheet.numberOf(it) == chosen) it else null }

    /** Colours what is under a stroke, filling in between so a fast one skips nothing. */
    fun paintAlong(from: Offset, to: Offset) {
        val reach = if (from == to) TAP_REACH else STROKE_REACH
        val steps = ceil((to - from).getDistance() / (STROKE_STEP * density)).toInt()
        for (step in 0..steps) {
            val point = from + (to - from) * (step.toFloat() / max(steps, 1))
            wantedPieceAt(point = point, reach = reach)?.let { paint(piece = it, from = point) }
        }
    }

    /** Colours a piece from its middle, for people who cannot see where it is. */
    fun paintPiece(piece: Int) {
        val spot = sheet.spots[piece]
        if (painted[piece]) return
        paint(piece = piece, from = Offset(x = spot.x, y = spot.y) * scale() + view.place())
    }

    private fun paint(piece: Int, from: Offset) {
        val box = sheet.spots[piece]
        val x = (from.x - view.x) / scale()
        val y = (from.y - view.y) / scale()
        val reach = hypot(
            max(x - box.left, box.right - x),
            max(y - box.top, box.bottom - y),
        )
        val millis = SPREAD_MILLIS + reach * scale() / density * SPREAD_MILLIS_PER_DP
        painted[piece] = true
        ring = null
        spreads = spreads + BoardMotion.Spread(
            piece = piece,
            x = x,
            y = y,
            reach = reach,
            startedAt = seconds,
            seconds = if (still) 0f else millis.coerceIn(FASTEST_SPREAD, SLOWEST_SPREAD) / 1000,
        )
        wake()
        onPaint(piece)
    }

    // endregion

    // region Moves of its own

    fun showWhole() {
        frame?.let { flyTo(it.whole) }
    }

    /** Goes to a piece, close enough to colour it, and rings it. */
    fun showPiece(piece: Int) {
        val current = frame ?: return
        val spot = sheet.spots[piece]
        val zoom = FOUND_SIZE * density / (spot.radius * current.scale(1f))
        flyTo(
            target = current.showing(spot = spot, zoom = zoom.coerceIn(FOUND_ZOOMS)),
            millis = FIND_MILLIS,
        )
        ringPiece(piece)
    }

    fun ringPiece(piece: Int) {
        ring = BoardMotion.Ring(piece = piece, startedAt = seconds)
        wake()
    }

    fun startReplay(order: List<Int>) {
        if (still) return
        order.forEach { painted[it] = false }
        redraw()
        replay = BoardMotion.Replay(
            order = order,
            startedAt = seconds,
            seconds = (order.size * REPLAY_MILLIS).coerceIn(SHORTEST_REPLAY, LONGEST_REPLAY) / 1000,
        )
        wake()
    }

    private fun flyTo(target: Viewport, millis: Float = FLIGHT_MILLIS) {
        slide = null
        flight = BoardMotion.Flight(
            from = view,
            to = target,
            startedAt = seconds,
            seconds = if (still) 0f else millis / 1000,
        )
        wake()
    }

    private fun wake() {
        if (clock?.isActive == true) return
        clock = scope.launch {
            var last = withFrameNanos { it }
            do {
                val now = withFrameNanos { it }
                // A frame that took long moves things a little, not all the way.
                val passed = min(LONGEST_FRAME, (now - last) / NANOS)
                last = now
                seconds += passed
            } while (advance(passed))
            if (close?.view != view) redrawClose()
        }
    }

    /** Moves everything on by a frame. False once nothing moves any more. */
    private fun advance(passed: Float): Boolean {
        flight?.let(::advanceFlight)
        if (!held) slide?.let { advanceSlide(slide = it, passed = passed) }
        finishSpreads()
        replay?.let(::advanceReplay)
        ring?.let { if (seconds - it.startedAt > RING_SECONDS) ring = null }

        return listOf(flight, slide, replay, ring).any { it != null } || spreads.isNotEmpty()
    }

    private fun advanceFlight(current: BoardMotion.Flight) {
        val share = share(current.startedAt, current.seconds)
        val from = current.from
        val to = current.to
        // Zoom grows by a constant factor, and the place follows it so the move looks straight.
        val zoom = from.zoom * (to.zoom / from.zoom).pow(easeOut(share))
        val moved = if (from.zoom == to.zoom) {
            easeOut(share)
        } else {
            (zoom - from.zoom) / (to.zoom - from.zoom)
        }
        view = Viewport(
            zoom = zoom,
            x = from.x + (to.x - from.x) * moved,
            y = from.y + (to.y - from.y) * moved,
        )
        if (share < 1f) return
        view = to
        flight = null
    }

    // Slides on, slower and slower, and eases back inside the edges.
    private fun advanceSlide(slide: BoardMotion.Slide, passed: Float) {
        val current = frame ?: return
        val moved = view.copy(
            x = view.x + slide.speed.x * passed,
            y = view.y + slide.speed.y * passed,
        )
        val target = current.settled(
            moved.zoomedTo(
                zoom = moved.zoom.coerceIn(1f, BoardFrame.MAX_ZOOM),
                pivot = slide.pivot,
            ),
        )
        // Working out the target rounds a little, so a hair's breadth is not outside.
        val outside = (target.place() - moved.place()).getDistance() > OUTSIDE
        val pull = 1 - exp(-passed * PULL)
        val speed = slide.speed * exp(-passed * if (outside) BRAKE else FRICTION)
        val next = Viewport(
            zoom = moved.zoom + (target.zoom - moved.zoom) * pull,
            x = moved.x + (target.x - moved.x) * pull,
            y = moved.y + (target.y - moved.y) * pull,
        )
        val near = (target.place() - next.place()).getDistance() < 1f
        val resting = speed.getDistance() < SLOWEST_SLIDE * density && near
        view = if (resting) target else next
        this.slide = if (resting) null else slide.copy(speed = speed)
    }

    private fun finishSpreads() {
        val ended = spreads.filter { share(it.startedAt, it.seconds) >= 1f }
        if (ended.isEmpty()) return
        spreads = spreads - ended.toSet()
        bake(ended.map { it.piece })
    }

    private fun advanceReplay(current: BoardMotion.Replay) {
        val share = share(current.startedAt, current.seconds)
        val until = ceil(current.order.size * share).toInt()
        val pieces = current.order.subList(current.done, until)
        pieces.forEach { painted[it] = true }
        bake(pieces)
        replay = if (share < 1f) current.copy(done = until) else null
    }

    fun share(startedAt: Float, lasts: Float): Float =
        if (lasts == 0f) 1f else ((seconds - startedAt) / lasts).coerceIn(0f, 1f)

    // endregion

    // region Kept drawings

    private fun bake(pieces: List<Int>) {
        val settled = settled()
        pieces.forEach { piece ->
            whole?.drawPiece(painter = painter, piece = piece, painted = settled, chosen = chosen)
            close?.drawPiece(painter = painter, piece = piece, painted = settled, chosen = chosen)
        }
        revision++
    }

    // What still spreads is not there yet. It is added when it ends.
    private fun settled(): BooleanArray =
        painted.copyOf().also { done -> spreads.forEach { done[it.piece] = false } }

    private fun redraw() {
        val current = frame ?: return
        val scale = current.scale(1f)
        wholeJob?.cancel()
        wholeJob = scope.launch {
            whole = drawn(
                width = PictureDomain.WIDTH * scale,
                height = PictureDomain.HEIGHT * scale,
                view = Viewport(zoom = 1f, x = 0f, y = 0f),
                scale = scale,
            )
            redrawClose()
        }
    }

    /** Draws what is on the screen again at its real size, once it has stopped moving. */
    private fun redrawClose() {
        val current = frame ?: return
        val shown = view
        closeJob?.cancel()
        if (shown.zoom < CLOSE_ZOOM) {
            close = null
            return
        }
        closeJob = scope.launch {
            close = drawn(
                width = current.width,
                height = current.height,
                view = shown,
                scale = current.scale(shown.zoom),
            )
        }
    }

    private suspend fun drawn(
        width: Float,
        height: Float,
        view: Viewport,
        scale: Float,
    ): BoardPicture {
        val before = settled()
        val number = chosen
        val picture = withContext(Dispatchers.Default) {
            BoardPicture(
                image = ImageBitmap(width = ceil(width).toInt(), height = ceil(height).toInt()),
                view = view,
                scale = scale,
            )
                .apply {
                    draw(
                        painter = PicturePainter(sheet = sheet, density = density),
                        painted = before,
                        chosen = number,
                    )
                }
        }
        val after = settled()
        after.indices
            .filter { after[it] != before[it] }
            .forEach { picture.drawPiece(painter, piece = it, painted = after, chosen = number) }

        return picture
    }

    // endregion

    companion object {
        const val TAP_REACH = 2.5f
        const val CLOSE_ZOOM = 1.04f
        const val ZOOMED_IN = 1.25f
        private const val STROKE_REACH = 0f
        private const val STROKE_STEP = 4f
        private const val FIRST_RING = 2f
        private const val RING_STEP = 2.5f
        private const val RING_POINTS = 9
        private const val FULL_TURN = 6.2832f
        private const val TAP_ZOOM = 3f
        private const val FOUND_SIZE = 20f
        private val FOUND_ZOOMS = 1.4f..6f
        private const val SPREAD_MILLIS = 180f
        private const val SPREAD_MILLIS_PER_DP = 0.7f
        private const val FASTEST_SPREAD = 220f
        private const val SLOWEST_SPREAD = 520f
        private const val FLIGHT_MILLIS = 380f
        private const val FIND_MILLIS = 620f
        const val RING_SECONDS = 2.6f
        private const val REPLAY_MILLIS = 26f
        private const val SHORTEST_REPLAY = 2200f
        private const val LONGEST_REPLAY = 5200f
        private const val FASTEST_SLIDE = 3200f
        private const val SLOWEST_SLIDE = 8f
        private const val OUTSIDE = 0.5f
        private const val PULL = 14f
        private const val FRICTION = 3.6f
        private const val BRAKE = 18f
        private const val LONGEST_FRAME = 0.04f
        private const val NANOS = 1_000_000_000f
    }
}

/** Quick to start and gentle to stop. */
internal fun easeOut(share: Float): Float = 1 - (1 - share).pow(3)
