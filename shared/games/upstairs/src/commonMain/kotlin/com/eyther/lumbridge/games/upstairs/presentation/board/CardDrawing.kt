package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain

internal const val CARD_WIDTH = 40f
internal const val CARD_HEIGHT = 56f
internal const val CHARM_WIDTH = 40f
internal const val CHARM_HEIGHT = 46f
private const val FRAMES = 6
private const val FRAMES_PER_SECOND = 7

private val LetterAt = Offset(x = 4f, y = 4f)
private val WaxAt = Offset(x = 8f, y = 47f)

/**
 * Everything on a card, in units of [CARD_WIDTH] by [CARD_HEIGHT].
 *
 * @param letter what stands for its rank in the language of the phone.
 * @param seconds of real time, for a finish that glitters.
 */
internal fun DrawScope.drawCard(
    card: CardDomain,
    letter: String,
    sprites: PixelSheet,
    seconds: Float = 0f,
) {
    val suit = card.suit.name.lowercase()
    val paper = card.trim?.let { "paper_${it.name.lowercase()}" } ?: "paper"
    drawFlat(sprites = sprites, name = paper)
    drawFlat(sprites = sprites, name = "face_${card.rank.name.lowercase()}_$suit")
    drawFlat(sprites = sprites, name = "letter_${letter.lowercase()}_$suit", at = LetterAt)
    card.finish?.let { finish ->
        drawFinish(shape = "card", finish = finish, sprites = sprites, seconds = seconds)
    }
    card.wax?.let { drawFlat(sprites = sprites, name = it.picture, at = WaxAt) }
}

/** What a card, or the picture of a charm, is finished with. */
internal fun DrawScope.drawFinish(
    shape: String,
    finish: FinishDomain,
    sprites: PixelSheet,
    seconds: Float,
) {
    val name = "${shape}_${finish.name.lowercase()}"
    if (finish == FinishDomain.SEE_THROUGH) {
        drawFlat(sprites = sprites, name = name)
    } else {
        val frame = (seconds * FRAMES_PER_SECOND).toInt() % FRAMES
        drawFlat(sprites = sprites, name = "${name}_$frame")
    }
}

/** Draws one of the game's drawings where it belongs on what is drawn now. */
internal fun DrawScope.drawFlat(
    sprites: PixelSheet,
    name: String,
    at: Offset = Offset.Zero,
    alpha: Float = 1f,
) = drawPixels(sheet = sprites, sprite = sprites[name], at = at, scale = 1f, alpha = alpha)
