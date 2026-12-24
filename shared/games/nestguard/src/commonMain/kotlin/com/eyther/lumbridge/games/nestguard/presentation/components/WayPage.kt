package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingAction
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.WayDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.pick_way
import com.eyther.lumbridge.games.nestguard.generated.resources.sell_for
import com.eyther.lumbridge.games.nestguard.generated.resources.way_label
import com.eyther.lumbridge.games.nestguard.presentation.board.drawHelper
import com.eyther.lumbridge.games.nestguard.presentation.text.doesText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.text.titleText
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.WayOffer
import org.jetbrains.compose.resources.stringResource

private const val VEIL_ALPHA = 0.62f
private val WidestPage = 420.dp
private val HelperSize = 92.dp
private val WayPictureHeight = 84.dp

/** Two ways to go for a helper that has learnt everything else. The room waits behind it. */
@Composable
internal fun WayPage(
    choice: SpotChoice.PickWay,
    sprites: SpriteSheet,
    onWay: (way: WayDomain) -> Unit,
    onSell: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .testTag("nest_ways")
            .fillMaxSize()
            .background(Color.Black.copy(alpha = VEIL_ALPHA))
            .pointerInput(Unit) { detectTapGestures { onClose() } }
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(LoomSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(
            space = LoomSpacing.content,
            alignment = Alignment.CenterVertically,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.widthIn(max = WidestPage),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val (left, right) = choice.offers
            WayCard(
                modifier = Modifier.weight(1f),
                offer = left,
                sprites = sprites,
                onWay = onWay,
            )
            SpriteImage(modifier = Modifier.size(HelperSize), span = 60f) { middle ->
                drawHelper(
                    sprites = sprites,
                    helper = choice.built.helper,
                    at = middle,
                    scale = 1.2f,
                )
            }
            WayCard(
                modifier = Modifier.weight(1f),
                offer = right,
                sprites = sprites,
                onWay = onWay,
            )
        }
        FloatingAction(
            modifier = Modifier.testTag("nest_sell"),
            text = stringResource(Res.string.sell_for, choice.worth),
            onClick = onSell,
        )
        LoomCard(modifier = Modifier.widthIn(max = WidestPage)) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = choice.built.titleText(),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.pick_way),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun WayCard(
    offer: WayOffer,
    sprites: SpriteSheet,
    onWay: (way: WayDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    val way = offer.way
    val name = stringResource(way.nameText)
    val does = stringResource(way.doesText)
    val label = stringResource(Res.string.way_label, name, does, offer.price)
    LoomCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(LoomSpacing.medium),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        SpriteImage(
            modifier = Modifier.fillMaxWidth().height(WayPictureHeight),
            span = 74f,
        ) { middle ->
            drawHelper(
                sprites = sprites,
                helper = way.helper,
                at = middle + Offset(x = 0f, y = 10f),
                scale = 1.1f,
                way = way,
            )
        }
        CardText(text = name, style = MaterialTheme.typography.titleMedium)
        CardText(
            text = does,
            style = MaterialTheme.typography.bodyMedium,
            colour = MaterialTheme.colorScheme.onSurfaceVariant,
            lines = 2,
        )
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("nest_way_${way.name.lowercase()}")
                .semantics { contentDescription = label },
            text = offer.price.toString(),
            onClick = { onWay(way) },
            enabled = offer.affordable,
            compact = true,
        )
    }
}

@Composable
private fun CardText(
    text: String,
    style: TextStyle,
    colour: Color = Color.Unspecified,
    lines: Int = 1,
) = Text(
    modifier = Modifier.fillMaxWidth(),
    text = text,
    style = style,
    color = colour,
    textAlign = TextAlign.Center,
    minLines = lines,
)
