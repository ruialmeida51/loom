package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import org.jetbrains.compose.resources.decodeToImageBitmap

private const val WITH_MARK = 8

/**
 * Reads a sheet: a picture, and a text with a line for each drawing on it. That is its name, its
 * corner, its size, its anchor and sometimes its mark, with a space between any two numbers.
 */
internal object PixelSheetReader {
    fun read(picture: ByteArray, text: String): PixelSheet = PixelSheet(
        image = picture.decodeToImageBitmap(),
        sprites = text.lineSequence().filter { it.isNotBlank() }.associate(::sprite),
    )

    private fun sprite(row: String): Pair<String, PixelSprite> {
        val words = row.split(' ')
        val numbers = words.drop(1).map { it.toInt() }
        val anchor = IntOffset(x = numbers[4], y = numbers[5])
        return words.first() to PixelSprite(
            corner = IntOffset(x = numbers[0], y = numbers[1]),
            size = IntSize(width = numbers[2], height = numbers[3]),
            anchor = anchor,
            mark = if (numbers.size == WITH_MARK) {
                IntOffset(x = numbers[6], y = numbers[7])
            } else {
                anchor
            },
        )
    }
}
