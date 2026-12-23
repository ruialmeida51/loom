package com.eyther.lumbridge.features.settings.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.settings.domain.model.NotificationPermissionDomain
import com.eyther.lumbridge.features.settings.generated.resources.Res
import com.eyther.lumbridge.features.settings.generated.resources.notifications_prime_denied_message
import com.eyther.lumbridge.features.settings.generated.resources.notifications_prime_enable
import com.eyther.lumbridge.features.settings.generated.resources.notifications_prime_message
import com.eyther.lumbridge.features.settings.generated.resources.notifications_prime_not_now
import com.eyther.lumbridge.features.settings.generated.resources.notifications_prime_settings
import com.eyther.lumbridge.features.settings.generated.resources.notifications_prime_title
import org.jetbrains.compose.resources.stringResource

/** Asks once, before the phone does, so its own question only appears to someone who said yes. */
@Composable
fun NotificationsPrimeBottomSheet(
    permission: NotificationPermissionDomain,
    busy: Boolean,
    error: TextResource?,
    onEnable: () -> Unit,
    onNotNow: () -> Unit,
) {
    val isDenied = permission == NotificationPermissionDomain.DENIED
    val message = if (isDenied) {
        Res.string.notifications_prime_denied_message
    } else {
        Res.string.notifications_prime_message
    }
    val action = if (isDenied) {
        Res.string.notifications_prime_settings
    } else {
        Res.string.notifications_prime_enable
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notifications_prime")
            .padding(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        // Only the words scroll, so both answers stay in reach with large text.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            IconTile(glyph = Glyph.BELL, size = 72.dp, tone = LoomTone.SKY)
            Text(
                text = stringResource(Res.string.notifications_prime_title),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            error?.let { ErrorNotice(message = it) }
        }
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("notifications_enable"),
            text = stringResource(action),
            onClick = onEnable,
            loading = busy,
            enabled = permission != NotificationPermissionDomain.UNAVAILABLE,
        )
        LoomSecondaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.notifications_prime_not_now),
            onClick = onNotNow,
            enabled = !busy,
        )
    }
}
