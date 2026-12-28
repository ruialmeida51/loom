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
import androidx.compose.ui.geometry.Offset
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val HOP = 26f
private const val LARGER = 0.45f
private const val ASIDE = 12f
private const val WAY_OUT = 504f
private const val LANDS_AFTER = 90L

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
    val cardPlace = StagePlace.Card(card.id)
    val tablePlace = StagePlace.Table(card.id)
    // Where it was in the hand, asked before this card takes over its place.
    val inHand: Rect? = remember { stage?.areaOf(cardPlace) }
    val way = remember { Animatable(0f) }
    val out = remember { Animatable(0f) }
    LaunchedEffect(landed) {
        if (!landed) return@LaunchedEffect
        launch { way.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = 900f)) }
        delay(LANDS_AFTER)
        stage?.areaOf(tablePlace)?.let { stage.dust(at = it.bottomCenter, count = 5) }
        stage?.shake(strength = 3f)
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
            .stagePlace(stage = stage, place = tablePlace),
    ) {
        CardFace(
            modifier = Modifier
                .stagePlace(stage = stage, place = cardPlace)
                .graphicsLayer {
                    val left = 1 - way.value
                    val onTable = stage?.areaOf(tablePlace)
                    val start = onTable?.let { inHand?.center?.minus(it.center) }
                        ?: Offset.Zero
                    // It is nearest halfway, as if it were thrown.
                    val near = sin(way.value.coerceIn(0f, 1f) * PI).toFloat()
                    translationX = (start.x * left - out.value * WAY_OUT) * density
                    translationY = (start.y * left + low * ASIDE - hop * HOP / 3) * density
                    // For one frame nobody knows yet where it is.
                    alpha = if (onTable == null) 0f else 1f
                    val large = 1 + near * LARGER + hop * 0.16f - low * 0.1f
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
