package com.eyther.lumbridge.app.navigation.page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterShoppingBottomSheets
import com.eyther.lumbridge.app.navigation.components.ScreenAnalyticsEffect
import com.eyther.lumbridge.app.navigation.model.sheet.ShoppingSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.HandleBottomSheet
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsScreenDomain
import com.eyther.lumbridge.features.shopping.presentation.screen.ShoppingScreen
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingScreenViewModelContract
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ShoppingPage(accountAction: @Composable () -> Unit, onScanReceipt: () -> Unit) {
    ScreenAnalyticsEffect(screen = AnalyticsScreenDomain.SHOPPING)
    val viewModel: ShoppingScreenViewModelContract = koinViewModel()
    DisposableEffect(viewModel) { onDispose { viewModel.onDismissUndo() } }
    val state by viewModel.state.platformCollectAsStateOnStart()
    val controller = rememberBottomSheetController()
    val requestedSheet = when {
        state.showListForm -> ShoppingSheets.ShoppingListName
        state.showLists -> ShoppingSheets.ShoppingLists
        state.showAdd -> ShoppingSheets.ShoppingItem
        state.openItemDraft != null -> ShoppingSheets.ShoppingItemDetails
        state.showFavorites -> ShoppingSheets.ShoppingFavorites
        state.movingItem != null -> ShoppingSheets.ShoppingMove
        else -> null
    }
    RegisterShoppingBottomSheets(controller = controller, viewModel = viewModel)
    HandleBottomSheet(controller = controller, sheet = requestedSheet)
    Scaffold { padding ->
        Box(Modifier.padding(padding).consumeWindowInsets(padding)) {
            BottomSheetLayout(
                controller = controller,
                dismissEnabled = !state.openItemBusy,
                onDismissed = {
                    when {
                        state.showListForm -> viewModel.onCloseListForm()
                        state.showLists -> viewModel.onListsVisibilityChanged(false)
                        state.showFavorites -> viewModel.onFavoritesVisibilityChanged(false)
                        state.openItemDraft != null -> viewModel.onCloseItem()
                        state.movingItem != null -> viewModel.onMoveDismissed()
                        else -> viewModel.onAddSheetVisibilityChanged(false)
                    }
                },
            ) {
                ShoppingScreen(
                    viewModel = viewModel,
                    accountAction = accountAction,
                    onScanReceipt = onScanReceipt,
                )
            }
        }
    }
}
