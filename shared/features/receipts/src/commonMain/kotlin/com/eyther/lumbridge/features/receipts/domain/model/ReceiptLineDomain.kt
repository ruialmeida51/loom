package com.eyther.lumbridge.features.receipts.domain.model

/**
 * One run of text the phone read, with the line through its middle. The photo may be tilted, so
 * start and end sit at different heights. Any unit will do; y grows downwards.
 */
data class ReceiptLineDomain(
    val text: String,
    val startX: Double,
    val startY: Double,
    val endX: Double,
    val endY: Double,
    val height: Double,
)
