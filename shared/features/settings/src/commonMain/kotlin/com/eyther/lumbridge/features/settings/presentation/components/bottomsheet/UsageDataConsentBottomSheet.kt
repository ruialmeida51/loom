package com.eyther.lumbridge.features.settings.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.settings.generated.resources.Res
import com.eyther.lumbridge.features.settings.generated.resources.consent_allow_all
import com.eyther.lumbridge.features.settings.generated.resources.consent_always_on
import com.eyther.lumbridge.features.settings.generated.resources.consent_analytics
import com.eyther.lumbridge.features.settings.generated.resources.consent_analytics_description
import com.eyther.lumbridge.features.settings.generated.resources.consent_crashes
import com.eyther.lumbridge.features.settings.generated.resources.consent_crashes_description
import com.eyther.lumbridge.features.settings.generated.resources.consent_message
import com.eyther.lumbridge.features.settings.generated.resources.consent_required
import com.eyther.lumbridge.features.settings.generated.resources.consent_required_description
import com.eyther.lumbridge.features.settings.generated.resources.consent_retry
import com.eyther.lumbridge.features.settings.generated.resources.consent_save
import com.eyther.lumbridge.features.settings.generated.resources.consent_title
import com.eyther.lumbridge.features.settings.generated.resources.consent_unavailable
import org.jetbrains.compose.resources.stringResource

/**
 * Two optional choices that both start off. Save keeps exactly what the switches show, so it is
 * the main button and saying yes to everything never looks like the expected answer.
 */
@Composable
fun UsageDataConsentBottomSheet(
    analytics: Boolean,
    crashReports: Boolean,
    analyticsAvailable: Boolean,
    crashReportsAvailable: Boolean,
    ready: Boolean,
    busy: Boolean,
    error: TextResource?,
    onAnalytics: (enabled: Boolean) -> Unit,
    onCrashReports: (enabled: Boolean) -> Unit,
    onAllowAll: () -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().testTag("usage_data_consent")) {
        Column(
            Modifier.weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            Text(
                stringResource(Res.string.consent_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                stringResource(Res.string.consent_message),
                style = MaterialTheme.typography.bodyMedium,
            )
            GroupedSurface {
                RequiredRow()
                LoomDivider()
                SwitchRow(
                    modifier = Modifier.testTag("consent_crashes"),
                    title = stringResource(Res.string.consent_crashes),
                    description = stringResource(
                        if (crashReportsAvailable) Res.string.consent_crashes_description
                        else Res.string.consent_unavailable,
                    ),
                    checked = crashReports,
                    onCheckedChange = onCrashReports,
                    enabled = ready && crashReportsAvailable && !busy,
                )
                LoomDivider()
                SwitchRow(
                    modifier = Modifier.testTag("consent_analytics"),
                    title = stringResource(Res.string.consent_analytics),
                    description = stringResource(
                        if (analyticsAvailable) Res.string.consent_analytics_description
                        else Res.string.consent_unavailable,
                    ),
                    checked = analytics,
                    onCheckedChange = onAnalytics,
                    enabled = ready && analyticsAvailable && !busy,
                )
            }
            error?.let { ErrorNotice(message = it) }
            if (!ready && error != null)
                LoomButton(
                    text = stringResource(Res.string.consent_retry),
                    onClick = onRetry,
                    loading = busy,
                )
        }
        Column(
            Modifier.fillMaxWidth().padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("consent_save"),
                text = stringResource(Res.string.consent_save),
                onClick = onSave,
                enabled = ready,
                loading = busy,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("consent_allow_all"),
                text = stringResource(Res.string.consent_allow_all),
                onClick = onAllowAll,
                enabled = ready && !busy,
            )
        }
    }
}

/** What Loom cannot run without, stated rather than offered as a switch nobody can move. */
@Composable
private fun RequiredRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
            .testTag("consent_required"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(Res.string.consent_required),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.consent_required_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(Res.string.consent_always_on),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
