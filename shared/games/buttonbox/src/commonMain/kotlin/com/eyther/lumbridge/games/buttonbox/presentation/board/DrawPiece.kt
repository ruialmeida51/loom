package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels

// How large a pixel of the pictures is on the board.
internal const val PIXEL = 1.3f

internal fun DrawScope.drawPiece(
    sprites: PixelSheet,
    theme: BoxThemeDomain,
    placed: PlacedPiece,
) {
    when (val piece = placed.piece) {
        is BoxPieceDomain.Tool -> put(sprites, name = piece.tool.sprite, placed = placed)
        is BoxPieceDomain.Tin -> put(
            sprites = sprites,
            name = if (piece.lids > 1) DOUBLE_TIN else TIN,
            placed = placed,
        )
        is BoxPieceDomain.Key -> put(sprites, name = KEY, placed = placed)
        // The whole boss is drawn once, from its first place.
        is BoxPieceDomain.Boss -> if (piece.part == 0) {
            val middle = BoxPlaces.TILE * (piece.boss.size - 1) / 2
            put(
                sprites = sprites,
                name = piece.boss.sprite,
                placed = placed.copy(at = placed.at + Offset(x = middle, y = middle)),
            )
        }
        is BoxPieceDomain.Button -> {
            put(sprites, name = piece.kind.sprite(theme), placed = placed)
            when (piece.wrap) {
                BoxWrapDomain.KNOT -> put(sprites, name = KNOT, placed = placed, turn = 0f)
                BoxWrapDomain.MOTH ->
                    put(sprites, name = MOTH, placed = placed, turn = 0f, higher = 6f)
                null -> Unit
            }
        }
    }
}

private fun DrawScope.put(
    sprites: PixelSheet,
    name: String,
    placed: PlacedPiece,
    turn: Float = placed.turn,
    higher: Float = 0f,
) = drawPixels(
    sheet = sprites,
    sprite = sprites[name],
    at = placed.at - Offset(x = 0f, y = higher),
    scale = placed.scale * PIXEL,
    turn = turn,
)
