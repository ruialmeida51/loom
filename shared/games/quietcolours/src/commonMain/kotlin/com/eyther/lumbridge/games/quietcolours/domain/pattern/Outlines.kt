package com.eyther.lumbridge.games.quietcolours.domain.pattern

import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** The shapes every pattern is built from, as SVG paths. Angles are in radians. */
internal object Outlines {
    const val FULL_TURN = 6.283185307179586

    fun circle(x: Double, y: Double, radius: Double): String {
        val size = radius.short()
        val left = "${(x - radius).short()} ${y.short()}"
        val right = "${(x + radius).short()} ${y.short()}"

        return "M${left}A$size $size 0 1 0 ${right}A$size $size 0 1 0 ${left}Z"
    }

    fun rectangle(x: Double, y: Double, width: Double, height: Double): String =
        polygon(
            x to y,
            x + width to y,
            x + width to y + height,
            x to y + height,
        )

    fun polygon(vararg corners: Pair<Double, Double>): String =
        corners.joinToString(separator = "L", prefix = "M", postfix = "Z") { (x, y) ->
            "${x.short()} ${y.short()}"
        }

    /** A pointed leaf growing from [x], [y] towards [angle]. */
    fun leaf(x: Double, y: Double, length: Double, width: Double, angle: Double): String {
        fun at(along: Double, across: Double): String {
            val pointX = x + along * cos(angle) - across * sin(angle)
            val pointY = y + along * sin(angle) + across * cos(angle)
            return "${pointX.short()} ${pointY.short()}"
        }

        val bend = length * 0.45
        return "M${at(0.0, 0.0)}Q${at(bend, -width)} ${at(length, 0.0)}" +
            "Q${at(bend, width)} ${at(0.0, 0.0)}Z"
    }

    /**
     * A petal of a flower centred on [x], [y].
     *
     * @param inner How far from the centre it starts.
     * @param outer How far from the centre its tip is.
     * @param spread Half its width, as an angle.
     */
    fun petal(
        x: Double,
        y: Double,
        inner: Double,
        outer: Double,
        angle: Double,
        spread: Double,
    ): String {
        fun at(distance: Double, turn: Double): String =
            "${(x + distance * cos(turn)).short()} ${(y + distance * sin(turn)).short()}"

        val belly = inner + (outer - inner) * 0.65
        val left = at(inner, angle - spread * 0.55)
        val right = at(inner, angle + spread * 0.55)
        return "M${left}Q${at(belly, angle - spread * 1.15)} ${at(outer, angle)}" +
            "Q${at(belly, angle + spread * 1.15)} ${right}Z"
    }

    // Two decimals are finer than any screen, and keep a large pattern light.
    internal fun Double.short(): String = ((this * 100).roundToInt() / 100.0).toString()
}
