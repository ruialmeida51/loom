package com.eyther.lumbridge.games.common.presentation.effects

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

private const val MOST_WORDS = 70
private const val RISE = 34f
private const val LIFE = 0.8f
private const val FADE = 4f

/**
 * Scores and shouts that rise off the board and fade.
 *
 * @param outline keeps them readable, so it is dark on a dark board.
 */
class FloatingWords(
    private val letters: BoardLetters,
    private val outline: Color = Color.White,
) {
    private val words = mutableListOf<Word>()

    // Nothing is said right now.
    val settled: Boolean get() = words.isEmpty()

    fun say(text: String, at: Offset, colour: Color, size: Float = 16f, life: Float = LIFE) {
        if (words.size == MOST_WORDS) words.removeAt(0)
        words += Word(
            text = text,
            x = at.x,
            y = at.y,
            colour = colour,
            size = size,
            life = life,
        )
    }

    fun onFrame(seconds: Float) {
        for (word in words) {
            word.y -= RISE * seconds
            word.life -= seconds
        }
        words.removeAll { it.life <= 0 }
    }

    fun DrawScope.draw() {
        for (word in words) {
            with(letters) {
                write(
                    text = word.text,
                    at = Offset(x = word.x, y = word.y),
                    size = word.size,
                    colour = word.colour,
                    outline = outline,
                    alpha = (word.life * FADE).coerceIn(0f, 1f),
                )
            }
        }
    }

    private class Word(
        val text: String,
        val x: Float,
        var y: Float,
        val colour: Color,
        val size: Float,
        var life: Float,
    )
}
