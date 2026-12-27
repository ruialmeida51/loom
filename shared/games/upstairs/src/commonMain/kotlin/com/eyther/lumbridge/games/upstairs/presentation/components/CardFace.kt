package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.CARD_HEIGHT
import com.eyther.lumbridge.games.upstairs.presentation.board.CARD_WIDTH
import com.eyther.lumbridge.games.upstairs.presentation.board.drawCard
import com.eyther.lumbridge.games.upstairs.presentation.board.drawFlat
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

/**
 * One card, as large as [width].
 *
 * @param hidden face down.
 * @param ignored it does not count now, so it is dim.
 * @param marked a ring, because it is picked, goes well with the others or is being counted.
 */
@Composable
internal fun CardFace(
    card: CardDomain,
    width: Dp,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    ignored: Boolean = false,
    marked: Boolean = false,
) {
    val letter = stringResource(card.rank.words.letter)
    val seconds = rememberFinishSeconds(card.finish)
    Canvas(modifier.size(width = width, height = cardHeight(width))) {
        scale(scale = size.width / CARD_WIDTH, pivot = Offset.Zero) {
            if (hidden) {
                drawFlat(sprites = sprites, name = "back")
            } else {
                drawCard(card = card, letter = letter, sprites = sprites, seconds = seconds())
            }
            if (ignored) drawFlat(sprites = sprites, name = "card_veil")
            if (marked) drawFlat(sprites = sprites, name = "card_ring")
        }
    }
}

internal fun cardHeight(width: Dp): Dp = width * (CARD_HEIGHT / CARD_WIDTH)
