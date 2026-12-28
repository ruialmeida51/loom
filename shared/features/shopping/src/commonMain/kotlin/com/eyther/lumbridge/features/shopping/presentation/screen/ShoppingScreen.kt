package com.eyther.lumbridge.features.shopping.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.eyther.lumbridge.core.presentation.components.CardSegmentRadius
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LoadingCard
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.cardSegment
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.reorder.HELD_ITEM_TILT
import com.eyther.lumbridge.core.presentation.components.reorder.HeldItemElevation
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.share.rememberTextSharer
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.action_undo
import com.eyther.lumbridge.features.shopping.generated.resources.basket_clear
import com.eyther.lumbridge.features.shopping.generated.resources.basket_title
import com.eyther.lumbridge.features.shopping.generated.resources.list_archived_shown
import com.eyther.lumbridge.features.shopping.generated.resources.lists_create
import com.eyther.lumbridge.features.shopping.generated.resources.lists_empty
import com.eyther.lumbridge.features.shopping.generated.resources.lists_empty_description
import com.eyther.lumbridge.features.shopping.generated.resources.ui_refresh_and_retry
import com.eyther.lumbridge.features.shopping.presentation.components.PendingShoppingItemRow
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingCheckboxWidth
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingDraftRow
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingEntryRow
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingHandleWidth
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingItemRow
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingListHeader
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingReorderHandle
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingReorderState
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingSummaryCard
import com.eyther.lumbridge.features.shopping.presentation.components.rememberShoppingReorderState
import com.eyther.lumbridge.features.shopping.presentation.mapper.shoppingListShareText
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowUi
import com.eyther.lumbridge.features.shopping.presentation.model.itemIds
import com.eyther.lumbridge.features.shopping.presentation.model.moveBlock
import com.eyther.lumbridge.features.shopping.presentation.model.neighbourOf
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val ChecklistRowSpacing = 0.dp // Rows join into one card; sections pad themselves.
private val CardInset = 8.dp

@Composable
fun ShoppingScreen(
    viewModel: ShoppingScreenViewModelContract,
    accountAction: @Composable () -> Unit,
    onScanReceipt: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val share = rememberTextSharer()
    val scope = rememberCoroutineScope()
    // Leaving Shopping (another tab, back, a sheet over it) keeps what was typed as an item.
    DisposableEffect(viewModel) { onDispose { viewModel.onAddInlineItem() } }
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRetry,
        snackbarHost = {
            SuccessSnackbar(
                message = state.undoMessage ?: state.successMessage,
                actionText = if (state.undoMessage != null) {
                    stringResource(Res.string.action_undo)
                } else {
                    null
                },
                actionEnabled = !state.busy && state.savingItemIds.isEmpty(),
                actionLoading = state.busy,
                onAction = viewModel::onUndo,
                onDismiss = if (state.undoMessage != null) {
                    viewModel::onDismissUndo
                } else {
                    viewModel::onFeedbackDismissed
                },
            )
        },
    ) {
        InnerShoppingScreen(
            accountAction = accountAction,
            onScanReceipt = onScanReceipt,
            lists = state.activeLists,
            selectedListId = state.selectedList?.id.orEmpty(),
            shownList = state.shownList,
            canManageList = !state.listsBusy && !state.loading,
            canToggleArchive = state.canToggleArchive,
            onEditList = viewModel::onOpenListForm,
            onArchiveList = viewModel::onArchiveList,
            onDeleteList = viewModel::onDeleteListRequested,
            onSelectList = viewModel::onListSelected,
            onReorderLists = viewModel::onReorderLists,
            uncheckedRows = state.uncheckedRows,
            nestingParentIds = state.nestingParentIds,
            indentedItemIds = state.indentedItemIds,
            completedItems = state.completedItems,
            toBuyCount = state.toBuyCount,
            basketCount = state.basketCount,
            canClearBasket = state.canClearBasket,
            editingItemId = state.editingItemId,
            editingName = state.editingName,
            draftName = state.draftName,
            onClearBasket = viewModel::onClearBasketRequested,
            onReorder = viewModel::onReorderItems,
            loading = state.loading,
            busy = state.busy || state.clearingBasket,
            savingItemIds = state.savingItemIds,
            inlineName = state.inlineName,
            entryRevision = state.entryRevision,
            hasList = state.selectedList != null,
            canAddInline = state.canAddInline,
            inlineError = state.inlineError,
            error = state.displayError,
            onName = viewModel::onInlineNameChanged,
            onAdd = viewModel::onAddInlineItem,
            onRetryEntry = viewModel::onRetryEntry,
            onDiscardEntry = viewModel::onDiscardEntry,
            onCreateList = { viewModel.onOpenListForm(null) },
            onShowLists = { viewModel.onListsVisibilityChanged(true) },
            onShowFavorites = { viewModel.onFavoritesVisibilityChanged(true) },
            onShare = {
                state.selectedList?.let { list ->
                    val items = state.uncheckedItems
                    val nested = state.indentedItemIds
                    scope.launch {
                        share(
                            shoppingListShareText(list = list, items = items, nestedIds = nested),
                        )
                    }
                }
            },
            onToggle = viewModel::onToggleItem,
            onStartEditing = viewModel::onStartEditing,
            onEditingName = viewModel::onEditingNameChanged,
            onEditingNext = viewModel::onEditingNext,
            onAddBelow = viewModel::onAddBelow,
            onEditingFinished = viewModel::onEditingFinished,
            onEditingDeleteEmpty = viewModel::onEditingDeleteEmpty,
            onDraftDeleteEmpty = viewModel::onDraftDeleteEmpty,
            onEntryDeleteEmpty = viewModel::onEntryDeleteEmpty,
            onDraftName = viewModel::onDraftNameChanged,
            onSubmitDraft = viewModel::onSubmitDraft,
            onDraftFinished = viewModel::onDraftFinished,
            onOpenItem = viewModel::onOpenItem,
            onNest = viewModel::onNestItem,
            onUnnest = viewModel::onUnnestItem,
            onDismiss = viewModel::onDismissError,
            onRetry = viewModel::onRetry,
        )
    }
    state.clearBasketConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.clearingBasket,
            error = state.clearBasketError,
            confirmationTag = "confirm_clear_basket",
            onConfirm = viewModel::onClearBasketConfirmed,
            onDismiss = viewModel::onClearBasketCancelled,
        )
    }
    state.itemDeleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.deletingSingleItem,
            error = state.itemDeleteError,
            confirmationTag = "confirm_delete_grocery",
            onConfirm = viewModel::onRemoveItemConfirmed,
            onDismiss = viewModel::onRemoveItemCancelled,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            error = state.formError,
            confirmationTag = "confirm_delete_list",
            onConfirm = viewModel::onConfirmDeleteList,
            onDismiss = viewModel::onCancelDeleteList,
        )
    }
}

@Composable
private fun InnerShoppingScreen(
    accountAction: @Composable () -> Unit,
    onScanReceipt: () -> Unit,
    lists: ImmutableList<ShoppingListDomain>,
    selectedListId: String,
    shownList: ShoppingListDomain?,
    canManageList: Boolean,
    canToggleArchive: Boolean,
    onEditList: (list: ShoppingListDomain) -> Unit,
    onArchiveList: (list: ShoppingListDomain) -> Unit,
    onDeleteList: (list: ShoppingListDomain) -> Unit,
    onSelectList: (listId: String) -> Unit,
    onReorderLists: (listIds: List<String>) -> Unit,
    uncheckedRows: ImmutableList<ShoppingRowUi>,
    nestingParentIds: ImmutableMap<String, String>,
    indentedItemIds: ImmutableSet<String>,
    completedItems: ImmutableList<ShoppingItemDomain>,
    toBuyCount: Int,
    basketCount: Int,
    canClearBasket: Boolean,
    editingItemId: String?,
    editingName: String,
    draftName: String,
    onClearBasket: () -> Unit,
    onReorder: (itemIds: List<String>) -> Unit,
    loading: Boolean,
    busy: Boolean,
    savingItemIds: ImmutableSet<String>,
    inlineName: String,
    entryRevision: Long,
    hasList: Boolean,
    canAddInline: Boolean,
    inlineError: TextResource?,
    error: TextResource?,
    onName: (name: String) -> Unit,
    onAdd: () -> Unit,
    onRetryEntry: (entryId: String) -> Unit,
    onDiscardEntry: (entryId: String) -> Unit,
    onCreateList: () -> Unit,
    onShowLists: () -> Unit,
    onShowFavorites: () -> Unit,
    onShare: () -> Unit,
    onToggle: (item: ShoppingItemDomain) -> Unit,
    onStartEditing: (item: ShoppingItemDomain) -> Unit,
    onEditingName: (name: String) -> Unit,
    onEditingNext: () -> Unit,
    onAddBelow: (item: ShoppingItemDomain) -> Unit,
    onEditingFinished: (itemId: String) -> Unit,
    onEditingDeleteEmpty: () -> Unit,
    onDraftDeleteEmpty: () -> Unit,
    onEntryDeleteEmpty: () -> Unit,
    onDraftName: (name: String) -> Unit,
    onSubmitDraft: () -> Unit,
    onDraftFinished: () -> Unit,
    onOpenItem: (item: ShoppingItemDomain) -> Unit,
    onNest: (item: ShoppingItemDomain) -> Unit,
    onUnnest: (item: ShoppingItemDomain) -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    // An archived list is only read until it is reopened.
    val archived = shownList?.archived == true
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val reorder = rememberShoppingReorderState(listState = listState, onReorder = onReorder)
    val shownRows = reorder.arrange(rows = uncheckedRows)
    fun moveOneStep(itemId: String, down: Boolean) {
        shownRows.moveBlock(itemId = itemId, down = down)?.let { onReorder(it.rows.itemIds()) }
    }
    LaunchedEffect(uncheckedRows) { reorder.onRowsChanged(rows = uncheckedRows) }
    val entryVisibility = remember { BringIntoViewRequester() }
    var entryFocused by remember { mutableStateOf(false) }
    KeepEntryInView(
        listState = listState,
        visibility = entryVisibility,
        // The header and the summary are the one item before the rows.
        entryIndex = 1 +
            (if (error != null) 1 else 0) +
            (if (loading) 1 else uncheckedRows.size),
        entryRevision = entryRevision,
        focused = entryFocused,
        reachable = !loading && hasList,
    )
    // Read by the row being typed in only, so a letter leaves the rest of the list alone.
    val typedInline by rememberUpdatedState(inlineName)
    val typedEdit by rememberUpdatedState(editingName)
    val typedDraft by rememberUpdatedState(draftName)
    LazyColumn(
        modifier = Modifier.fillMaxSize().imePadding().testTag("shopping_content"),
        state = listState,
        contentPadding = rootContentPadding(),
        verticalArrangement = Arrangement.spacedBy(ChecklistRowSpacing),
    ) {
        item(key = "list_selector") {
            // The summary shares this item: the entry row is scrolled to by its position.
            ShoppingListHeader(
                lists = lists,
                selectedListId = selectedListId,
                actionsEnabled = hasList && !busy && !loading,
                managedList = shownList,
                canManage = canManageList,
                canToggleArchive = canToggleArchive,
                onSelect = onSelectList,
                onReorder = onReorderLists,
                onManage = onShowLists,
                onCreate = onCreateList,
                onFavorites = onShowFavorites,
                onScanReceipt = onScanReceipt,
                onShare = onShare,
                onEdit = onEditList,
                onArchive = onArchiveList,
                onDelete = onDeleteList,
                accountAction = accountAction,
            )
            if (!loading && hasList)
                ShoppingSummaryCard(
                    modifier = Modifier.padding(vertical = LoomSpacing.content),
                    toBuyCount = toBuyCount,
                    basketCount = basketCount,
                )
        }
        if (!loading && archived)
            item(key = "archived_list") {
                Text(
                    modifier = Modifier.padding(vertical = LoomSpacing.content),
                    text = stringResource(
                        Res.string.list_archived_shown,
                        shownList?.name.orEmpty(),
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        error?.let { message ->
            item {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    onDismiss = onDismiss,
                    retryText = stringResource(Res.string.ui_refresh_and_retry),
                )
            }
        }
        when {
            loading -> item(key = "loading") { LoadingCard() }
            shownList == null && error == null -> item(key = "empty_lists") {
                Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
                    Text(
                        stringResource(Res.string.lists_empty),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(Res.string.lists_empty_description),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    LoomButton(
                        text = stringResource(Res.string.lists_create),
                        onClick = onCreateList,
                    )
                }
            }
        }
        if (!loading)
            itemsIndexed(
                shownRows,
                key = { _, row -> row.key },
                contentType = { _, _ -> "checklist_item" },
            ) { index, row ->
                val held = row.key in reorder.heldKeys
                Box(
                    Modifier
                        .reorderable(held = held, reorder = reorder, itemScope = this)
                        .cardSegment(
                            first = index == 0 || held,
                            last = held,
                            radius = if (held) HeldRowRadius else CardSegmentRadius,
                        )
                        .padding(horizontal = CardInset),
                ) {
                    when (row) {
                        is ShoppingRowUi.Item ->
                            ShoppingItemRow(
                                item = row.item,
                                busy = busy || archived || row.item.id in savingItemIds,
                                onToggle = onToggle,
                                onClick = { onStartEditing(row.item) },
                                onOpen = { onOpenItem(row.item) },
                                editing = row.item.id == editingItemId,
                                editingName = if (row.item.id == editingItemId) typedEdit else "",
                                onEditingName = onEditingName,
                                onEditingNext = onEditingNext,
                                onEditingFinished = onEditingFinished,
                                onEditingDeleteEmpty = onEditingDeleteEmpty,
                                indented = row.indented,
                                canNest = row.item.id in nestingParentIds,
                                canUnnest = row.item.parentId != null,
                                onNest = onNest,
                                onUnnest = onUnnest,
                                onAddBelow = onAddBelow,
                                handle = {
                                    ShoppingReorderHandle(
                                        modifier = Modifier.testTag("reorder_${row.item.name}"),
                                        itemId = row.item.id,
                                        name = row.item.displayName(),
                                        enabled = !busy && !archived,
                                        canMoveUp = shownRows.canReorder(row = row, down = false),
                                        canMoveDown = shownRows.canReorder(row = row, down = true),
                                        onStart = {
                                            focusManager.clearFocus()
                                            reorder.onStart(rows = shownRows, itemId = row.item.id)
                                        },
                                        onDrag = reorder::onDrag,
                                        onFinish = reorder::onFinish,
                                        onCancel = reorder::onCancel,
                                        onMoveUp = { moveOneStep(row.item.id, down = false) },
                                        onMoveDown = { moveOneStep(row.item.id, down = true) },
                                    )
                                },
                            )
                        is ShoppingRowUi.Pending ->
                            PendingShoppingItemRow(
                                name = row.entry.item.name,
                                error = row.entry.error,
                                indented = row.indented,
                                onRetry = { onRetryEntry(row.entry.item.id) },
                                onDiscard = { onDiscardEntry(row.entry.item.id) },
                            )
                        is ShoppingRowUi.Draft ->
                            ShoppingDraftRow(
                                value = typedDraft,
                                indented = row.indented,
                                onValue = onDraftName,
                                onNext = onSubmitDraft,
                                onFinished = onDraftFinished,
                                onDeleteEmpty = onDraftDeleteEmpty,
                            )
                    }
                }
            }
        if (hasList)
            item(key = "inline_entry") {
                Column(
                    Modifier.cardSegment(first = loading || uncheckedRows.isEmpty(), last = true)
                        .padding(horizontal = CardInset)
                ) {
                    ShoppingEntryRow(
                        modifier = Modifier.bringIntoViewRequester(entryVisibility).onFocusChanged {
                            entryFocused = it.hasFocus
                        },
                        value = typedInline,
                        enabled = !busy,
                        canSubmit = canAddInline,
                        onValue = onName,
                        onSubmit = onAdd,
                        onDeleteEmpty = onEntryDeleteEmpty,
                        onFocusLost = onAdd,
                    )
                    inlineError?.let {
                        Text(
                            modifier = Modifier.padding(
                                start = ShoppingHandleWidth + ShoppingCheckboxWidth,
                                bottom = LoomSpacing.medium,
                            ),
                            text = it.getString(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        if (!loading && completedItems.isNotEmpty()) {
            item(key = "basket_header") {
                GroupHeading(
                    modifier = Modifier
                        .padding(top = LoomSpacing.section, bottom = LoomSpacing.small)
                        .testTag("basket_header"),
                    text = stringResource(Res.string.basket_title),
                    action = if (archived) null else stringResource(Res.string.basket_clear),
                    actionEnabled = canClearBasket,
                    onAction = onClearBasket,
                )
            }
            itemsIndexed(completedItems, key = { _, item -> item.id }) { index, item ->
                Box(
                    Modifier.cardSegment(
                        first = index == 0,
                        last = index == completedItems.lastIndex,
                    )
                        .padding(horizontal = CardInset)
                ) {
                    ShoppingItemRow(
                        item = item,
                        busy = busy || archived || item.id in savingItemIds,
                        onToggle = onToggle,
                        onClick = { onOpenItem(item) },
                        indented = item.id in indentedItemIds,
                        canNest = item.id in nestingParentIds,
                        canUnnest = item.parentId != null,
                        onNest = onNest,
                        onUnnest = onUnnest,
                    )
                }
            }
        }
    }
}

/**
 * Follows the add line above the keyboard. On its own, so that each frame of the keyboard opening
 * composes this alone and not the list.
 */
@Composable
private fun KeepEntryInView(
    listState: LazyListState,
    visibility: BringIntoViewRequester,
    entryIndex: Int,
    entryRevision: Long,
    focused: Boolean,
    reachable: Boolean,
) {
    val keyboardHeight = WindowInsets.ime.getBottom(LocalDensity.current)
    LaunchedEffect(entryRevision, keyboardHeight, focused) {
        if (focused && reachable) {
            listState.animateScrollToItem(entryIndex)
            withFrameNanos {}
            visibility.bringIntoView()
        }
    }
}

private val HeldRowRadius = 18.dp

/** Held rows follow the finger above the others, which slide out of the way. */
@Composable
private fun Modifier.reorderable(
    held: Boolean,
    reorder: ShoppingReorderState,
    itemScope: LazyItemScope,
): Modifier = when {
    held ->
        zIndex(1f)
            .graphicsLayer {
                translationY = reorder.dragOffset
                rotationZ = HELD_ITEM_TILT
            }
            .shadow(elevation = HeldItemElevation, shape = MaterialTheme.shapes.medium)
    reorder.active ->
        with(itemScope) { animateItem(fadeInSpec = null, fadeOutSpec = null) }
    else -> this
}

private fun List<ShoppingRowUi>.canReorder(row: ShoppingRowUi.Item, down: Boolean): Boolean =
    neighbourOf(itemId = row.item.id, down = down) != null
