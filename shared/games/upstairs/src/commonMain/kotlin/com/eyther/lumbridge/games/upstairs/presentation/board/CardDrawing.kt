package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain

internal const val CARD_WIDTH = 60f
internal const val CARD_HEIGHT = 86f
private const val CORNER = 8f
private const val EDGE = 2.4f
private val Panel = Rect(left = 6f, top = 21f, right = 54f, bottom = 71f)
private val Sleeper = Offset(x = 30f, y = 49f)

/** Everything on a card but its letters, in units of [CARD_WIDTH] by [CARD_HEIGHT]. */
internal fun DrawScope.drawCard(card: CardDomain, sprites: SpriteSheet) {
    drawPaper(Paper)
    drawRoundRect(
        color = card.suit.colour,
        topLeft = Panel.topLeft,
        size = Panel.size,
        cornerRadius = CornerRadius(5f),
    )
    val large = card.rank == RankDomain.ACE
    drawPicture(
        sprites = sprites,
        picture = card.suit.picture,
        at = Sleeper,
        scale = if (large) 0.66f else 0.54f,
    )
    card.rank.hat?.let { hat ->
        drawPicture(sprites = sprites, picture = hat, at = Offset(x = 30f, y = 28f))
    }
    card.trim?.let { drawTrim(trim = it, sprites = sprites) }
}

/** The back of a card that is face down. */
internal fun DrawScope.drawCardBack(sprites: SpriteSheet) {
    drawPaper(DarkPane)
    drawRoundRect(
        color = Paper,
        topLeft = Offset(x = 6f, y = 6f),
        size = Size(width = CARD_WIDTH - 12, height = CARD_HEIGHT - 12),
        cornerRadius = CornerRadius(4f),
        alpha = 0.4f,
        style = Stroke(width = 1.5f),
    )
    drawPicture(
        sprites = sprites,
        picture = Picture("eye"),
        at = Offset(x = CARD_WIDTH / 2, y = CARD_HEIGHT / 2),
        scale = 0.9f,
    )
}

/** A shade over a card, or a ring around it. */
internal fun DrawScope.drawOverCard(colour: Color, alpha: Float = 1f, ring: Boolean = false) =
    drawRoundRect(
        color = colour,
        size = Size(width = CARD_WIDTH, height = CARD_HEIGHT),
        cornerRadius = CornerRadius(CORNER),
        alpha = alpha,
        style = if (ring) Stroke(width = EDGE * 1.6f) else Fill,
    )

private fun DrawScope.drawPaper(colour: Color) {
    drawOverCard(colour)
    drawRoundRect(
        color = Ink,
        topLeft = Offset(x = EDGE / 2, y = EDGE / 2),
        size = Size(width = CARD_WIDTH - EDGE, height = CARD_HEIGHT - EDGE),
        cornerRadius = CornerRadius(CORNER),
        style = Stroke(width = EDGE),
    )
}

// What was done to a card is pinned on its corner, and it is all around the picture.
private fun DrawScope.drawTrim(trim: TrimDomain, sprites: SpriteSheet) {
    drawRoundRect(
        color = trim.colour,
        topLeft = Panel.topLeft,
        size = Panel.size,
        cornerRadius = CornerRadius(5f),
        style = Stroke(width = 4f),
    )
    val at = Offset(x = 44f, y = 14f)
    drawCircle(color = Ink, radius = 11.5f, center = at)
    drawCircle(color = trim.colour, radius = 10f, center = at)
    drawPicture(sprites = sprites, picture = trim.picture, at = at, scale = 0.38f)
}

private val RankDomain.hat: Picture?
    get() = when (this) {
        RankDomain.JACK -> Picture(sprite = "gear_bow", scale = 1.1f)
        RankDomain.QUEEN -> Picture(sprite = "gear_cosy", scale = 0.8f)
        RankDomain.KING -> Picture(sprite = "gear_crown", scale = 1.1f)
        else -> null
    }

private val TrimDomain.picture: Picture
    get() = when (this) {
        TrimDomain.STARCHED -> TreatDomain.STARCH.picture
        TrimDomain.SPICED -> TreatDomain.HOT_SAUCE.picture
        TrimDomain.PATCHWORK -> TreatDomain.NEEDLE_AND_THREAD.picture
        TrimDomain.PORCELAIN -> TreatDomain.PORCELAIN_GLAZE.picture
        TrimDomain.HAUNTED -> TreatDomain.OUIJA_BOARD.picture
        TrimDomain.GILDED -> TreatDomain.GOLD_LEAF.picture
        TrimDomain.COSY -> TreatDomain.WOOLLY_JUMPER.picture
    }

private val TrimDomain.colour: Color
    get() = when (this) {
        TrimDomain.STARCHED -> Color(0xFFB9D8F2)
        TrimDomain.SPICED -> Color(0xFFFF9A6B)
        TrimDomain.PATCHWORK -> Color(0xFFF3A6CB)
        TrimDomain.PORCELAIN -> Color(0xFFFFFFFF)
        TrimDomain.HAUNTED -> Color(0xFFC6AEEB)
        TrimDomain.GILDED -> Color(0xFFFFD766)
        TrimDomain.COSY -> Color(0xFF8FD9CB)
    }
