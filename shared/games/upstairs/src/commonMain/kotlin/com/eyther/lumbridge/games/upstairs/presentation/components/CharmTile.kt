package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_asleep
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_HEIGHT
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_WIDTH
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.drawFinish
import com.eyther.lumbridge.games.upstairs.presentation.board.drawFlat
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

internal val WidestTile = 76.dp
private const val FADED_ALPHA = 0.45f
private const val SEE_THROUGH_ALPHA = 0.6f
private const val STICKER_STEP = 11f

/**
 * A charm as a card, with a few words under it.
 *
 * @param lit it is doing its work right now.
 * @param asleep it does nothing until the next hand, or never again.
 */
@Composable
internal fun CharmTile(
    owned: OwnedCharmDomain,
    tag: String,
    lit: Boolean,
    asleep: Boolean,
    sprites: PixelSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(owned.charm.words.name)
    val spoken = if (asleep) {
        stringResource(Res.string.charm_asleep, name)
    } else {
        stringResource(Res.string.charm_spoken, name, tag)
    }
    val jump by animateFloatAsState(
        targetValue = if (lit) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = 900f),
    )
    PictureTile(
        modifier = modifier
            .graphicsLayer {
                scaleX = 1 + jump * 0.14f
                scaleY = 1 + jump * 0.14f
                rotationZ = jump * -4
            }
            .testTag("stairs_charm_${owned.charm.name.lowercase()}"),
        tag = tag,
        tagColour = if (lit) Gold else Color.White,
        spoken = spoken,
        onClick = onClick,
    ) {
        CharmPicture(
            charm = owned.charm,
            finish = owned.finish,
            stickers = owned.stickers,
            sprites = sprites,
            lit = lit,
            asleep = asleep,
        )
    }
}

/** The card of a charm, with its finish and whatever is wrong with it. */
@Composable
internal fun CharmPicture(
    charm: CharmDomain,
    finish: FinishDomain?,
    stickers: Set<StickerDomain>,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
    lit: Boolean = false,
    asleep: Boolean = false,
) {
    val seconds = rememberFinishSeconds(finish)
    Canvas(modifier.fillMaxWidth().aspectRatio(CHARM_WIDTH / CHARM_HEIGHT)) {
        scale(scale = size.width / CHARM_WIDTH, pivot = Offset.Zero) {
            val alpha = if (finish == FinishDomain.SEE_THROUGH) SEE_THROUGH_ALPHA else 1f
            drawFlat(sprites = sprites, name = charm.picture, alpha = alpha)
            if (finish != null) {
                drawFinish(shape = "charm", finish = finish, sprites = sprites, seconds = seconds())
            }
            stickers.forEachIndexed { index, sticker ->
                val at = Offset(x = 7f + index * STICKER_STEP, y = CHARM_HEIGHT - 6)
                drawFlat(sprites = sprites, name = sticker.picture, at = at)
            }
            if (asleep) drawFlat(sprites = sprites, name = "charm_veil", alpha = FADED_ALPHA)
            if (lit) drawFlat(sprites = sprites, name = "charm_ring")
        }
    }
}

/**
 * Something as a card, with a few words under it.
 *
 * @param end a price or anything else at the bottom.
 */
@Composable
internal fun PictureTile(
    tag: String,
    spoken: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tagColour: Color = Color.White,
    end: (@Composable () -> Unit)? = null,
    picture: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .widthIn(max = WidestTile)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .clearAndSetSemantics {
                contentDescription = spoken
                role = Role.Button
                this.onClick(label = null) {
                    onClick()
                    true
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        picture()
        Text(
            text = tag,
            style = MaterialTheme.typography.labelSmall,
            color = tagColour,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        end?.invoke()
    }
}
