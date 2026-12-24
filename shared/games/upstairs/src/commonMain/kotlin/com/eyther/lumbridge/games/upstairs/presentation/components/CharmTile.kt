package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.rules
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_asleep
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.DarkPane
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import com.eyther.lumbridge.games.upstairs.presentation.board.colour
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

internal val TileHeight = 84.dp
private val TileShape = RoundedCornerShape(16.dp)
private const val ASLEEP_ALPHA = 0.4f

/**
 * A charm with a few words under it.
 *
 * @param lit it is doing its work right now.
 * @param asleep it does nothing until the next hand.
 */
@Composable
internal fun CharmTile(
    charm: CharmDomain,
    tag: String,
    lit: Boolean,
    asleep: Boolean,
    sprites: SpriteSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(charm.words.name)
    val spoken = if (asleep) {
        stringResource(Res.string.charm_asleep, name)
    } else {
        stringResource(Res.string.charm_spoken, name, tag)
    }
    val scale by animateFloatAsState(
        targetValue = if (lit) 1.1f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 900f),
    )
    PictureTile(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (asleep) ASLEEP_ALPHA else 1f
            }
            .testTag("stairs_charm_${charm.name.lowercase()}"),
        picture = charm.picture,
        tag = tag,
        tagColour = if (lit) Gold else Color.White,
        edge = if (lit) Gold else charm.rules.rarity.colour.copy(alpha = 0.35f),
        spoken = spoken,
        sprites = sprites,
        onClick = onClick,
    )
}

/** @param end a price or anything else at the bottom. */
@Composable
internal fun PictureTile(
    picture: Picture,
    tag: String,
    spoken: String,
    sprites: SpriteSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tagColour: Color = Color.White,
    edge: Color = Color.Transparent,
    end: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .heightIn(min = TileHeight)
            .clip(TileShape)
            .background(DarkPane)
            .border(width = 2.dp, color = edge, shape = TileShape)
            .clickable(role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = spoken
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
            .padding(horizontal = 3.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        SpriteImage(modifier = Modifier.fillMaxWidth().height(42.dp), span = 50f) { middle ->
            drawPicture(sprites = sprites, picture = picture, at = middle)
        }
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
