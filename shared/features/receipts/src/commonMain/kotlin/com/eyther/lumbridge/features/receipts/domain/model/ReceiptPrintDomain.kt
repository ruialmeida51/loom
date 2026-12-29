package com.eyther.lumbridge.features.receipts.domain.model

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Everything the phone read off a photo.
 *
 * @param codes What its QR codes say.
 */
data class ReceiptPrintDomain(
    val lines: List<ReceiptLineDomain> = emptyList(),
    val codes: List<String> = emptyList(),
) {
    /**
     * The text row by row, as printed: a name and its price are read as two runs of text far
     * apart, and belong to one row.
     */
    fun rows(): List<String> {
        val tilt = tilt()
        val placed = lines
            .map { it.straightened(tilt = tilt) }
            .sortedBy { it.y }
        val rows = mutableListOf<MutableList<PlacedText>>()
        placed.forEach { text ->
            val row = rows.lastOrNull()
            if (row != null && row.holds(text)) row += text else rows += mutableListOf(text)
        }
        return rows.map { row ->
            row.sortedBy { it.x }.joinToString(separator = " ") { it.text.trim() }
        }
    }

    // The middle of all the slopes, so one crooked word does not turn the page.
    private fun tilt(): Double {
        val slopes = lines
            .filter { it.text.length >= LONG_TEXT }
            .map { atan2(y = it.endY - it.startY, x = it.endX - it.startX) }
            .sorted()
        return slopes.getOrElse(slopes.size / 2) { 0.0 }
    }

    private fun ReceiptLineDomain.straightened(tilt: Double): PlacedText {
        val middleX = (startX + endX) / 2
        val middleY = (startY + endY) / 2
        return PlacedText(
            text = text,
            x = middleX * cos(tilt) + middleY * sin(tilt),
            y = middleY * cos(tilt) - middleX * sin(tilt),
            height = height,
        )
    }

    private fun List<PlacedText>.holds(text: PlacedText): Boolean {
        val height = minOf(last().height, text.height)
        return abs(map { it.y }.average() - text.y) <= height * SAME_ROW
    }

    private data class PlacedText(
        val text: String,
        val x: Double,
        val y: Double,
        val height: Double,
    )

    private companion object {
        // Short words slope at random.
        const val LONG_TEXT = 6

        // How far apart two texts of one row may sit, as part of their height.
        const val SAME_ROW = 0.55
    }
}
