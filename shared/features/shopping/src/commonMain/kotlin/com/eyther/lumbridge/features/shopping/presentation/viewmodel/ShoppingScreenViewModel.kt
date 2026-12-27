package com.eyther.lumbridge.features.shopping.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.errors.AppError
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.errorOrNull
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ACTION_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsActionDomain
import com.eyther.lumbridge.features.analytics.domain.model.AnalyticsEventDomain
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.shopping.domain.errors.ShoppingError
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListIconDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.DeleteShoppingListUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingListOrderStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.RemoveCompletedShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.ReorderShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingItemUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingListOrderUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingListUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SelectShoppingListUseCase
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.basket_cleared
import com.eyther.lumbridge.features.shopping.generated.resources.error_item_not_found
import com.eyther.lumbridge.features.shopping.generated.resources.favorite_updated
import com.eyther.lumbridge.features.shopping.generated.resources.item_moved
import com.eyther.lumbridge.features.shopping.generated.resources.item_removed
import com.eyther.lumbridge.features.shopping.generated.resources.item_restored
import com.eyther.lumbridge.features.shopping.generated.resources.item_updated
import com.eyther.lumbridge.features.shopping.generated.resources.items_added
import com.eyther.lumbridge.features.shopping.presentation.mapper.toShoppingTextResource
import com.eyther.lumbridge.features.shopping.presentation.model.PendingReorderUi
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingEntryUi
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowUi
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingScreenViewModelContract
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingState
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val TAG = "ShoppingScreenViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingScreenViewModel(
    private val getShoppingStreamUseCase: GetShoppingStreamUseCase,
    private val getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
    private val getShoppingListOrderStreamUseCase: GetShoppingListOrderStreamUseCase,
    private val saveShoppingListOrderUseCase: SaveShoppingListOrderUseCase,
    private val selectShoppingListUseCase: SelectShoppingListUseCase,
    private val addShoppingItemsUseCase: AddShoppingItemsUseCase,
    private val reorderShoppingItemsUseCase: ReorderShoppingItemsUseCase,
    private val saveShoppingItemUseCase: SaveShoppingItemUseCase,
    private val saveShoppingListUseCase: SaveShoppingListUseCase,
    private val removeCompletedShoppingItemsUseCase: RemoveCompletedShoppingItemsUseCase,
    private val deleteShoppingListUseCase: DeleteShoppingListUseCase,
    private val trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
    private val logManager: LogManager,
) : ShoppingScreenViewModelContract() {

    private data class InnerInputState(
        val name: String = "",
        val inlineName: String = "",
        val editingName: String = "",
        val draftName: String = "",
        val quantity: String = "",
        val category: String = "Produce",
        val listName: String = "",
        val listIcon: ShoppingListIconDomain = ShoppingListIconDomain.BAG,
    )

    private data class UndoChange(
        val before: List<ShoppingItemDomain>,
        val afterVersions: Map<String, Long>,
    )

    private val inputState = MutableStateFlow(InnerInputState())
    private val refreshRequests = MutableStateFlow(0)
    private val entryRequests = Channel<ShoppingEntryUi>(capacity = Channel.UNLIMITED)
    private var pendingItemUpdates: Map<String, ShoppingItemDomain> = emptyMap()
    private var reorders: Map<String, PendingReorderUi> = emptyMap() // By list.
    private val pendingPositions: Map<String, Long>
        get() = reorders.values.fold(emptyMap()) { all, list -> all + list.positions }
    private val reorderMutex = Mutex()
    private var acknowledgedItems: Map<String, ShoppingItemDomain> = emptyMap()

    // Those already saved when the current load started, so what it answers is newer than them.
    private var settledItems: Map<String, ShoppingItemDomain> = emptyMap()
    private var openedItem: ShoppingItemDomain? = null // As loaded, without what was typed since.
    private var editingList: ShoppingListDomain? = null
    private var requestIds: List<String> = emptyList()
    private var newListId: String = newId()
    private var feedbackJob: Job? = null
    private var undoChange: UndoChange? = null
    private var undoExpiryJob: Job? = null
    private var undoRevision: Long = 0L

    private val mutableState = MutableStateFlow(
        ShoppingState(selectedListId = getShoppingSelectionStreamUseCase().value.orEmpty()),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    name = input.name,
                    inlineName = input.inlineName,
                    editingName = input.editingName,
                    draftName = input.draftName,
                    quantity = input.quantity,
                    category = input.category,
                    listName = input.listName,
                    listIcon = input.listIcon,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            getShoppingSelectionStreamUseCase().updateState(state) { id ->
                copy(
                    selectedListId = if (snapshot.activeLists.isEmpty()) {
                        id.orEmpty()
                    } else {
                        snapshot.resolveActiveListId(id.orEmpty())
                    },
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            getShoppingListOrderStreamUseCase().updateState(state) { ids ->
                copy(
                    listOrder = ids,
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    settledItems = acknowledgedItems
                    getShoppingStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                        .map { result ->
                            when (result) {
                                is AppResult.Failure -> {
                                    // Trying again loads everything from the start.
                                    settledItems = acknowledgedItems
                                    result
                                }
                                is AppResult.Success -> {
                                    dropLoadedItems(loaded = result.value)
                                    followLoaded(loaded = result.value)
                                    val retainedIds = acknowledgedItems.keys
                                    val merged = result.value.copy(
                                        items = result.value.items.filterNot {
                                            it.id in retainedIds
                                        } + acknowledgedItems.values,
                                    )
                                    AppResult.Success(
                                        merged
                                            .copy(
                                                // Only a drag moves a row, never a waiting edit.
                                                items = merged.items.map { remote ->
                                                    remote
                                                        .orNewer(pendingItemUpdates[remote.id])
                                                        .copy(position = remote.position)
                                                },
                                            )
                                            .withPositions(positions = pendingPositions),
                                    )
                                }
                            }
                        }
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                snapshot = result.value,
                                loading = false,
                                refreshing = false,
                                selectedListId = result.value.resolveActiveListId(selectedListId),
                                loadError = null,
                            )
                                .withoutVanishedItem()

                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toShoppingTextResource(),
                            )
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    /**
     * Keeps only the saved items that [loaded] may have been read too early to hold. One that
     * somebody else removed since is missing too, but its history or a new load tells them apart.
     */
    private fun dropLoadedItems(loaded: ShoppingSnapshotDomain) {
        val live = loaded.items.associateBy { it.id }
        val removed = loaded.history.associateBy { it.id }
        acknowledgedItems = acknowledgedItems.filter { (id, item) ->
            val known = live[id] ?: removed[id]
            loaded.lists.any { it.id == item.listId } &&
                settledItems[id]?.version != item.version &&
                (known == null || known.version < item.version)
        }
        settledItems = emptyMap()
    }

    /** What nobody touched in an open form follows what was loaded; what was typed stays. */
    private fun followLoaded(loaded: ShoppingSnapshotDomain) {
        val item = openedItem
        val latestItem = loaded.items.firstOrNull { it.id == item?.id }
        if (item != null && latestItem != null && latestItem.version > item.version) {
            inputState.update { oldState ->
                oldState.copy(
                    name = if (oldState.name == item.name) latestItem.name else oldState.name,
                    quantity = if (oldState.quantity == item.quantity) {
                        latestItem.quantity
                    } else {
                        oldState.quantity
                    },
                    category = if (oldState.category == item.category) {
                        latestItem.category
                    } else {
                        oldState.category
                    },
                )
            }
            openedItem = latestItem
        }

        val list = editingList
        val latestList = loaded.lists.firstOrNull { it.id == list?.id }
        if (list != null && latestList != null && latestList.version > list.version) {
            inputState.update { oldState ->
                oldState.copy(
                    listName = if (oldState.listName == list.name) {
                        latestList.name
                    } else {
                        oldState.listName
                    },
                    listIcon = if (oldState.listIcon == list.icon) {
                        latestList.icon
                    } else {
                        oldState.listIcon
                    },
                )
            }
            editingList = latestList
        }
    }

    /** Something somebody else changed meanwhile is loaded again, so trying again can work. */
    private fun reloadIfOutdated(error: AppError) {
        val outdated = error is ShoppingError.ItemChanged ||
            error is ShoppingError.ItemNotFound ||
            error is ShoppingError.ListChanged ||
            error is ShoppingError.ListNotFound
        if (outdated) refreshRequests.update { oldVersion -> oldVersion + 1 }
    }

    override fun onClearBasketRequested() {
        logManager.debug(TAG, "📝 onClearBasketRequested()")

        if (!state.value.canClearBasket) return
        dismissUndo()
        mutableState.update { oldState ->
            oldState.copy(
                basketToClear = oldState.completedItems,
                clearBasketError = null,
            )
        }
    }

    override fun onClearBasketCancelled() {
        logManager.debug(TAG, "📝 onClearBasketCancelled()")

        if (state.value.clearingBasket) return
        mutableState.update { oldState ->
            oldState.copy(
                basketToClear = persistentListOf(),
            )
        }
    }

    override fun onClearBasketConfirmed() {
        logManager.debug(TAG, "📝 onClearBasketConfirmed()")

        val items = state.value.basketToClear
        if (items.isEmpty() || state.value.clearingBasket) return
        mutableState.update { oldState ->
            oldState.copy(
                clearingBasket = true,
                clearBasketError = null,
            )
        }
        launch {
            when (val result = removeCompletedShoppingItemsUseCase(items = items)) {
                is AppResult.Success -> {
                    val saved = result.value.associateBy { it.id }
                    undoChange = null
                    acknowledgedItems = acknowledgedItems + saved
                    mutableState.update { oldState ->
                        oldState.copy(
                            snapshot = oldState.snapshot.copy(
                                items = oldState.snapshot.items.filterNot { it.id in saved } +
                                    result.value,
                            ),
                            clearingBasket = false,
                            basketToClear = persistentListOf(),
                            undoMessage = null,
                        )
                    }
                    showSuccess(TextResource.Resource(Res.string.basket_cleared))
                }
                is AppResult.Failure -> {
                    val message = result.error.toShoppingTextResource()
                    // The dialog holds the items as they were, so once one changed it cannot retry.
                    val outdated = result.error is ShoppingError.ItemChanged
                    mutableState.update { oldState ->
                        oldState.copy(
                            clearingBasket = false,
                            basketToClear = if (outdated) {
                                persistentListOf()
                            } else {
                                oldState.basketToClear
                            },
                            clearBasketError = if (outdated) null else message,
                            error = if (outdated) message else oldState.error,
                        )
                    }
                    reloadIfOutdated(error = result.error)
                }
            }
        }
    }

    override fun onReorderItems(itemIds: List<String>) {
        logManager.debug(TAG, "📝 onReorderItems()")

        val listId = state.value.selectedList?.id ?: return
        if (state.value.busy) return
        val moved = state.value.snapshot
            .reorder(listId = listId, itemIds = itemIds)
            .positionsById()
        if (moved.isEmpty()) return
        val shown = state.value.snapshot.items.filter { it.id in moved }.positionsById()
        val waiting = reorders[listId] ?: PendingReorderUi()
        reorders = reorders + (listId to waiting.dragged(from = shown, to = moved))
        applyPositions(positions = moved)
        clearError()
        launch {
            // The server keeps the last order it receives, so drags are sent one at a time.
            val result = reorderMutex.withLock {
                reorderShoppingItemsUseCase(listId = listId, itemIds = itemIds)
            }
            val confirmed = when (result) {
                is AppResult.Success -> moved + result.value.positionsById()
                is AppResult.Failure -> emptyMap()
            }
            val answered = reorders.getValue(listId).answered(confirmed = confirmed)
            reorders = reorders + (listId to answered)
            if (answered.waiting == 0)
                settleReorder(listId = listId, failure = result.errorOrNull())
        }
    }

    /**
     * Shows a list in the last order the server confirmed. Every drag sends the whole order, so
     * only the failure of the list's last one is worth telling.
     */
    private fun settleReorder(listId: String, failure: AppError?) {
        val settled = reorders.getValue(listId).confirmed
        reorders = reorders - listId
        applyPositions(positions = settled)
        failure?.let { error ->
            mutableState.update { oldState ->
                oldState.copy(
                    error = error.toShoppingTextResource(),
                )
            }
        }
    }

    private fun List<ShoppingItemDomain>.positionsById(): Map<String, Long> =
        associate { it.id to it.position }

    private fun applyPositions(positions: Map<String, Long>) {
        acknowledgedItems = acknowledgedItems.mapValues { (id, item) ->
            item.copy(position = positions[id] ?: item.position)
        }
        mutableState.update { oldState ->
            oldState.copy(
                snapshot = oldState.snapshot.withPositions(positions = positions),
            )
        }
    }

    override fun onInlineNameChanged(value: String) {
        logManager.debug(TAG, "📝 onInlineNameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                inlineName = value,
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                inlineError = null,
            )
        }
    }

    init {
        launch {
            // Preserve Enter order even when a network round trip takes longer than typing.
            for (entry in entryRequests) submitInlineItem(entry = entry)
        }
    }

    override fun onAddInlineItem() {
        logManager.debug(TAG, "📝 onAddInlineItem()")

        val name = inputState.value.inlineName
        val listId = state.value.selectedList?.id ?: return
        if (name.isBlank() || state.value.busy) return
        val item = ShoppingItemDomain(
            id = newId(),
            name = name,
            quantity = "",
            category = "Other",
            checked = false,
            listId = listId,
        )
        val entry = ShoppingEntryUi(item = item)
        inputState.update { oldState ->
            oldState.copy(
                inlineName = "",
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                inlineName = "",
                inlineError = null,
                entryRevision = oldState.entryRevision + 1,
                pendingEntries = oldState.pendingEntries + entry,
            )
        }
        entryRequests.trySend(entry)
    }

    override fun onRetryEntry(id: String) {
        logManager.debug(TAG, "📝 onRetryEntry(id($id))")

        val entry = state.value.pendingEntries.firstOrNull { it.item.id == id && !it.saving }
            ?: return
        mutableState.update { oldState ->
            oldState.copy(
                pendingEntries = oldState.pendingEntries.map {
                    if (it.item.id == id) it.copy(
                        error = null,
                    ) else it
                },
            )
        }
        entryRequests.trySend(entry.copy(error = null))
    }

    override fun onDiscardEntry(id: String) {
        logManager.debug(TAG, "📝 onDiscardEntry(id($id))")

        mutableState.update { oldState ->
            oldState.copy(
                pendingEntries = oldState.pendingEntries.filterNot {
                    it.item.id == id && !it.saving
                },
            )
        }
    }

    private suspend fun submitInlineItem(entry: ShoppingEntryUi) {
        val item = entry.item
        val result = entry.afterId?.let { afterId ->
            addShoppingItemsUseCase.insertAfter(item = item, afterId = afterId)
        } ?: addShoppingItemsUseCase(items = listOf(item))
        when (result) {
            is AppResult.Success -> {
                acknowledgedItems = acknowledgedItems + result.value.associateBy { it.id }
                val saved = result.value.associateBy { it.id }
                mutableState.update { oldState ->
                    val existingIds = oldState.snapshot.items.map { it.id }.toSet()
                    oldState.copy(
                        pendingEntries = oldState.pendingEntries.filterNot {
                            it.item.id == item.id
                        },
                        snapshot = oldState.snapshot
                            .copy(
                                items = oldState.snapshot.items.map { existing ->
                                    // Shifted rows keep their version; keep newer local edits.
                                    saved[existing.id]?.let { server ->
                                        if (existing.version > server.version)
                                            existing.copy(
                                                position = server.position,
                                            )
                                        else server
                                    } ?: existing
                                } + result.value.filterNot { it.id in existingIds },
                            )
                            .withPositions(positions = pendingPositions),
                    )
                }
                trackAnalyticsEventUseCase(
                    event = AnalyticsEventDomain.ActionCompleted(
                        action = AnalyticsActionDomain.SHOPPING_ITEMS_ADDED,
                    ),
                )
            }
            is AppResult.Failure ->
                mutableState.update { oldState ->
                    oldState.copy(
                        pendingEntries = oldState.pendingEntries.map {
                            if (it.item.id == item.id)
                                it.copy(
                                    error = result.error.toShoppingTextResource(),
                                )
                            else it
                        },
                    )
                }
        }
    }

    override fun onDismissUndo() {
        logManager.debug(TAG, "📝 onDismissUndo()")

        dismissUndo()
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = null,
            )
        }
    }

    private fun dismissUndo() {
        undoExpiryJob?.cancel()
        undoExpiryJob = null
        undoRevision += 1L
        undoChange = null
        mutableState.update { oldState ->
            oldState.copy(
                undoMessage = null,
            )
        }
    }

    override fun onListSelected(id: String) {
        logManager.debug(TAG, "📝 onListSelected(id($id))")

        dismissUndo()
        val archived = state.value.snapshot.lists.any { it.id == id && it.archived }
        mutableState.update { oldState ->
            oldState.copy(
                selectedListId = if (archived) oldState.selectedListId else id,
                archivedListId = if (archived) id else null,
                showLists = false,
                inlineError = null,
            )
        }
        if (!archived) launch { rememberSelection(id = id) }
    }

    private suspend fun rememberSelection(id: String) {
        val result = selectShoppingListUseCase(id = id)
        if (result is AppResult.Failure)
            mutableState.update { oldState ->
                oldState.copy(
                    error = result.error.toShoppingTextResource(),
                )
            }
    }

    override fun onReorderLists(ids: List<String>) {
        logManager.debug(TAG, "📝 onReorderLists(lists(${ids.size}))")

        launch {
            val result = saveShoppingListOrderUseCase(ids = ids)
            if (result is AppResult.Failure)
                mutableState.update { oldState ->
                    oldState.copy(
                        error = result.error.toShoppingTextResource(),
                    )
                }
        }
    }

    override fun onAddSheetVisibilityChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onAddSheetVisibilityChanged(value($value))")

        showAddSheet(value)
    }

    private fun showAddSheet(value: Boolean) {
        if (!value && state.value.busy) return

        if (value) {
            requestIds = emptyList()
            inputState.update { oldState ->
                oldState.copy(
                    name = "",
                    quantity = "",
                    category = "Other",
                )
            }
        }

        mutableState.update { oldState ->
            oldState.copy(
                showAdd = value,
                formError = null,
            )
        }
    }

    override fun onStartEditing(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onStartEditing(item(${item.id}))")

        if (state.value.busy || item.id in state.value.savingItemIds) return
        if (state.value.editingItemId == item.id) return
        commitEditing()
        submitDraft(continueBelow = false)
        inputState.update { oldState ->
            oldState.copy(
                editingName = item.name,
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                editingItemId = item.id,
                draftAfterId = null,
            )
        }
    }

    override fun onEditingNameChanged(value: String) {
        logManager.debug(TAG, "📝 onEditingNameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                editingName = value,
            )
        }
    }

    override fun onEditingNext() {
        logManager.debug(TAG, "📝 onEditingNext()")

        val item = state.value.snapshot.items.firstOrNull { it.id == state.value.editingItemId }
            ?: return
        if (item.checked) commitEditing() else onAddBelow(item)
    }

    override fun onAddBelow(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onAddBelow(item(${item.id}))")

        if (state.value.busy || state.value.selectedList == null) return
        commitEditing()
        inputState.update { oldState ->
            oldState.copy(
                draftName = "",
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                draftAfterId = item.id,
            )
        }
    }

    override fun onEditingFinished(itemId: String) {
        logManager.debug(TAG, "📝 onEditingFinished(itemId($itemId))")

        if (state.value.editingItemId == itemId) commitEditing()
    }

    /**
     * Keep parity: erasing past the start of an empty line removes that item (with Undo) and
     * continues editing the line above, or the one below when it was the first.
     */
    override fun onEditingDeleteEmpty() {
        logManager.debug(TAG, "📝 onEditingDeleteEmpty()")

        val id = state.value.editingItemId ?: return
        if (inputState.value.editingName.isNotEmpty()) return
        val item = state.value.snapshot.items.firstOrNull { it.id == id } ?: return
        val neighbour = focusNeighbour(item)
        mutableState.update { oldState ->
            oldState.copy(
                editingItemId = null,
            )
        }
        saveItem(
            item = item.copy(removed = true),
            message = TextResource.Resource(Res.string.item_removed),
        )
        neighbour?.let(::editInPlace)
    }

    override fun onDraftDeleteEmpty() {
        logManager.debug(TAG, "📝 onDraftDeleteEmpty()")

        val afterId = state.value.draftAfterId ?: return
        if (inputState.value.draftName.isNotEmpty()) return
        mutableState.update { oldState ->
            oldState.copy(
                draftAfterId = null,
            )
        }
        state.value.snapshot.items
            .firstOrNull { it.id == afterId && !it.checked && !it.removed }
            ?.let(::editInPlace)
    }

    override fun onEntryDeleteEmpty() {
        logManager.debug(TAG, "📝 onEntryDeleteEmpty()")

        if (inputState.value.inlineName.isNotEmpty()) return
        state.value.uncheckedRows
            .filterIsInstance<ShoppingRowUi.Item>()
            .lastOrNull()
            ?.let { editInPlace(it.item) }
    }

    /** The line above, else the line below. */
    private fun focusNeighbour(item: ShoppingItemDomain): ShoppingItemDomain? {
        val section = state.value.uncheckedRows
            .filterIsInstance<ShoppingRowUi.Item>()
            .map { it.item }
        val index = section.indexOfFirst { it.id == item.id }
        if (index < 0) return null
        return section.getOrNull(index - 1) ?: section.getOrNull(index + 1)
    }

    private fun editInPlace(item: ShoppingItemDomain) {
        inputState.update { oldState ->
            oldState.copy(
                editingName = item.name,
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                editingItemId = item.id,
                draftAfterId = null,
            )
        }
    }

    /** Renames are visible in place, so they save without an Undo snackbar; blank text reverts. */
    private fun commitEditing() {
        val id = state.value.editingItemId ?: return
        val name = inputState.value.editingName.trim()
        mutableState.update { oldState ->
            oldState.copy(
                editingItemId = null,
            )
        }
        if (name.isEmpty()) return
        whenSaved(id = id) { item ->
            if (name != item.name)
                saveItem(
                    item = item.copy(name = name),
                    message = TextResource.Resource(Res.string.item_updated),
                    showUndo = false,
                )
        }
    }

    override fun onDraftNameChanged(value: String) {
        logManager.debug(TAG, "📝 onDraftNameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                draftName = value,
            )
        }
    }

    override fun onSubmitDraft() {
        logManager.debug(TAG, "📝 onSubmitDraft()")

        submitDraft(continueBelow = true)
    }

    override fun onDraftFinished() {
        logManager.debug(TAG, "📝 onDraftFinished()")

        submitDraft(continueBelow = false)
    }

    /** A blank line closes the draft; otherwise it is queued in order behind earlier lines. */
    private fun submitDraft(continueBelow: Boolean) {
        val afterId = state.value.draftAfterId ?: return
        val listId = state.value.selectedList?.id
        val name = inputState.value.draftName.trim()
        inputState.update { oldState ->
            oldState.copy(
                draftName = "",
            )
        }
        if (name.isEmpty() || listId == null) {
            mutableState.update { oldState ->
                oldState.copy(
                    draftAfterId = null,
                )
            }
            return
        }
        val entry = ShoppingEntryUi(
            item = ShoppingItemDomain(
                id = newId(),
                name = name,
                quantity = "",
                category = "Other",
                checked = false,
                listId = listId,
            ),
            afterId = afterId,
        )
        mutableState.update { oldState ->
            oldState.copy(
                pendingEntries = oldState.pendingEntries + entry,
                draftAfterId = if (continueBelow) entry.item.id else null,
            )
        }
        entryRequests.trySend(entry)
    }

    override fun onItemNameChanged(value: String) {
        logManager.debug(TAG, "📝 onItemNameChanged()")

        if (value != inputState.value.name) requestIds = emptyList()

        inputState.update { oldState ->
            oldState.copy(
                name = value,
            )
        }
    }

    override fun onQuantityChanged(value: String) {
        logManager.debug(TAG, "📝 onQuantityChanged()")

        inputState.update { oldState ->
            oldState.copy(
                quantity = value,
            )
        }
    }

    override fun onCategoryChanged(value: String) {
        logManager.debug(TAG, "📝 onCategoryChanged()")

        inputState.update { oldState ->
            oldState.copy(
                category = value,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        clearError()
    }

    private fun clearError() {
        mutableState.update { oldState ->
            oldState.copy(
                error = null,
                loadError = null,
                formError = null,
            )
        }
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                refreshing = true,
            )
        }
        clearError()
        refreshRequests.update { oldVersion -> oldVersion + 1 }
    }

    override fun onSaveItem() {
        logManager.debug(TAG, "📝 onSaveItem()")

        if (state.value.busy) return
        val input = inputState.value
        val names = input.name.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (requestIds.size != names.size) requestIds = names.map { newId() }
        val ids = requestIds

        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                formError = null,
            )
        }

        launch {
            // Home can open this form before the lists load; until then there is none to add to.
            val listId = state.first { !it.loading }.selectedListId
            val items = names.mapIndexed { index, name ->
                ShoppingItemDomain(
                    id = ids[index],
                    name = name,
                    quantity = input.quantity,
                    category = input.category,
                    checked = false,
                    listId = listId,
                )
            }
            val result = addShoppingItemsUseCase(items)
            if (result is AppResult.Success) {
                acknowledgedItems = acknowledgedItems + result.value.associateBy { it.id }
                trackAnalyticsEventUseCase(
                    event = AnalyticsEventDomain.ActionCompleted(
                        action = AnalyticsActionDomain.SHOPPING_ITEMS_ADDED,
                    ),
                )
            }

            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> {
                        val addedIds = result.value.map { it.id }.toSet()

                        oldState.copy(
                            busy = false,
                            showAdd = false,
                            snapshot = oldState.snapshot.copy(
                                items = oldState.snapshot.items.filterNot { it.id in addedIds } +
                                    result.value,
                            ),
                        )
                    }

                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            formError = result.error.toShoppingTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showSuccess(TextResource.Resource(Res.string.items_added))
        }
    }

    override fun onOpenItem(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onOpenItem(item(${item.id}))")

        if (state.value.busy) return
        val renamed = if (state.value.editingItemId == item.id) {
            inputState.value.editingName.trim()
        } else {
            ""
        }
        // From before the name is saved, so that one counts as typed.
        openedItem = state.value.snapshot.items.firstOrNull { it.id == item.id }
        commitEditing()
        submitDraft(continueBelow = false)
        // The row may still hold the item from before its name was saved.
        val current = state.value.snapshot.items.firstOrNull { it.id == item.id } ?: return
        inputState.update { oldState ->
            oldState.copy(
                name = renamed.ifEmpty { current.name },
                quantity = current.quantity,
                category = current.category,
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                openItemId = item.id,
                formError = null,
            )
        }
    }

    override fun onCloseItem() {
        logManager.debug(TAG, "📝 onCloseItem()")

        if (!state.value.openItemBusy) closeItem()
    }

    private fun closeItem() {
        mutableState.update { oldState ->
            oldState.copy(
                openItemId = null,
                formError = null,
            )
        }
    }

    override fun onSaveOpenItem() {
        logManager.debug(TAG, "📝 onSaveOpenItem()")

        val item = state.value.snapshot.items.firstOrNull { it.id == state.value.openItemId }
            ?: return
        if (state.value.openItemBusy) return
        val input = inputState.value
        val changed = item.withDetails(
            name = input.name,
            quantity = input.quantity,
            category = input.category,
        )
        if (changed == item) closeItem()
        else saveItem(item = changed, message = TextResource.Resource(Res.string.item_updated))
    }

    override fun onToggleItem(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onToggleItem(item(${item.id}))")

        whenSaved(id = item.id) { current ->
            if (current.checked == item.checked)
                saveItem(
                    item = current.copy(checked = !item.checked),
                    message = TextResource.Resource(Res.string.item_updated),
                )
        }
    }

    override fun onRemoveItem(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onRemoveItem(item(${item.id}))")

        if (state.value.busy || item.id in state.value.savingItemIds) return
        mutableState.update { oldState ->
            oldState.copy(
                deletingItem = item,
                itemDeleteError = null,
            )
        }
    }

    override fun onRemoveItemCancelled() {
        logManager.debug(TAG, "📝 onRemoveItemCancelled()")

        if (state.value.deletingSingleItem) return
        mutableState.update { oldState ->
            oldState.copy(
                deletingItem = null,
                itemDeleteError = null,
            )
        }
    }

    override fun onRemoveItemConfirmed() {
        logManager.debug(TAG, "📝 onRemoveItemConfirmed()")

        val asked = state.value.deletingItem ?: return
        val item = state.value.snapshot.items.firstOrNull { it.id == asked.id }
        if (item == null) {
            onRemoveItemCancelled()
            return
        }
        saveItem(
            item = item.copy(removed = true),
            message = TextResource.Resource(Res.string.item_removed),
        )
    }

    override fun onNestItem(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onNestItem(item(${item.id}))")

        val parent = state.value.snapshot.nestingParent(item) ?: return
        saveItem(
            item = item.copy(parentId = parent.id),
            message = TextResource.Resource(Res.string.item_updated),
        )
    }

    override fun onUnnestItem(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onUnnestItem(item(${item.id}))")

        if (item.parentId == null) return
        saveItem(
            item = item.copy(parentId = null),
            message = TextResource.Resource(Res.string.item_updated),
        )
    }

    override fun onToggleFavorite(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onToggleFavorite(item(${item.id}))")

        saveItem(
            item = item.copy(favorite = !item.favorite),
            message = TextResource.Resource(Res.string.favorite_updated),
        )
    }

    override fun onMoveRequested(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onMoveRequested(item(${item.id}))")

        if (state.value.busy || item.id in state.value.savingItemIds) return
        mutableState.update { oldState ->
            oldState.copy(
                movingItem = item,
                openItemId = null,
            )
        }
    }

    override fun onMoveDismissed() {
        logManager.debug(TAG, "📝 onMoveDismissed()")

        mutableState.update { oldState ->
            oldState.copy(
                movingItem = null,
            )
        }
    }

    override fun onMoveItem(item: ShoppingItemDomain, listId: String) {
        logManager.debug(TAG, "📝 onMoveItem(item(${item.id}), listId($listId))")

        mutableState.update { oldState ->
            oldState.copy(
                movingItem = null,
            )
        }
        saveItem(
            item = item.copy(listId = listId, parentId = null),
            message = TextResource.Resource(Res.string.item_moved),
        )
    }

    override fun onUndo() {
        logManager.debug(TAG, "📝 onUndo()")

        val undo = undoChange ?: return
        if (state.value.busy || state.value.savingItemIds.isNotEmpty()) return
        undoExpiryJob?.cancel()
        undoExpiryJob = null
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val result = saveShoppingItemUseCase.saveGroup(
                items = undo.before.map { it.copy(version = undo.afterVersions.getValue(it.id)) },
            )
            undoChange = null
            if (result is AppResult.Success)
                acknowledgedItems = acknowledgedItems + result.value.associateBy { it.id }
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> {
                        val saved = result.value.associateBy { it.id }
                        oldState.copy(
                            busy = false,
                            undoMessage = null,
                            snapshot = oldState.snapshot.copy(
                                items = oldState.snapshot.items.map { saved[it.id] ?: it },
                            ),
                        )
                    }
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            undoMessage = null,
                            error = result.error.toShoppingTextResource(),
                        )
                }
            }
            if (result is AppResult.Failure) reloadIfOutdated(error = result.error)
        }
    }

    override fun onReuseItem(item: ShoppingItemDomain) {
        logManager.debug(TAG, "📝 onReuseItem(item(${item.id}))")

        if (
            state.value.snapshot.containsUncheckedItem(
                listId = state.value.selectedListId,
                name = item.name,
            )
        )
            return
        val existing = state.value.snapshot.findReusableItem(
            listId = state.value.selectedListId,
            name = item.name,
        )

        if (existing != null) {
            saveItem(
                item = existing.copy(checked = false, removed = false),
                message = TextResource.Resource(Res.string.item_restored),
            )
        } else {
            showAddSheet(true)
            inputState.value =
                InnerInputState(
                    name = item.name,
                    quantity = item.quantity,
                    category = item.category,
                )
        }
    }

    override fun onListsVisibilityChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onListsVisibilityChanged(value($value))")

        if (!value && state.value.busy) return

        mutableState.update { oldState ->
            oldState.copy(
                showLists = value,
                formError = null,
            )
        }
    }

    override fun onFavoritesVisibilityChanged(value: Boolean) {
        logManager.debug(TAG, "📝 onFavoritesVisibilityChanged(value($value))")

        mutableState.update { oldState ->
            oldState.copy(
                showFavorites = value,
                error = null,
            )
        }
    }

    override fun onOpenListForm(list: ShoppingListDomain?) {
        logManager.debug(TAG, "📝 onOpenListForm(list(${list?.id}))")

        editingList = list
        newListId = list?.id ?: newId()

        inputState.update { oldState ->
            oldState.copy(
                listName = list?.name.orEmpty(),
                listIcon = list?.icon ?: ShoppingListIconDomain.BAG,
            )
        }
        mutableState.update { oldState ->
            oldState.copy(
                showLists = false,
                showListForm = true,
                editsList = list != null,
                formError = null,
            )
        }
    }

    override fun onCloseListForm() {
        logManager.debug(TAG, "📝 onCloseListForm()")

        if (state.value.busy) return

        mutableState.update { oldState ->
            oldState.copy(
                showListForm = false,
                formError = null,
            )
        }
    }

    override fun onListIconChanged(icon: ShoppingListIconDomain) {
        logManager.debug(TAG, "📝 onListIconChanged()")

        inputState.update { oldState ->
            oldState.copy(
                listIcon = icon,
            )
        }
    }

    override fun onListNameChanged(value: String) {
        logManager.debug(TAG, "📝 onListNameChanged()")

        inputState.update { oldState ->
            oldState.copy(
                listName = value,
            )
        }
    }

    override fun onSaveList() {
        logManager.debug(TAG, "📝 onSaveList()")

        val list = editingList ?: ShoppingListDomain(id = newListId, name = "")

        saveList(list.copy(name = inputState.value.listName, icon = inputState.value.listIcon))
    }

    override fun onArchiveList(list: ShoppingListDomain) {
        logManager.debug(TAG, "📝 onArchiveList(list(${list.id}))")

        saveList(list.copy(archived = !list.archived))
    }

    override fun onDeleteListRequested(list: ShoppingListDomain) {
        logManager.debug(TAG, "📝 onDeleteListRequested(list(${list.id}))")

        if (state.value.listsBusy) return
        mutableState.update { oldState ->
            oldState.copy(
                deletingList = list,
                formError = null,
            )
        }
    }

    override fun onCancelDeleteList() {
        logManager.debug(TAG, "📝 onCancelDeleteList()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deletingList = null,
                formError = null,
            )
        }
    }

    override fun onConfirmDeleteList() {
        logManager.debug(TAG, "📝 onConfirmDeleteList()")

        val asked = state.value.deletingList ?: return
        val list = state.value.snapshot.lists.firstOrNull { it.id == asked.id } ?: asked
        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                formError = null,
            )
        }
        launch {
            when (val result = deleteShoppingListUseCase(list = list)) {
                is AppResult.Success -> {
                    acknowledgedItems = acknowledgedItems.filterValues { it.listId != list.id }
                    undoChange = null
                    mutableState.update { oldState ->
                        val snapshot = oldState.snapshot.copy(
                            lists = oldState.snapshot.lists.filterNot { it.id == list.id },
                            items = oldState.snapshot.items.filterNot { it.listId == list.id },
                        )
                        oldState.copy(
                            snapshot = snapshot,
                            selectedListId = snapshot.resolveActiveListId(oldState.selectedListId),
                            deletingList = null,
                            pendingEntries = oldState.pendingEntries.filterNot {
                                it.item.listId == list.id
                            },
                            busy = false,
                            undoMessage = null,
                        )
                    }
                    val listId = state.value.selectedListId
                    if (listId.isNotBlank()) selectShoppingListUseCase(id = listId)
                }
                is AppResult.Failure -> {
                    mutableState.update { oldState ->
                        oldState.copy(
                            busy = false,
                            formError = result.error.toShoppingTextResource(),
                        )
                    }
                    reloadIfOutdated(error = result.error)
                }
            }
        }
    }

    private fun showSuccess(message: TextResource) {
        feedbackJob?.cancel()
        mutableState.update { oldState ->
            oldState.copy(
                successMessage = message,
            )
        }
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            mutableState.update { oldState ->
                oldState.copy(
                    successMessage = null,
                )
            }
        }
    }

    /** Runs [action] on the item once nothing it changes along with is still being saved. */
    private fun whenSaved(id: String, action: (item: ShoppingItemDomain) -> Unit) {
        val item = state.value.snapshot.items.firstOrNull { it.id == id } ?: return
        if (!state.value.isSaving(item)) {
            action(item)
            return
        }
        launch {
            var current: ShoppingItemDomain? = item
            // Another one that waited may have started saving first.
            while (current != null && state.value.isSaving(current)) {
                val waiting: ShoppingItemDomain = current
                state.first { !it.isSaving(waiting) }
                current = state.value.snapshot.items.firstOrNull { it.id == id }
            }
            current?.let(action)
        }
    }

    private fun ShoppingState.isSaving(item: ShoppingItemDomain): Boolean =
        busy || snapshot.groupFor(item).any { it.id in savingItemIds }

    private fun saveItem(
        item: ShoppingItemDomain,
        message: TextResource,
        showUndo: Boolean = true,
    ) {
        if (state.value.snapshot.items.none { it.id == item.id }) return
        val changes = state.value.snapshot.changeGroup(item)
        val ids = changes.map { it.id }.toSet()
        if (state.value.busy || state.value.savingItemIds.any { it in ids }) return
        val before = state.value.snapshot.items.filter { it.id in ids }
        if (showUndo) onDismissUndo()
        val feedbackRevision = undoRevision
        // A rename typed in its row saves on its own, also when the sheet opened meanwhile.
        val fromSheet = showUndo && state.value.openItemId == item.id
        val pending = changes.associateBy { it.id }
        pendingItemUpdates = pendingItemUpdates + pending
        mutableState.update { oldState ->
            oldState.copy(
                savingItemIds = oldState.savingItemIds.addAll(ids),
                error = null,
                formError = null,
                undoMessage = null,
                itemDeleteError = null,
                snapshot = oldState.snapshot.copy(
                    items = oldState.snapshot.items.map { pending[it.id] ?: it },
                ),
            )
        }
        launch {
            val result = saveShoppingItemUseCase.saveGroup(items = changes)
            pendingItemUpdates = pendingItemUpdates - ids
            when (result) {
                is AppResult.Success -> {
                    val saved = result.value.associateBy { it.id }
                    acknowledgedItems = acknowledgedItems + saved
                    val offerUndo = showUndo && feedbackRevision == undoRevision
                    if (offerUndo)
                        undoChange =
                            UndoChange(
                                before = before,
                                afterVersions = saved.mapValues { it.value.version },
                            )
                    mutableState.update { oldState ->
                        oldState.copy(
                            savingItemIds = oldState.savingItemIds.removeAll(ids),
                            openItemId = if (fromSheet) null else oldState.openItemId,
                            undoMessage = if (offerUndo) message else oldState.undoMessage,
                            successMessage = if (offerUndo) null else oldState.successMessage,
                            deletingItem = if (
                                item.removed &&
                                oldState.deletingItem?.id == item.id
                            ) {
                                null
                            } else {
                                oldState.deletingItem
                            },
                            snapshot = oldState.snapshot
                                .copy(
                                    items = oldState.snapshot.items.map { existing ->
                                        existing.orNewer(saved[existing.id])
                                    },
                                )
                                .withPositions(positions = pendingPositions),
                        )
                    }
                    if (offerUndo) {
                        undoExpiryJob = launch {
                            delay(DEFAULT_ACTION_ALERT_DURATION)
                            dismissUndo()
                        }
                    }
                }
                is AppResult.Failure -> {
                    val original = before.associateBy { it.id }
                    val message = result.error.toShoppingTextResource()
                    mutableState.update { oldState ->
                        val told = oldState.withItemError(
                            error = message,
                            itemId = item.id,
                            fromSheet = fromSheet,
                        )
                        told.copy(
                            savingItemIds = oldState.savingItemIds.removeAll(ids),
                            snapshot = oldState.snapshot
                                .copy(
                                    items = oldState.snapshot.items.map { existing ->
                                        existing.orNewer(original[existing.id])
                                    },
                                )
                                // A drag may have moved the rows since.
                                .withPositions(
                                    positions = oldState.snapshot.items.positionsById(),
                                ),
                        )
                    }
                    reloadIfOutdated(error = result.error)
                }
            }
        }
    }

    /** A new or reopened list is shown at once; an archived one stays on show as archived. */
    private fun saveList(list: ShoppingListDomain) {
        if (state.value.busy) return
        val isShown = state.value.shownList?.id == list.id
        val reopens = isShown && !list.archived && state.value.archivedList != null
        val opens = list.version == 0L || reopens

        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
                formError = null,
            )
        }

        launch {
            val result = saveShoppingListUseCase(list)

            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success -> {
                        val snapshot = oldState.snapshot.copy(
                            lists = oldState.snapshot.lists.filterNot { it.id == list.id } +
                                result.value,
                        )

                        oldState.copy(
                            busy = false,
                            showListForm = false,
                            selectedListId = snapshot.resolveActiveListId(
                                preferredId = if (opens) {
                                    result.value.id
                                } else {
                                    oldState.selectedListId
                                },
                            ),
                            archivedListId = when {
                                isShown && list.archived -> list.id
                                isShown || opens -> null
                                else -> oldState.archivedListId
                            },
                            snapshot = snapshot,
                        )
                    }

                    is AppResult.Failure ->
                        oldState.withListError(error = result.error.toShoppingTextResource())
                }
            }
            when (result) {
                is AppResult.Success -> if (opens) rememberSelection(id = result.value.id)
                is AppResult.Failure -> reloadIfOutdated(error = result.error)
            }
        }
    }
}

/** A sheet that could not save an item somebody else deleted has nothing left to show. */
private fun ShoppingState.withoutVanishedItem(): ShoppingState =
    if (openItemId == null || formError == null || snapshot.items.any { it.id == openItemId }) {
        this
    } else {
        copy(
            openItemId = null,
            formError = null,
            error = TextResource.Resource(Res.string.error_item_not_found),
        )
    }

/** Tells what went wrong where it was asked for: the confirmation, the sheet or the page. */
private fun ShoppingState.withItemError(
    error: TextResource,
    itemId: String,
    fromSheet: Boolean,
): ShoppingState =
    when {
        deletingItem?.id == itemId -> copy(itemDeleteError = error)
        fromSheet -> copy(formError = error)
        else -> copy(error = error)
    }

/** Tells in the list's form what went wrong, or on the page when its menu asked for the change. */
private fun ShoppingState.withListError(error: TextResource): ShoppingState =
    copy(
        busy = false,
        error = if (showListForm) this.error else error,
        formError = if (showListForm) error else formError,
    )

/** This item, or [other] when it is at least as recent. */
private fun ShoppingItemDomain.orNewer(other: ShoppingItemDomain?): ShoppingItemDomain =
    if (other != null && other.version >= version) other else this
