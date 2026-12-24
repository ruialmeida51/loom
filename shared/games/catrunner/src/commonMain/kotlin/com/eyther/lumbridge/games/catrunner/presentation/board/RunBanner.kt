package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters

/** Says that it is another place, or that somebody is coming, and then fades. */
internal class RunBanner(private val at: Float, private val letterSize: Float) {
    private var text = ""
    private var colour = Pale
    private var shownFor = LASTS

    fun say(text: String, colour: Color = Pale) {
        this.text = text
        this.colour = colour
        shownFor = 0f
    }

    fun onFrame(seconds: Float) {
        shownFor = (shownFor + seconds).coerceAtMost(LASTS)
    }

    fun DrawScope.draw(letters: BoardLetters) {
        if (shownFor >= LASTS) return
        with(letters) {
            write(
                text = text,
                at = Offset(x = 195f, y = at),
                size = letterSize,
                colour = colour,
                outline = OutlineColour,
                alpha = minOf(shownFor * 3, (LASTS - shownFor) * 3).coerceIn(0f, 1f),
            )
        }
    }

    private companion object {
        val Pale = Color(0xFFF7EFE0)
        const val LASTS = 2.4f
    }
}
