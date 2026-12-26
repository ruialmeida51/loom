package com.eyther.lumbridge.app.navigation.page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.components.TaskSheetsLayout
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.tasks.presentation.screen.TasksScreen
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun TasksPage(
    context: HouseholdContextDomain,
    accountAction: @Composable () -> Unit,
    onShown: () -> Unit,
    onDinner: () -> Unit,
    onBills: () -> Unit,
) {
    val viewModel: TasksScreenViewModelContract = koinViewModel()
    LaunchedEffect(Unit) { onShown() }
    val state by viewModel.state.platformCollectAsStateOnStart()
    NavigationBackHandler(
        state = rememberNavigationEventState(currentInfo = NavigationEventInfo.None),
        isBackEnabled = state.selecting,
        onBackCompleted = viewModel::onSelectionClosed,
    )
    ScreenAnalyticsEffect(screen = AnalyticsScreenDomain.TASKS)
    Scaffold { padding ->
        Box(Modifier.padding(padding).consumeWindowInsets(padding)) {
            TaskSheetsLayout(
                viewModel = viewModel,
                timeZone = context.timeZone,
                snackbarBottomPadding = FloatingActionContentPadding,
                primeOnOpen = true,
            ) {
                TasksScreen(
                    viewModel = viewModel,
                    accountAction = accountAction,
                    onDinner = onDinner,
                    onBills = onBills,
                )
            }
        }
    }
}
