package com.eyther.lumbridge.features.admin.domain.model



/** This count as a whole percentage of [total], never above 100. */
internal fun Long.percentOf(total: Long): Int =
    if (total <= 0L) 0 else (this * 100 / total).coerceIn(0L, 100L).toInt()
