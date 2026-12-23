package com.eyther.lumbridge.games.shedwar.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.time
import org.jetbrains.compose.resources.stringResource

private const val MINUTE = 60
private const val DIGITS = 2

/** Minutes and seconds, such as 4:07. */
@Composable
internal fun time(seconds: Int): String = stringResource(
    Res.string.time,
    seconds / MINUTE,
    (seconds % MINUTE).toString().padStart(length = DIGITS, padChar = '0'),
)
