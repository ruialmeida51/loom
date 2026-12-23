package com.eyther.lumbridge.games.duststorm.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.clock
import com.eyther.lumbridge.games.duststorm.generated.resources.duration
import com.eyther.lumbridge.games.duststorm.generated.resources.midnight_hour
import org.jetbrains.compose.resources.stringResource

private const val NIGHT_MINUTES = 360
private const val HOUR = 60

/** The night starts at midnight and the sun comes up at six. */
@Composable
internal fun nightTime(seconds: Float): String {
    val minutes = (seconds / StormTuning.DAWN).coerceAtMost(1f).times(NIGHT_MINUTES).toInt()
    val hour = minutes / HOUR
    val shown = if (hour == 0) stringResource(Res.string.midnight_hour) else hour.toString()
    return stringResource(Res.string.clock, shown, twoDigits(minutes % HOUR))
}

@Composable
internal fun duration(seconds: Float): String {
    val whole = seconds.toInt()
    return stringResource(Res.string.duration, whole / HOUR, twoDigits(whole % HOUR))
}

private fun twoDigits(number: Int): String = number.toString().padStart(length = 2, padChar = '0')
