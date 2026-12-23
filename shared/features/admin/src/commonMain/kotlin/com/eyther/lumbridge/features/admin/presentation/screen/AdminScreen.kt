package com.eyther.lumbridge.features.admin.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.admin.domain.model.AdminHealthDomain
import com.eyther.lumbridge.features.admin.domain.model.AdminStatisticsDomain
import com.eyther.lumbridge.features.admin.generated.resources.Res
import com.eyther.lumbridge.features.admin.generated.resources.admin_health
import com.eyther.lumbridge.features.admin.generated.resources.admin_numbers
import com.eyther.lumbridge.features.admin.generated.resources.admin_promise
import com.eyther.lumbridge.features.admin.presentation.components.HealthContent
import com.eyther.lumbridge.features.admin.presentation.components.NumbersContent
import com.eyther.lumbridge.features.admin.presentation.model.AdminTabUi
import com.eyther.lumbridge.features.admin.presentation.viewmodel.contracts.AdminScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun AdminScreen(viewModel: AdminScreenViewModelContract) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
    ) {
        InnerAdminScreen(
            tab = state.tab,
            statistics = state.statistics,
            health = state.health,
            loading = state.loading,
            error = state.loadError,
            onTab = viewModel::onTabSelected,
            onRetry = viewModel::onRefresh,
        )
    }
}

@Composable
private fun InnerAdminScreen(
    tab: AdminTabUi,
    statistics: AdminStatisticsDomain?,
    health: AdminHealthDomain?,
    loading: Boolean,
    error: TextResource?,
    onTab: (tab: AdminTabUi) -> Unit,
    onRetry: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("admin_content"),
        contentPadding = PaddingValues(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        item(key = "tabs") {
            SegmentedTabs(
                tabs = listOf(
                    SegmentedTab(
                        label = stringResource(Res.string.admin_numbers),
                        tag = "admin_numbers_tab",
                    ),
                    SegmentedTab(
                        label = stringResource(Res.string.admin_health),
                        tag = "admin_health_tab",
                    ),
                ),
                selectedIndex = tab.ordinal,
                onSelect = { index -> onTab(AdminTabUi.entries[index]) },
            )
        }
        item(key = "promise") {
            Text(
                text = stringResource(Res.string.admin_promise),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        error?.let { message ->
            item(key = "error") {
                Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                    RetryNotice(message = message, onRetry = onRetry)
                }
            }
        }
        if (loading) item(key = "loading") { LoadingCard() }
        item(key = tab) {
            when (tab) {
                AdminTabUi.NUMBERS -> statistics?.let { NumbersContent(statistics = it) }
                AdminTabUi.HEALTH -> health?.let { HealthContent(health = it) }
            }
        }
    }
}
