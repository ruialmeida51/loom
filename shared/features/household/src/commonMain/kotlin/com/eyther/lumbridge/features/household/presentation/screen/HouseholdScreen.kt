package com.eyther.lumbridge.features.household.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.PageHeading
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.households_add
import com.eyther.lumbridge.features.household.generated.resources.households_title
import com.eyther.lumbridge.features.household.presentation.components.FirstHomeContent
import com.eyther.lumbridge.features.household.presentation.components.HouseholdChoiceCard
import com.eyther.lumbridge.features.household.presentation.components.HouseholdStartCards
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun HouseholdScreen(
    viewModel: HouseholdScreenViewModelContract,
    onSelect: (household: HouseholdDomain) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
    currentHouseholdId: String? = null,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
    ) {
        InnerHouseholdScreen(
            currentHouseholdId = currentHouseholdId,
            items = state.items,
            loading = state.loading,
            isFirstHome = state.isFirstHome,
            error = state.error,
            onSelect = onSelect,
            onDismiss = viewModel::onDismissError,
            onCreate = onCreate,
            onJoin = onJoin,
        )
    }
}

@Composable
private fun InnerHouseholdScreen(
    currentHouseholdId: String?,
    items: List<HouseholdDomain>,
    loading: Boolean,
    isFirstHome: Boolean,
    error: TextResource?,
    onSelect: (household: HouseholdDomain) -> Unit,
    onDismiss: () -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
) {
    if (isFirstHome) {
        FirstHomeContent(onCreate = onCreate, onJoin = onJoin)
        return
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("households_content")
            .verticalScroll(rememberScrollState())
            .padding(LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        PageHeading(title = stringResource(Res.string.households_title))
        error?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismiss)
        }
        if (loading) LoadingRows()
        else {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
                items.forEach { household ->
                    HouseholdChoiceCard(
                        household = household,
                        current = household.id == currentHouseholdId,
                        enabled = true,
                        onClick = { onSelect(household) },
                    )
                }
            }
            GroupLabel(text = stringResource(Res.string.households_add))
            HouseholdStartCards(onCreate = onCreate, onJoin = onJoin)
        }
    }
}
