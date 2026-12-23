package com.eyther.lumbridge.games.buttonbox.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private const val PIECE_SCALE = 1.06f

internal fun DrawScope.drawPiece(
    sprites: SpriteSheet,
    theme: BoxThemeDomain,
    placed: PlacedPiece,
) {
    val scale = placed.scale * PIECE_SCALE
    when (val piece = placed.piece) {
        is BoxPieceDomain.Tool -> drawSprite(
            sprite = sprites[piece.tool.sprite],
            at = placed.at,
            scale = scale,
            turn = placed.turn + piece.tool.turn,
        )
        is BoxPieceDomain.Button -> {
            drawSprite(
                sprite = sprites[piece.kind.sprite(theme)],
                at = placed.at,
                scale = scale,
                turn = placed.turn,
            )
            when (piece.wrap) {
                BoxWrapDomain.KNOT ->
                    drawSprite(sprite = sprites["knot"], at = placed.at, scale = scale * 0.95f)
                BoxWrapDomain.MOTH -> drawSprite(
                    sprite = sprites["moth"],
                    at = placed.at - Offset(x = 0f, y = 6f),
                    scale = scale * 1.15f,
                )
                null -> Unit
            }
        }
    }
}
