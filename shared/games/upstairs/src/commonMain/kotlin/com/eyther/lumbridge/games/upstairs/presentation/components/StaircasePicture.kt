package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RankDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.WallTop
import com.eyther.lumbridge.games.upstairs.presentation.board.drawCard
import com.eyther.lumbridge.games.upstairs.presentation.board.drawFlat
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

private const val WIDTH = 220f
private const val HEIGHT = 104f
private const val CARD_SCALE = 0.62f
private val ThrownRank = RankDomain.SEVEN
private val HeroAt = Offset(x = 76f, y = 76f)

/** The hero at the bottom of the stairs, and something waiting further up. */
@Composable
internal fun StaircasePicture(
    hero: HeroDomain,
    sprites: PixelSheet?,
    modifier: Modifier = Modifier,
) {
    val letter = stringResource(ThrownRank.words.letter)
    Canvas(modifier.background(WallTop)) {
        if (sprites != null) drawStairs(hero = hero, sprites = sprites, letter = letter)
    }
}

private fun DrawScope.drawStairs(hero: HeroDomain, sprites: PixelSheet, letter: String) {
    // It fills the picture, and what does not fit is cut off all around.
    val large = maxOf(size.width / WIDTH, size.height / HEIGHT)
    clipRect {
        withTransform(
            transformBlock = {
                translate(
                    left = (size.width - WIDTH * large) / 2,
                    top = (size.height - HEIGHT * large) / 2,
                )
                scale(scale = large, pivot = Offset.Zero)
            },
        ) {
            drawFlat(sprites = sprites, name = "scene")
            drawFlat(sprites = sprites, name = hero.picture, at = HeroAt)
            drawThrownCards(sprites = sprites, letter = letter)
        }
    }
}

// A good hand on its way up.
private fun DrawScope.drawThrownCards(sprites: PixelSheet, letter: String) {
    SuitDomain.entries.forEachIndexed { index, suit ->
        withTransform(
            transformBlock = {
                translate(left = 98f + index * 22, top = 34f - index * 7)
                rotate(degrees = -14f + index * 10, pivot = Offset.Zero)
                scale(scale = CARD_SCALE, pivot = Offset.Zero)
            },
        ) {
            drawCard(
                card = CardDomain(id = index, rank = ThrownRank, suit = suit),
                letter = letter,
                sprites = sprites,
            )
        }
    }
}
