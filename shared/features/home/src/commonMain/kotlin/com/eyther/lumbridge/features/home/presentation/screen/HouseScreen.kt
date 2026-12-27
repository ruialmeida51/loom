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
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.ui_try_again
import com.eyther.lumbridge.features.home.presentation.components.HouseHeader
import com.eyther.lumbridge.features.home.presentation.components.HouseNews
import com.eyther.lumbridge.features.home.presentation.components.HousePeople
import com.eyther.lumbridge.features.home.presentation.components.HouseTiles
import com.eyther.lumbridge.features.home.presentation.model.HousePersonUi
import com.eyther.lumbridge.features.home.presentation.model.HouseTilesUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseScreenViewModelContract
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

// How far the faces reach up into the drawing.
private val FaceOverlap = 36.dp

/** The House tab: who lives here, what you keep together, and what everyone has been up to. */
@Composable
fun HouseScreen(
    viewModel: HouseScreenViewModelContract,
    householdName: String,
    successMessage: TextResource?,
    onFeedbackDismissed: () -> Unit,
    onSwitch: () -> Unit,
    onPerson: (memberId: String) -> Unit,
    onAccount: () -> Unit,
    onInvite: () -> Unit,
    onGames: () -> Unit,
    onDetails: () -> Unit,
    onDinner: () -> Unit,
    onSavings: () -> Unit,
    onWishlists: () -> Unit,
    onNotes: () -> Unit,
    onNews: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = successMessage, onDismiss = onFeedbackDismissed)
        },
    ) {
        InnerHouseScreen(
            householdName = householdName,
            people = state.people,
            canInvite = state.canInvite,
            tiles = state.tiles,
            news = state.news,
            loading = state.loading,
            error = state.loadError,
            onRetry = viewModel::onRefresh,
            onSwitch = onSwitch,
            onPerson = onPerson,
            onAccount = onAccount,
            onInvite = onInvite,
            onGames = onGames,
            onDetails = onDetails,
            onDinner = onDinner,
            onSavings = onSavings,
            onWishlists = onWishlists,
            onNotes = onNotes,
            onNews = onNews,
        )
    }
}

@Composable
private fun InnerHouseScreen(
    householdName: String,
    people: ImmutableList<HousePersonUi>,
    canInvite: Boolean,
    tiles: HouseTilesUi,
    news: ImmutableList<HouseActivityUi>,
    loading: Boolean,
    error: TextResource?,
    onRetry: () -> Unit,
    onSwitch: () -> Unit,
    onPerson: (memberId: String) -> Unit,
    onAccount: () -> Unit,
    onInvite: () -> Unit,
    onGames: () -> Unit,
    onDetails: () -> Unit,
    onDinner: () -> Unit,
    onSavings: () -> Unit,
    onWishlists: () -> Unit,
    onNotes: () -> Unit,
    onNews: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("house_content"),
        contentPadding = PaddingValues(bottom = LoomSpacing.content),
    ) {
        item(key = "people") {
            // The faces sit half on the drawing, so they are pulled up over its lower edge.
            Column(verticalArrangement = Arrangement.spacedBy(-FaceOverlap)) {
                HouseHeader(
                    name = householdName,
                    canInvite = canInvite,
                    onSwitch = onSwitch,
                    onDetails = onDetails,
                    onInvite = onInvite,
                )
                if (!loading)
                    HousePeople(
                        people = people,
                        canInvite = canInvite,
                        onPerson = onPerson,
                        onAccount = onAccount,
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
        if (!loading) {
            item(key = "tiles") {
                HouseTiles(
                    modifier = Modifier.padding(
                        start = LoomSpacing.content,
                        top = LoomSpacing.content,
                        end = LoomSpacing.content,
                    ),
                    tiles = tiles,
                    onDinner = onDinner,
                    onSavings = onSavings,
                    onWishlists = onWishlists,
                    onNotes = onNotes,
                    onGames = onGames,
                )
            }
            if (news.isNotEmpty())
                item(key = "news") {
                    HouseNews(
                        modifier = Modifier.padding(
                            start = LoomSpacing.content,
                            top = LoomSpacing.section,
                            end = LoomSpacing.content,
                        ),
                        news = news,
                        onSeeAll = onNews,
                    )
                }
        }
    }
}
