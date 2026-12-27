package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerLeftDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.presentation.theme.OutlineColour
import com.eyther.lumbridge.games.catrunner.presentation.theme.colour

private const val ENDS_WITHIN = 1.4f
private const val BLINKS = 8f
private const val FLAMES = 14f
private const val PULLS_FROM = 84f
private const val PULLS = 1.4f
private const val FIRST_AT = 44f
private const val APART = 58f
private const val BADGE_DOWN = 128f
private const val BAR = 44f
private const val BAR_DOWN = 26f
private const val BAR_HIGH = 6f

/** What a power does to the cat, and how much of it is left. */
internal class PowerDrawing(private val pictures: RunPictures) {

    /**
     * What goes behind the cat.
     *
     * @param feet where the cat stands, and [middle] its middle.
     */
    fun DrawScope.drawBehind(run: RoofRun, feet: Offset, middle: Offset, seconds: Float) {
        for (power in run.powers) {
            if (!power.shows(seconds)) continue
            when (power.power) {
                PowerDomain.DASH -> with(pictures) {
                    val frame = (seconds * FLAMES).toInt() % 3
                    draw(name = "flame_$frame", at = middle - Offset(x = 16f, y = 0f))
                }
                PowerDomain.SPRINGS -> with(pictures) {
                    for (x in listOf(-16f, 14f)) draw(name = "coil", at = feet + Offset(x, 8f))
                }
                PowerDomain.MAGNET -> repeat(2) { index ->
                    val part = 1 - (seconds * PULLS + index / 2f) % 1
                    drawCircle(
                        color = PowerDomain.MAGNET.colour,
                        radius = PULLS_FROM * part,
                        center = middle,
                        alpha = 1 - part,
                        style = Stroke(width = PIXEL * 2),
                    )
                }
                PowerDomain.SHIELD -> Unit
            }
        }
    }

    fun DrawScope.drawBubble(run: RoofRun, middle: Offset, seconds: Float) {
        val shield = run.powers.firstOrNull { it.power == PowerDomain.SHIELD } ?: return
        if (shield.shows(seconds)) with(pictures) { draw(name = "around", at = middle) }
    }

    fun DrawScope.drawLeft(powers: List<PowerLeftDomain>, seconds: Float) =
        powers.forEachIndexed { index, power ->
            val at = Offset(x = FIRST_AT + index * APART, y = BADGE_DOWN)
            if (power.shows(seconds)) {
                with(pictures) { draw(name = power.power.spriteName, at = at) }
            }
            val corner = at + Offset(x = -BAR / 2, y = BAR_DOWN)
            drawRect(
                color = OutlineColour,
                topLeft = corner,
                size = Size(width = BAR, height = BAR_HIGH),
            )
            drawRect(
                color = Color.White,
                topLeft = corner + Offset(x = PIXEL, y = PIXEL),
                size = Size(
                    width = (BAR - PIXEL * 2) * (power.left / power.lasts).coerceIn(0f, 1f),
                    height = BAR_HIGH - PIXEL * 2,
                ),
            )
        }

    // It blinks when it is about to end.
    private fun PowerLeftDomain.shows(seconds: Float): Boolean =
        left > ENDS_WITHIN || (seconds * BLINKS).toInt() % 2 == 0
}
