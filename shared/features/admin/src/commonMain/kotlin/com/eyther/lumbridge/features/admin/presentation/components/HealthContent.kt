package com.eyther.lumbridge.features.admin.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_database
import com.eyther.lumbridge.features.admin.generated.resources.admin_feeds
import com.eyther.lumbridge.features.admin.generated.resources.admin_limits
import com.eyther.lumbridge.features.admin.generated.resources.admin_notifications
import com.eyther.lumbridge.features.admin.generated.resources.admin_photos
import com.eyther.lumbridge.features.admin.generated.resources.admin_storage
import com.eyther.lumbridge.features.admin.generated.resources.admin_worker
import com.eyther.lumbridge.features.admin.presentation.mapper.feedsText
import com.eyther.lumbridge.features.admin.presentation.mapper.lastRunText
import com.eyther.lumbridge.features.admin.presentation.mapper.notificationsText
import com.eyther.lumbridge.features.admin.presentation.mapper.photosText
import com.eyther.lumbridge.features.admin.presentation.mapper.sizeText
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HealthContent(health: AdminHealthDomain, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.testTag("admin_health"),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        HealthSummaryCard(attentionCount = health.attentionCount)
        GroupedSurface {
            HealthRow(
                title = stringResource(Res.string.admin_worker),
                description = health.householdJob.lastRunText(now = health.checkedAt),
                glyph = Glyph.REPEAT,
                healthy = health.householdJobHealthy,
            )
            LoomDivider()
            HealthRow(
                title = stringResource(Res.string.admin_notifications),
                description = health.notificationsText(),
                glyph = Glyph.BELL,
                healthy = health.notificationsHealthy,
            )
            LoomDivider()
            HealthRow(
                title = stringResource(Res.string.admin_feeds),
                description = health.feedsText(),
                glyph = Glyph.FEED,
                healthy = health.feedsHealthy,
            )
            LoomDivider()
            HealthRow(
                title = stringResource(Res.string.admin_photos),
                description = health.photosText(),
                glyph = Glyph.PHOTO,
                healthy = health.photosHealthy,
            )
        }
        LimitsCard(health = health)
    }
}

@Composable
private fun LimitsCard(health: AdminHealthDomain) {
    AdminCard(title = stringResource(Res.string.admin_limits)) {
        ShareBar(
            title = stringResource(Res.string.admin_database),
            value = sizeText(
                bytes = health.databaseBytes,
                limit = AdminHealthDomain.FREE_DATABASE_BYTES,
            ),
            percent = health.databasePercent,
            warning = health.databasePercent >= AdminHealthDomain.NEARLY_FULL_PERCENT,
        )
        ShareBar(
            title = stringResource(Res.string.admin_storage),
            value = sizeText(
                bytes = health.storageBytes,
                limit = AdminHealthDomain.FREE_STORAGE_BYTES,
            ),
            percent = health.storagePercent,
            warning = health.storagePercent >= AdminHealthDomain.NEARLY_FULL_PERCENT,
        )
    }
}
