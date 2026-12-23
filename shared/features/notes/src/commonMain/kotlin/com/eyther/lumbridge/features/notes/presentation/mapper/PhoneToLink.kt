package com.eyther.lumbridge.features.notes.presentation.mapper

import kotlinx.coroutines.flow.filter

/** What opens the dialler with [phone] already typed. */
internal fun phoneLink(phone: String): String =
    "tel:" + phone.filter { it.isDigit() || it == '+' }
