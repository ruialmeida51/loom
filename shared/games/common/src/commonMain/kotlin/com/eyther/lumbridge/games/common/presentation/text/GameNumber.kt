package com.eyther.lumbridge.games.common.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.generated.resources.Res
import com.eyther.lumbridge.games.common.generated.resources.decimal_mark
import kotlin.math.floor
import org.jetbrains.compose.resources.stringResource

private const val LONGEST = 10_000.0
private const val THOUSAND = 1_000.0
private const val TENTHS = 10
private val Sizes = listOf("k", "M", "B", "T")

/** Whole below ten thousand and short above it, such as 56.5k. Games go on for a long time. */
@Composable
fun gameNumber(value: Double): String {
    if (value < LONGEST) return floor(value).toLong().toString()
    var short = value / THOUSAND
    var size = 0
    while (short >= THOUSAND && size < Sizes.lastIndex) {
        short /= THOUSAND
        size++
    }
    return oneDecimal(short) + Sizes[size]
}

@Composable
fun oneDecimal(value: Double): String {
    val tenths = floor(value * TENTHS).toLong()
    return "${tenths / TENTHS}${stringResource(Res.string.decimal_mark)}${tenths % TENTHS}"
}
