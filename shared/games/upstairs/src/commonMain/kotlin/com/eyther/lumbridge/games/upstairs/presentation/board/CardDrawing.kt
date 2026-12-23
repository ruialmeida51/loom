package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.presentation.text.does
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.text

internal const val CARD_WIDTH = 112f
internal const val CARD_HEIGHT = 159f
private const val FACE_WIDTH = 124f
private const val FACE_HEIGHT = 176f
private const val PICTURE_BOTTOM = 90f
private const val LONG_NAME = 12
private const val ONE_LINE = 18
private const val CARD_ART = 1.15f

/** Draws cards. [bodyLetters] are for what a card does, [letters] for everything else. */
internal class CardDrawing(
    private val sprites: SpriteSheet,
    private val words: FightWords,
    private val letters: BoardLetters,
    private val bodyLetters: BoardLetters,
) {
    private val top = Path().apply {
        addRoundRect(
            RoundRect(
                left = 4f,
                top = 4f,
                right = 120f,
                bottom = PICTURE_BOTTOM,
                topLeftCornerRadius = CornerRadius(14f),
                topRightCornerRadius = CornerRadius(14f),
            ),
        )
    }

    /** @param affordable a card there is no steam for is dimmed. */
    fun DrawScope.draw(
        card: HeldCardDomain,
        cost: Int,
        affordable: Boolean,
        at: Offset,
        size: Float = 1f,
        turn: Float = 0f,
        alpha: Float = 1f,
    ) = withTransform(
        transformBlock = {
            translate(left = at.x, top = at.y)
            if (turn != 0f) rotate(degrees = turn, pivot = Offset.Zero)
            val scale = size * CARD_WIDTH / FACE_WIDTH
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -FACE_WIDTH / 2, top = -FACE_HEIGHT / 2)
        },
    ) {
        val paper = Offset(x = 4f, y = 4f)
        val paperSize = Size(width = 116f, height = 168f)
        drawRoundRect(
            color = Paper,
            topLeft = paper,
            size = paperSize,
            cornerRadius = CornerRadius(14f),
            alpha = alpha,
        )
        drawPath(path = top, color = card.card.suit.colours.card, alpha = alpha)
        clipPath(top) {
            drawRays(
                at = Offset(x = 62f, y = 52f),
                radius = 90f,
                turn = 0f,
                colour = Color.White,
                alpha = 0.22f * alpha,
                count = 12,
            )
        }
        drawPicture(
            sprites = sprites,
            picture = card.card.picture,
            at = Offset(x = 66f, y = 52f),
            scale = CARD_ART,
            alpha = alpha,
        )
        drawWords(card = card, cost = cost, alpha = alpha)
        drawRoundRect(
            color = Ink,
            topLeft = paper,
            size = paperSize,
            cornerRadius = CornerRadius(14f),
            alpha = alpha,
            style = Stroke(width = 2f),
        )
        if (!affordable) {
            drawRoundRect(
                color = Night,
                topLeft = paper,
                size = paperSize,
                cornerRadius = CornerRadius(14f),
                alpha = 0.45f * alpha,
            )
        }
    }

    private fun DrawScope.drawWords(card: HeldCardDomain, cost: Int, alpha: Float) {
        val text = words.card(card)
        with(letters) {
            write(
                text = text.name,
                at = Offset(x = 62f, y = 103f),
                size = if (text.name.length > LONG_NAME) 12f else 15f,
                colour = if (card.sharp) SharpInk else Color(0xFF1A2224),
                alpha = alpha,
                width = 112f,
            )
        }
        with(bodyLetters) {
            write(
                text = text.does,
                at = Offset(x = 62f, y = if (text.does.length > ONE_LINE) 142f else 128f),
                size = 12.5f,
                colour = Color(0xFF3C4648),
                alpha = alpha,
                width = 108f,
            )
        }
        val corner = Offset(x = 20f, y = 20f)
        drawCircle(color = Night, radius = 14f, center = corner, alpha = alpha)
        drawCircle(
            color = Paper,
            radius = 14f,
            center = corner,
            alpha = alpha,
            style = Stroke(width = 2f),
        )
        with(letters) {
            write(text = cost.toString(), at = corner, size = 17f, colour = Gold, alpha = alpha)
        }
    }

    private companion object {
        val SharpInk = Color(0xFFA8401F)
    }
}
