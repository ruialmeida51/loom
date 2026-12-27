package com.eyther.lumbridge.app.navigation.page

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.components.BusyNavigationGuard
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.components.HouseholdConfirmation
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.home.presentation.screen.MemberProfileScreen
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.MemberProfileScreenViewModelContract
import com.eyther.lumbridge.features.household.presentation.components.MemberMenu
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsHostViewModelContract
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** Somebody's profile, whose dots hold what an owner of the household may do about them. */
@Composable
internal fun MemberProfilePage(
    memberId: String,
    detailsViewModel: HouseholdDetailsHostViewModelContract,
    onBack: () -> Unit,
    onTasks: () -> Unit,
) {
    val viewModel: MemberProfileScreenViewModelContract = koinViewModel(key = memberId) {
        parametersOf(MemberProfileScreenViewModelContract.Params(memberId))
    }
    val state by detailsViewModel.state.platformCollectAsStateOnStart()
    val member = state.memberRows.firstOrNull { it.id == memberId && it.canManage }
    LaunchedEffect(detailsViewModel) { detailsViewModel.onProfileOpened() }
    FlowScaffold(
        title = "",
        onBack = onBack,
        backEnabled = !state.busy,
        actions = {
            member?.let { managed ->
                MemberMenu(
                    member = managed,
                    enabled = !state.busy,
                    onAction = { action ->
                        detailsViewModel.onMemberAction(memberId = memberId, action = action)
                    },
                )
            }
        },
    ) {
        MemberProfileScreen(
            viewModel = viewModel,
            onRefresh = detailsViewModel::onRefresh,
            onTasks = onTasks,
            feedback = state.successMessage,
            onFeedbackDismissed = detailsViewModel::onFeedbackDismissed,
        )
    }
    HouseholdConfirmation(viewModel = detailsViewModel)
    BusyNavigationGuard(busy = state.busy)
    HandleRedirects(
        memberId = memberId,
        redirectTo = state.redirectTo,
        onBack = onBack,
        onHandled = detailsViewModel::onRedirectHandled,
    )
}

@Composable
private fun HandleRedirects(
    memberId: String,
    redirectTo: HouseholdDetailsHostViewModelContract.RedirectTo?,
    onBack: () -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        val destination = redirectTo ?: return@LaunchedEffect
        onHandled()
        when (destination) {
            // The person can have been left for somebody else while they were being removed.
            is HouseholdDetailsHostViewModelContract.RedirectTo.MemberRemoved ->
                if (destination.memberId == memberId) onBack()
        }
    }
}
