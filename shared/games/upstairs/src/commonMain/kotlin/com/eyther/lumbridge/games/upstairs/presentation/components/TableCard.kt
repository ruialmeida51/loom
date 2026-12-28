package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.LocalStairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.StagePlace
import com.eyther.lumbridge.games.upstairs.presentation.board.stagePlace
import kotlin.math.PI
import kotlin.math.sin

private const val HOP = 26f
private const val LARGER = 0.45f
private const val ASIDE = 12f
private const val OUT = 1.2f
private const val WAY_OUT = 420f
private const val FROM_BELOW = 200f

/**
 * A played card. It flies here from where it was in the hand, slams down, and hops when it counts.
 *
 * @param landed it has been put down.
 * @param lit it counts right now.
 * @param ignored it counts for nothing.
 * @param gone it is swept off the table.
 */
@Composable
internal fun TableCard(
    card: CardDomain,
    width: Dp,
    landed: Boolean,
    lit: Boolean,
    ignored: Boolean,
    gone: Boolean,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
) {
    val stage = LocalStairsStage.current
    val place = StagePlace.Card(card.id)
    // Where it was in the hand, asked before this card takes over its place.
    val from: Rect? = remember { stage?.areaOf(place) }
    val here = StagePlace.Table(card.id)
    val way = remember { Animatable(0f) }
    val out = remember { Animatable(0f) }
    LaunchedEffect(landed) {
        if (landed) way.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 900f))
    }
    LaunchedEffect(gone) {
        if (gone) out.animateTo(1f, spring(dampingRatio = 1f, stiffness = 160f))
    }
    val hop by animateFloatAsState(
        targetValue = if (lit) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 1_100f),
    )
    val low by animateFloatAsState(if (ignored) 1f else 0f)
    Box(
        modifier
            .zIndex(if (lit) 1f else 0f)
            .size(width = width, height = cardHeight(width))
            .stagePlace(stage = stage, place = here),
    ) {
        CardFace(
            modifier = Modifier
                .stagePlace(stage = stage, place = place)
                .graphicsLayer {
                    val target = stage?.areaOf(here)
                    val rest = 1 - way.value
                    val start = if (from != null && target != null) from.center - target.center else null
                    val turn = sin(way.value.coerceIn(0f, 1f) * PI).toFloat()
                    translationX = (start?.x ?: 0f) * density * rest -
                        out.value * WAY_OUT * density * OUT
                    translationY = (start?.y ?: FROM_BELOW) * density * rest +
                        (low * ASIDE - hop * HOP / 3) * density
                    val large = 1 + turn * LARGER + hop * 0.16f - low * 0.1f
                    scaleX = large
                    scaleY = large
                    rotationZ = hop * -5 - out.value * 90
                },
            card = card,
            width = width,
            sprites = sprites,
            ignored = ignored,
            marked = lit,
        )
    }
}
