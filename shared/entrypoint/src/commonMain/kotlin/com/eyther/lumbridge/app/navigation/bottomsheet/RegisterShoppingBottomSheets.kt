package com.eyther.lumbridge.app.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.ShoppingSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet.ShoppingFavoritesBottomSheet
import com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet.ShoppingItemBottomSheet
import com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet.ShoppingItemDetailsBottomSheet
import com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet.ShoppingListNameBottomSheet
import com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet.ShoppingListsBottomSheet
import com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet.ShoppingMoveBottomSheet
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingScreenViewModelContract

/** Adding an item, one already there, the lists, one's name, the favourites, and moving an item. */
@Composable
internal fun RegisterShoppingBottomSheets(
    controller: BottomSheetController,
    viewModel: ShoppingScreenViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<ShoppingSheets.ShoppingItem> {
        ShoppingItemBottomSheet(
            name = state.name,
            quantity = state.quantity,
            category = state.category,
            busy = state.busy,
            formError = state.formError,
            onShowAdd = viewModel::onAddSheetVisibilityChanged,
            onName = viewModel::onItemNameChanged,
            onQuantity = viewModel::onQuantityChanged,
            onCategory = viewModel::onCategoryChanged,
            onSave = viewModel::onSaveItem,
            onDismiss = viewModel::onDismissError,
        )
    }
    controller.registerBottomSheet<ShoppingSheets.ShoppingItemDetails> {
        state.openItemDraft?.let { item ->
            ShoppingItemDetailsBottomSheet(
                item = item,
                name = state.name,
                quantity = state.quantity,
                category = state.category,
                busy = state.openItemBusy,
                error = state.formError,
                canMove = state.activeLists.size > 1,
                canNest = item.id in state.nestingParentIds,
                onName = viewModel::onItemNameChanged,
                onQuantity = viewModel::onQuantityChanged,
                onCategory = viewModel::onCategoryChanged,
                onFavorite = viewModel::onToggleFavorite,
                onMove = viewModel::onMoveRequested,
                onNest = viewModel::onNestItem,
                onUnnest = viewModel::onUnnestItem,
                onDelete = viewModel::onRemoveItem,
                onSave = viewModel::onSaveOpenItem,
                onClose = viewModel::onCloseItem,
                onDismissError = viewModel::onDismissError,
            )
        }
    }
    controller.registerBottomSheet<ShoppingSheets.ShoppingLists> {
        ShoppingListsBottomSheet(
            lists = state.managedLists,
            onSelect = viewModel::onListSelected,
            busy = state.listsBusy,
            error = state.error,
            onCreate = { viewModel.onOpenListForm(null) },
            onReorder = viewModel::onReorderLists,
            onDismiss = viewModel::onDismissError,
        )
    }
    controller.registerBottomSheet<ShoppingSheets.ShoppingListName> {
        ShoppingListNameBottomSheet(
            listName = state.listName,
            listIcon = state.listIcon,
            editing = state.editsList,
            busy = state.busy,
            formError = state.formError,
            onCloseListForm = viewModel::onCloseListForm,
            onListName = viewModel::onListNameChanged,
            onListIcon = viewModel::onListIconChanged,
            onSaveList = viewModel::onSaveList,
            onDismiss = viewModel::onDismissError,
        )
    }
    controller.registerBottomSheet<ShoppingSheets.ShoppingFavorites> {
        ShoppingFavoritesBottomSheet(
            favorites = state.favorites,
            busy = state.busy || state.savingItemIds.isNotEmpty(),
            error = state.displayError,
            onReuse = viewModel::onReuseItem,
            onRemoveFavorite = viewModel::onToggleFavorite,
            onDismissError = viewModel::onDismissError,
        )
    }
    controller.registerBottomSheet<ShoppingSheets.ShoppingMove> {
        state.movingItem?.let { item ->
            ShoppingMoveBottomSheet(
                itemName = item.name,
                targets = state.moveTargets,
                busy = state.busy || item.id in state.savingItemIds,
                onMove = { listId -> viewModel.onMoveItem(item, listId) },
            )
        }
    }
}
