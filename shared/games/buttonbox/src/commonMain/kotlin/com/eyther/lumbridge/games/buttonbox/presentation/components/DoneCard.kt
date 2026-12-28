package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.done_text
import com.eyther.lumbridge.games.buttonbox.generated.resources.done_title
import com.eyther.lumbridge.games.buttonbox.generated.resources.found
import com.eyther.lumbridge.games.buttonbox.generated.resources.next_drawer
import com.eyther.lumbridge.games.buttonbox.generated.resources.same_drawer
import com.eyther.lumbridge.games.buttonbox.presentation.text.nameText
import com.eyther.lumbridge.games.buttonbox.presentation.text.restoredText
import com.eyther.lumbridge.games.buttonbox.presentation.text.storyText
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.BoxDone
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The drawer is tidy. Shown over the board, which stays in sight. */
@Composable
internal fun DoneCard(
    done: BoxDone,
    shop: List<ShopPieceDomain>,
    sprites: PixelSheet,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.testTag("box_done"),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(LoomSpacing.content),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            done.restored?.let { restored ->
                RoomPicture(room = restored.room, back = shop, arriving = restored)
            }
            Spools(count = done.spools, sprites = sprites, size = 44.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(Res.string.done_title, done.drawer),
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text(
                    text = pluralStringResource(Res.plurals.done_text, done.swaps, done.swaps),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            done.restored?.let { restored -> RestoredText(restored) }
            done.keepsake?.let { keepsake -> FoundKeepsake(keepsake, sprites) }
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("box_next"),
                text = stringResource(Res.string.next_drawer),
                onClick = onNext,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.same_drawer),
                onClick = onAgain,
            )
        }
    }
}

@Composable
private fun RestoredText(restored: ShopPieceDomain) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stringResource(restored.room.restoredText, stringResource(restored.nameText)),
            style = MaterialTheme.typography.titleSmall,
        )
        Text(
            text = stringResource(restored.storyText),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FoundKeepsake(keepsake: KeepsakeDomain, sprites: PixelSheet) {
    val lilac = LoomColors.tone(LoomTone.LILAC)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = lilac.container,
        contentColor = lilac.content,
    ) {
        KeepsakeRow(
            modifier = Modifier.padding(LoomSpacing.medium),
            keepsake = keepsake,
            sprites = sprites,
            title = stringResource(Res.string.found, stringResource(keepsake.nameText)),
        )
    }
}
