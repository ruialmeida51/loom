package com.eyther.lumbridge.features.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.house_details
import com.eyther.lumbridge.features.home.generated.resources.house_details_description
import com.eyther.lumbridge.features.home.generated.resources.house_games
import com.eyther.lumbridge.features.home.generated.resources.house_games_description
import com.eyther.lumbridge.features.home.generated.resources.ui_try_again
import com.eyther.lumbridge.features.home.presentation.components.HouseHeader
import com.eyther.lumbridge.features.home.presentation.components.HousePeople
import com.eyther.lumbridge.features.home.presentation.model.HousePersonUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

// How far the faces reach up into the drawing.
private val FaceOverlap = 36.dp

/** The House tab: who lives here, how things stand between you, and the way into the details. */
@Composable
fun HouseScreen(
    viewModel: HouseScreenViewModelContract,
    householdName: String,
    successMessage: TextResource?,
    onSwitch: () -> Unit,
    onPerson: (memberId: String) -> Unit,
    onInvite: () -> Unit,
    onGames: () -> Unit,
    onDetails: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = { SuccessSnackbar(message = successMessage) },
    ) {
        InnerHouseScreen(
            householdName = householdName,
            people = state.people,
            canInvite = state.canInvite,
            loading = state.loading,
            error = state.loadError,
            onRetry = viewModel::onRefresh,
            onSwitch = onSwitch,
            onPerson = onPerson,
            onInvite = onInvite,
            onGames = onGames,
            onDetails = onDetails,
        )
    }
}

@Composable
private fun InnerHouseScreen(
    householdName: String,
    people: ImmutableList<HousePersonUi>,
    canInvite: Boolean,
    loading: Boolean,
    error: TextResource?,
    onRetry: () -> Unit,
    onSwitch: () -> Unit,
    onPerson: (memberId: String) -> Unit,
    onInvite: () -> Unit,
    onGames: () -> Unit,
    onDetails: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("house_content"),
        contentPadding = PaddingValues(bottom = LoomSpacing.content),
    ) {
        item(key = "people") {
            // The faces sit half on the drawing, so they are pulled up over its lower edge.
            Column(verticalArrangement = Arrangement.spacedBy(-FaceOverlap)) {
                HouseHeader(name = householdName, onSwitch = onSwitch)
                if (!loading)
                    HousePeople(
                        people = people,
                        canInvite = canInvite,
                        onPerson = onPerson,
                        onInvite = onInvite,
                    )
            }
        }
        if (loading)
            item(key = "loading") {
                Box(modifier = Modifier.padding(LoomSpacing.content)) { LoadingRows() }
            }
        error?.let { message ->
            item(key = "error") {
                Box(modifier = Modifier.padding(LoomSpacing.content)) {
                    RetryNotice(
                        message = message,
                        onRetry = onRetry,
                        retryText = stringResource(Res.string.ui_try_again),
                    )
                }
            }
        }
        item(key = "details") {
            GroupedSurface(modifier = Modifier.padding(LoomSpacing.content)) {
                NavigationRow(
                    modifier = Modifier.testTag("open_games"),
                    title = stringResource(Res.string.house_games),
                    description = stringResource(Res.string.house_games_description),
                    glyph = Glyph.GAMEPAD,
                    onClick = onGames,
                )
                LoomDivider()
                NavigationRow(
                    modifier = Modifier.testTag("open_household_details"),
                    title = stringResource(Res.string.house_details),
                    description = stringResource(Res.string.house_details_description),
                    glyph = Glyph.HOUSEHOLD,
                    onClick = onDetails,
                )
            }
        }
    }
}
