package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.CARD_HEIGHT
import com.eyther.lumbridge.games.upstairs.presentation.board.CARD_WIDTH
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Night
import com.eyther.lumbridge.games.upstairs.presentation.board.drawCard
import com.eyther.lumbridge.games.upstairs.presentation.board.drawCardBack
import com.eyther.lumbridge.games.upstairs.presentation.board.drawOverCard
import com.eyther.lumbridge.games.upstairs.presentation.board.ink
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

private const val DIM = 0.62f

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
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
    hidden: Boolean = false,
    ignored: Boolean = false,
    marked: Boolean = false,
) {
    Box(modifier.size(width = width, height = cardHeight(width))) {
        Canvas(Modifier.fillMaxSize()) {
            scale(scale = size.width / CARD_WIDTH, pivot = Offset.Zero) {
                if (hidden) drawCardBack(sprites) else drawCard(card = card, sprites = sprites)
            }
        }
        if (!hidden) RankLetters(card = card, width = width)
        Canvas(Modifier.fillMaxSize()) {
            scale(scale = size.width / CARD_WIDTH, pivot = Offset.Zero) {
                if (ignored) drawOverCard(colour = Night, alpha = DIM)
                if (marked) drawOverCard(colour = Gold, ring = true)
            }
        }
    }
}

internal fun cardHeight(width: Dp): Dp = width * (CARD_HEIGHT / CARD_WIDTH)

@Composable
private fun BoxScope.RankLetters(card: CardDomain, width: Dp) {
    val letter = stringResource(card.rank.words.letter)
    val type = MaterialTheme.typography.titleLarge.copy(
        color = card.suit.ink,
        fontWeight = FontWeight.Bold,
    )
    val large = (width * 0.27f).asLetters()
    val small = (width * 0.17f).asLetters()
    Text(
        modifier = Modifier.padding(start = width * 0.11f, top = width * 0.02f),
        text = letter,
        style = type.copy(fontSize = large, lineHeight = large * 1.15f),
    )
    Text(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = width * 0.11f, bottom = width * 0.03f),
        text = letter,
        style = type.copy(fontSize = small, lineHeight = small * 1.1f),
    )
}
