package com.eyther.lumbridge.features.notes.presentation.mapper

/** What opens the dialler with [phone] already typed. */
internal fun phoneLink(phone: String): String =
    "tel:" + phone.filter { it.isDigit() || it == '+' }
