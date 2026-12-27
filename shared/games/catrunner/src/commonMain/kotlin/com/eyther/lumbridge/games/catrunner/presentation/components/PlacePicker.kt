package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.place_opens
import com.eyther.lumbridge.games.catrunner.generated.resources.where
import com.eyther.lumbridge.games.catrunner.presentation.board.cardName
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import org.jetbrains.compose.resources.stringResource

private val CardWidth = 128.dp
private val CardHeight = 96.dp
private val CardShape = RoundedCornerShape(18.dp)
private const val PICTURE_SPAN = 72f
private const val CLOSED_ALPHA = 0.45f

/** Where the next run takes place. Those further on open with how far you have been. */
@Composable
internal fun PlacePicker(
    progress: CatProgressDomain,
    sheet: PixelSheet,
    onPlace: (place: PlaceDomain) -> Unit,
) = Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
    Text(
        text = stringResource(Res.string.where),
        style = MaterialTheme.typography.titleMedium,
    )
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        for (place in PlaceDomain.entries) {
            PlaceCard(
                place = place,
                isOpen = progress.isOpen(place),
                isChosen = place == progress.place,
                sheet = sheet,
                onClick = { onPlace(place) },
            )
        }
    }
}

@Composable
private fun PlaceCard(
    place: PlaceDomain,
    isOpen: Boolean,
    isChosen: Boolean,
    sheet: PixelSheet,
    onClick: () -> Unit,
) = Column(
    modifier = Modifier
        .width(CardWidth)
        .alpha(if (isOpen) 1f else CLOSED_ALPHA)
        .clip(CardShape)
        .selectable(
            selected = isChosen,
            enabled = isOpen,
            role = Role.RadioButton,
            onClick = onClick,
        )
        .testTag("place_${place.name}"),
) {
    SpriteImage(
        modifier = Modifier
            .width(CardWidth)
            .height(CardHeight)
            .clip(CardShape)
            .then(
                if (isChosen) {
                    Modifier.border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = CardShape,
                    )
                } else {
                    Modifier
                },
            ),
        span = PICTURE_SPAN,
    ) {
        drawPixels(sheet = sheet, sprite = sheet[place.cardName], at = Offset.Zero, scale = 1f)
    }
    Column(Modifier.padding(horizontal = LoomSpacing.extraSmall, vertical = LoomSpacing.small)) {
        Text(
            text = stringResource(place.nameText),
            style = MaterialTheme.typography.titleSmall,
        )
        if (!isOpen) {
            Text(
                text = stringResource(Res.string.place_opens, place.opensAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
