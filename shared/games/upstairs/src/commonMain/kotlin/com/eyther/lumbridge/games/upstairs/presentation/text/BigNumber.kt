package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.decimal_mark
import com.eyther.lumbridge.games.upstairs.generated.resources.thousands_mark
import org.jetbrains.compose.resources.stringResource

private const val GROUP = 3
private const val WHOLE_DIGITS = 6
private const val DECIMALS = 2
private val Sizes = listOf("M", "B", "T")

/** Written out below a million, then such as 1.23M, and past every name such as 1.23e18. */
internal fun shortNumber(value: WholeNumber, thousandsMark: String, decimalMark: String): String {
    val digits = value.toString()
    if (digits.length <= WHOLE_DIGITS) {
        return digits.reversed().chunked(GROUP).joinToString(thousandsMark.reversed()).reversed()
    }
    val size = (digits.length - 1) / GROUP - 2
    val named = size < Sizes.size
    val whole = if (named) (digits.length - 1) % GROUP + 1 else 1
    val end = if (named) Sizes[size] else "e${digits.length - 1}"
    return digits.take(whole) + decimalMark + digits.drop(whole).take(DECIMALS) + end
}

/** Hundredths such as 150 as 1.5. Decimals that say nothing are left out. */
internal fun shortHundredths(
    value: WholeNumber,
    thousandsMark: String,
    decimalMark: String,
): String {
    val whole = shortNumber(
        value = value / WHOLE,
        thousandsMark = thousandsMark,
        decimalMark = decimalMark,
    )
    val decimals = value.toString().padStart(DECIMALS + 1, '0').takeLast(DECIMALS).trimEnd('0')
    val large = value >= wholeNumber(LARGE)
    return if (large || decimals.isEmpty()) whole else whole + decimalMark + decimals
}

private const val LARGE = 100_000

@Composable
internal fun bigNumber(value: WholeNumber): String = shortNumber(
    value = value,
    thousandsMark = stringResource(Res.string.thousands_mark),
    decimalMark = stringResource(Res.string.decimal_mark),
)

@Composable
internal fun hundredths(value: WholeNumber): String = shortHundredths(
    value = value,
    thousandsMark = stringResource(Res.string.thousands_mark),
    decimalMark = stringResource(Res.string.decimal_mark),
)
