package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain
import com.eyther.lumbridge.games.shedwar.domain.model.WarDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.again
import com.eyther.lumbridge.games.shedwar.generated.resources.best
import com.eyther.lumbridge.games.shedwar.generated.resources.lost_street_text
import com.eyther.lumbridge.games.shedwar.generated.resources.lost_text
import com.eyther.lumbridge.games.shedwar.generated.resources.lost_title
import com.eyther.lumbridge.games.shedwar.generated.resources.menu
import com.eyther.lumbridge.games.shedwar.generated.resources.next_door
import com.eyther.lumbridge.games.shedwar.generated.resources.took
import com.eyther.lumbridge.games.shedwar.generated.resources.won_street_text
import com.eyther.lumbridge.games.shedwar.generated.resources.won_street_title
import com.eyther.lumbridge.games.shedwar.generated.resources.won_text
import com.eyther.lumbridge.games.shedwar.generated.resources.won_title
import com.eyther.lumbridge.games.shedwar.presentation.text.time
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarResult
import org.jetbrains.compose.resources.stringResource

private const val VEIL = 0.6f

/** Who has the ladder now. */
@Composable
internal fun ResultPage(
    war: WarDomain,
    result: WarResult,
    record: ShedRecordDomain,
    sprites: SpriteSheet,
    onAgain: () -> Unit,
    onMenu: () -> Unit,
) {
    val street = war is WarDomain.Street
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = VEIL))
            .pointerInput(Unit) { detectTapGestures { } }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(LoomSpacing.content)
            .testTag("shed_result"),
        contentAlignment = Alignment.Center,
    ) {
        LoomCard(modifier = Modifier.widthIn(max = MaxWidth)) {
            DockPicture(
                modifier = Modifier.fillMaxWidth().height(110.dp),
                sprites = sprites,
                sprite = if (result.won) "ladder" else "gnome",
                span = 60f,
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title(war = war, won = result.won),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = text(war = war, won = result.won),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
                Fact(name = stringResource(Res.string.took), value = time(result.seconds))
                Fact(
                    name = stringResource(Res.string.best),
                    value = best(war = war, record = record),
                )
            }
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("shed_again"),
                text = stringResource(
                    if (street && result.won) Res.string.next_door else Res.string.again,
                ),
                onClick = onAgain,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("shed_menu"),
                text = stringResource(Res.string.menu),
                onClick = onMenu,
            )
        }
    }
}

@Composable
private fun title(war: WarDomain, won: Boolean): String = when {
    !won -> stringResource(Res.string.lost_title)
    war is WarDomain.Street -> stringResource(Res.string.won_street_title, war.street.number)
    else -> stringResource(Res.string.won_title)
}

@Composable
private fun text(war: WarDomain, won: Boolean): String = when (war) {
    is WarDomain.Street -> if (won) {
        stringResource(Res.string.won_street_text)
    } else {
        stringResource(Res.string.lost_street_text, war.street.number - 1)
    }
    is WarDomain.NextDoor ->
        stringResource(if (won) Res.string.won_text else Res.string.lost_text)
}

@Composable
private fun best(war: WarDomain, record: ShedRecordDomain): String = when (war) {
    is WarDomain.Street -> record.bestStreet.toString()
    is WarDomain.NextDoor -> record.quickest[war.feud]?.let { time(it) } ?: "-"
}

@Composable
private fun RowScope.Fact(name: String, value: String) = Column(
    modifier = Modifier
        .weight(1f)
        .clip(MaterialTheme.shapes.large)
        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
        .padding(LoomSpacing.medium),
) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(text = value, style = MaterialTheme.typography.titleLarge)
}
