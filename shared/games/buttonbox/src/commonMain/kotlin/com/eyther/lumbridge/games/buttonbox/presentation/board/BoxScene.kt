package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxBoard
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxStep
import com.eyther.lumbridge.games.buttonbox.domain.play.findMatches
import com.eyther.lumbridge.games.buttonbox.domain.play.findMoves
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.board.GameScene
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.effects.Confetti
import com.eyther.lumbridge.games.common.presentation.effects.FloatingWords
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import kotlin.math.sin
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.map

private const val HINT_AFTER = 6f
private const val WIGGLE = 9f
private const val FIRST_SHOUT = 3
private const val PATCH_WORTH = 2
private val Chosen = Color(0xFF1E6B57)
private val Words = Color(0xFF7A2B1E)
private val Shout = Color(0xFFB03A5B)

/**
 * The open drawer as it is played. Moves are worked out at once, and shown step by step here.
 *
 * @param shouts for long chains, from the first that earns one.
 * @param onPlay works a move out.
 * @param onShown the board has come as far as this, and nothing else waits when it is resting.
 */
internal class BoxScene(
    start: BoxRoundDomain,
    private val sprites: SpriteSheet,
    letters: BoardLetters,
    private val sounds: GameSounds,
    private val shouts: List<String>,
    private val onPlay: (move: BoxMoveDomain) -> List<BoxStep>,
    private val onShown: (round: BoxRoundDomain, resting: Boolean) -> Unit,
) : GameScene {
    private val box = BoxDrawing(sprites)
    private val blasts = BlastDrawing(sprites)
    private val confetti = Confetti()
    private val words = FloatingWords(letters)
    private val waiting = ArrayDeque<BoxStep>()
    private var board = start.board
    private var theme = start.theme
    private var step: BoxStep? = null
    // Compose state, because a move made for somebody comes without a finger on the board.
    private var motion by mutableStateOf<BoxMotion?>(null)
    private var passed = 0f
    private var idle = 0f
    private var hint = emptySet<BoxCellDomain>()
    private var next: BoxMoveDomain? = null

    val finger = BoxFinger(board = { board }, onMove = ::play)

    /** Makes a good move, for somebody who cannot see the board. */
    fun playForMe() {
        bestMove()?.let(::play)
    }

    override val restsFor: Duration
        get() = when {
            motion != null || !confetti.settled || !words.settled -> Duration.ZERO
            hint.isNotEmpty() -> GameScene.DRIFT
            idle < HINT_AFTER -> (HINT_AFTER - idle).toDouble().seconds
            else -> Duration.INFINITE
        }

    override fun onFrame(seconds: Float) {
        confetti.onFrame(seconds)
        words.onFrame(seconds)
        passed += seconds
        val current = motion
        when {
            current == null -> rest(seconds)
            passed >= current.seconds -> finishStep()
        }
    }

    override fun DrawScope.draw(area: Rect) {
        with(box) { drawBox(area = area, board = board, theme = theme) }
        clipRect(
            left = BoxPlaces.LEFT,
            top = 0f,
            right = BoxPlaces.LEFT + BoxPlaces.TILE * BoxBoard.COLUMNS,
            bottom = BoxPlaces.BOTTOM,
        ) {
            finger.chosen?.let { cell -> drawChosen(cell) }
            for (piece in pieces()) {
                drawPiece(sprites = sprites, theme = theme, placed = piece)
            }
            val current = step
            if (current is BoxStep.Cleared) {
                val part = passed / (motion?.seconds ?: 1f)
                for (blast in current.blasts) {
                    with(blasts) { draw(blast = blast, part = part.coerceIn(0f, 1f)) }
                }
            }
        }
        with(confetti) { draw() }
        with(words) { draw() }
    }

    private fun play(move: BoxMoveDomain) {
        idle = 0f
        hint = emptySet()
        // A move made while things still fall is kept for when they have landed.
        if (motion != null) {
            next = move
            return
        }
        waiting += onPlay(move)
        startStep()
    }

    private fun startStep() {
        val current = waiting.removeFirstOrNull()
        step = current
        motion = current?.let { BoxMotion(before = board, step = it) }
        passed = 0f
        current?.let(sounds::hear)
        if (current is BoxStep.Cleared) celebrate(current)
    }

    private fun finishStep() {
        val shown = step ?: return
        board = shown.round.board
        theme = shown.round.theme
        startStep()
        onShown(shown.round, step == null)
        if (step == null && shown.round.finished) sounds.play(GameSoundDomain.WIN)
        val move = next
        if (step == null && move != null) {
            next = null
            play(move)
        }
    }

    private fun rest(seconds: Float) {
        idle += seconds
        if (idle < HINT_AFTER || hint.isNotEmpty()) return
        hint = when (val move = bestMove()) {
            is BoxMoveDomain.Swap -> setOf(move.from, move.to)
            is BoxMoveDomain.Use -> setOf(move.at)
            null -> emptySet()
        }
    }

    private fun bestMove(): BoxMoveDomain? =
        board.findMoves().maxByOrNull { move ->
            when (move) {
                is BoxMoveDomain.Swap ->
                    board.swapped(from = move.from, to = move.to).findMatches().sumOf { match ->
                        match.cells.size + match.cells.count { board.patch(it) > 0 } * PATCH_WORTH
                    }
                is BoxMoveDomain.Use -> 0
            }
        }

    private fun pieces(): List<PlacedPiece> {
        motion?.let { return it.pieces(passed) }
        return board.shape.cells.mapNotNull { cell ->
            val piece = board[cell] ?: return@mapNotNull null
            PlacedPiece(
                piece = piece,
                at = BoxPlaces.middle(cell),
                scale = if (cell == finger.chosen) 1.1f else 1f,
                turn = if (cell in hint) sin(passed * WIGGLE) * WIGGLE else 0f,
            )
        }
    }

    private fun celebrate(cleared: BoxStep.Cleared) {
        for (cell in cleared.cells) {
            val kind = board.kind(cell) ?: continue
            confetti.burst(at = BoxPlaces.middle(cell), count = 5, colours = kind.colours)
        }
        val places = cleared.cells.map(BoxPlaces::middle)
        val middle = Offset(
            x = places.map(Offset::x).average().toFloat(),
            y = places.map(Offset::y).average().toFloat(),
        )
        words.say(text = "+${cleared.points}", at = middle, colour = Words, size = 19f)
        if (cleared.chain < FIRST_SHOUT) return
        words.say(
            text = shouts[(cleared.chain - FIRST_SHOUT).coerceAtMost(shouts.lastIndex)],
            at = BoxPlaces.middle(column = 3f, row = 3f),
            colour = Shout,
            size = 34f,
            life = 1.1f,
        )
    }

    private fun DrawScope.drawChosen(cell: BoxCellDomain) {
        drawCircle(
            color = Chosen,
            radius = 25f,
            center = BoxPlaces.middle(cell),
            style = Stroke(width = 3f),
        )
    }
}
