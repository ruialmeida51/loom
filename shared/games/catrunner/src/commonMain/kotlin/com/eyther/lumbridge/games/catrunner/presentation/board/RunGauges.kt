package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.RunTuning
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.ComboColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private const val SHOWS_COMBO_FROM = 2
private const val BEST_FROM = 60

/** The lives, the combo and the furthest there ever was. */
internal class RunGauges(
    private val sprites: SpriteSheet,
    private val letters: BoardLetters,
    private val best: Int,
) {
    private val dashes = PathEffect.dashPathEffect(floatArrayOf(5f, 7f))

    fun DrawScope.drawLives(lives: Int) = repeat(RunTuning.LIVES) { index ->
        drawSprite(
            sprite = sprites["life"],
            at = Offset(x = 24f + index * 30, y = 82f),
            alpha = if (index < lives) 1f else 0.25f,
        )
    }

    fun DrawScope.drawCombo(run: RoofRun) {
        if (run.combo < SHOWS_COMBO_FROM) return
        val worth = run.combo.coerceAtMost(RunTuning.MOST_COMBO)
        val jump = 1 + (run.comboLeft - run.comboHolds + 0.2f).coerceAtLeast(0f)
        with(letters) {
            write(
                text = "×$worth",
                at = Offset(x = 326f, y = 126f),
                size = (30 + worth) * jump,
                colour = ComboColour,
                outline = OutlineColour,
            )
        }
        val corner = Offset(x = 296f, y = 154f)
        drawRect(
            color = Color(0x800C0816),
            topLeft = corner,
            size = Size(width = 60f, height = 5f),
        )
        drawRect(
            color = ComboColour,
            topLeft = corner,
            size = Size(width = 60 * run.comboLeft / run.comboHolds, height = 5f),
        )
    }

    /** The furthest you have ever been, hung in the sky. */
    fun DrawScope.drawBest(camera: Camera, colour: Color, text: String) {
        if (best < BEST_FROM) return
        val x = camera.across(best * RunTuning.METRE)
        if (x !in -90f..900f) return
        drawLine(
            color = colour,
            start = Offset(x = x, y = 334f),
            end = Offset(x = x, y = 640f),
            strokeWidth = 2f,
            pathEffect = dashes,
        )
        val width = text.length * 8f + 22
        drawRoundRect(
            color = colour,
            topLeft = Offset(x = x - width / 2, y = 306f),
            size = Size(width = width, height = 28f),
            cornerRadius = CornerRadius(14f),
        )
        with(letters) {
            write(text = text, at = Offset(x = x, y = 320f), size = 14f, colour = OutlineColour)
        }
    }
}
