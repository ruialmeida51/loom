package com.eyther.lumbridge.games.common.presentation.sprites

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser

private const val HEX = 16
private const val OPAQUE = 0xFF000000L
private const val COLOUR_LETTERS = 6
private const val CHANNEL_BITS = 8
private const val COLOUR_BITS = 24
private const val CHANNEL = 0xFFL

/**
 * Reads a sprite file. A line starting with `@` names a sprite and each line below it is a shape:
 * `f colour path` is filled, `s colour width path` is a line, and `b fill colour width path` is
 * both. Colours are RRGGBB or RRGGBBAA.
 */
object SpriteReader {
    fun read(text: String): SpriteSheet {
        val sprites = mutableMapOf<String, MutableList<SpritePart>>()
        var parts = mutableListOf<SpritePart>()
        for (row in text.lineSequence()) {
            when {
                row.isBlank() -> Unit
                row.startsWith("@") -> {
                    parts = mutableListOf()
                    sprites[row.drop(1)] = parts
                }
                else -> parts += part(row)
            }
        }
        return SpriteSheet(sprites.mapValues { (_, shapes) -> Sprite(shapes) })
    }

    private fun part(row: String): SpritePart {
        val words = row.split(' ', limit = if (row.startsWith("b")) 5 else 4)
        return when (row.first()) {
            'f' -> SpritePart(
                path = path(row.split(' ', limit = 3)[2]),
                fill = colour(words[1]),
                line = null,
                stroke = null,
            )
            's' -> SpritePart(
                path = path(words[3]),
                fill = null,
                line = colour(words[1]),
                stroke = stroke(words[2]),
            )
            'b' -> SpritePart(
                path = path(words[4]),
                fill = colour(words[1]),
                line = colour(words[2]),
                stroke = stroke(words[3]),
            )
            else -> error("Not a shape: ${row.take(12)}")
        }
    }

    private fun path(data: String) = PathParser().parsePathString(data).toPath()

    private fun stroke(width: String) = Stroke(
        width = width.toFloat(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round,
    )

    private fun colour(letters: String): Color {
        val bits = letters.toLong(HEX)
        if (letters.length == COLOUR_LETTERS) return Color(OPAQUE or bits)
        return Color(((bits and CHANNEL) shl COLOUR_BITS) or (bits shr CHANNEL_BITS))
    }
}
