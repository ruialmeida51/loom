package com.eyther.lumbridge.features.tasks.presentation.mapper

import kotlinx.datetime.LocalTime

private const val TIME_DIGITS = 2

internal fun LocalTime.hourAndMinute(): String =
    listOf(hour, minute).joinToString(separator = ":") {
        it.toString().padStart(length = TIME_DIGITS, padChar = '0')
    }
