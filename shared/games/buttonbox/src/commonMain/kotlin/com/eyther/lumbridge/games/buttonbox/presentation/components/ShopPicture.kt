package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop
import com.eyther.lumbridge.games.buttonbox.presentation.board.PIXEL
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.common.presentation.sprites.rememberPixelSheet
import org.jetbrains.compose.resources.stringResource

private const val SHAPE = 1.5f
private const val WAIT_MILLIS = 450
private const val ARRIVE_MILLIS = 900
private const val NIGHT_ALPHA = 0.38f
private val Night = Color(0xFF221842)
private val ShopArea = PlayArea(top = 0f, bottom = 260f)

/**
 * Aunt Odile's shop with everything it has got back.
 *
 * @param arriving the one of [back] that is only just coming, if any is.
 */
@Composable
internal fun ShopPicture(
    back: List<ShopPieceDomain>,
    modifier: Modifier = Modifier,
    arriving: ShopPieceDomain? = null,
) {
    val sprites = rememberPixelSheet(file = SHOP_SPRITES, read = Res::readBytes)
    val arrival = remember(arriving) { Animatable(if (arriving == null) 1f else 0f) }
    LaunchedEffect(arrival, sprites) {
        if (sprites != null && arriving != null) {
            arrival.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = ARRIVE_MILLIS, delayMillis = WAIT_MILLIS),
            )
        }
    }
    val label = stringResource(Res.string.shop, back.size, ShopPieceDomain.entries.size)
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(SHAPE)
            .clip(MaterialTheme.shapes.extraLarge)
            .semantics { contentDescription = label },
    ) {
        if (sprites == null) return@Box
        BoardPicture(modifier = Modifier.fillMaxSize(), playArea = ShopArea) { area ->
            drawShop(area = area, sprites = sprites) { piece ->
                when (piece) {
                    arriving -> arrival.value
                    in back -> 1f
                    else -> 0f
                }
            }
        }
    }
}

/** @param presence of each thing: 0 while it is gone, 1 once it is back. */
private fun DrawScope.drawShop(
    area: Rect,
    sprites: PixelSheet,
    presence: (piece: ShopPieceDomain) -> Float,
) {
    drawThing(sprites = sprites, name = ROOM, alpha = 1f)
    for (piece in ShopOrder) {
        val here = presence(piece)
        piece.oldSprite?.let { old -> drawThing(sprites = sprites, name = old, alpha = 1 - here) }
        drawThing(sprites = sprites, name = piece.sprite, alpha = here)
    }
    val light = presence(ShopPieceDomain.LAMP)
    drawThing(sprites = sprites, name = GLOW, alpha = light)
    drawRect(
        color = Night,
        topLeft = area.topLeft,
        size = area.size,
        alpha = NIGHT_ALPHA * (1 - light),
    )
}

// Everything on this sheet is anchored to the corner of the room.
private fun DrawScope.drawThing(sprites: PixelSheet, name: String, alpha: Float) {
    if (alpha == 0f) return
    drawPixels(
        sheet = sprites,
        sprite = sprites[name],
        at = Offset.Zero,
        scale = PIXEL,
        alpha = alpha,
    )
}
