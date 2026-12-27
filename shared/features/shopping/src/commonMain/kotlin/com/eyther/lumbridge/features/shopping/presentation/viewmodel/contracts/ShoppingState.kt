package com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.domain.inSavedOrder
import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListIconDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.basket_clear
import com.eyther.lumbridge.features.shopping.generated.resources.basket_clear_message
import com.eyther.lumbridge.features.shopping.generated.resources.basket_clear_title
import com.eyther.lumbridge.features.shopping.generated.resources.item_delete_confirm
import com.eyther.lumbridge.features.shopping.generated.resources.item_delete_message
import com.eyther.lumbridge.features.shopping.generated.resources.item_delete_title
import com.eyther.lumbridge.features.shopping.generated.resources.list_delete
import com.eyther.lumbridge.features.shopping.generated.resources.list_delete_message
import com.eyther.lumbridge.features.shopping.generated.resources.list_delete_title
import com.eyther.lumbridge.features.shopping.generated.resources.ui_cancel
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingEntryUi
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingFavoriteUi
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingManagedListUi
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toPersistentSet

/**
 * @param archivedListId An archived list opened from "Your lists". It is on show in place of the
 *   selected one, and nothing can be added to it until it is reopened.
 * @param openItemId The item whose sheet is open, filled in from [name], [quantity] and [category].
 */
data class ShoppingState(
    val snapshot: ShoppingSnapshotDomain = ShoppingSnapshotDomain(),
    val selectedListId: String = "",
    val archivedListId: String? = null,
    val name: String = "",
    val inlineName: String = "",
    val savingItemIds: PersistentSet<String> = persistentSetOf(),
    val listOrder: List<String> = emptyList(),
    val pendingEntries: List<ShoppingEntryUi> = emptyList(),
    val entryRevision: Long = 0,
    val basketToClear: ImmutableList<ShoppingItemDomain> = persistentListOf(),
    val clearingBasket: Boolean = false,
    val successMessage: TextResource? = null,
    val deletingList: ShoppingListDomain? = null,
    val deletingItem: ShoppingItemDomain? = null,
    val itemDeleteError: TextResource? = null,
    val inlineError: TextResource? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val quantity: String = "",
    val category: String = "Produce",
    val showAdd: Boolean = false,
    val openItemId: String? = null,
    val editingItemId: String? = null,
    val editingName: String = "",
    val draftAfterId: String? = null,
    val draftName: String = "",
    val movingItem: ShoppingItemDomain? = null,
    val showLists: Boolean = false,
    val showFavorites: Boolean = false,
    val showListForm: Boolean = false,
    val editsList: Boolean = false,
    val listName: String = "",
    val listIcon: ShoppingListIconDomain = ShoppingListIconDomain.BAG,
    val busy: Boolean = false,
    val error: TextResource? = null,
    val loadError: TextResource? = null,
    val formError: TextResource? = null,
    val clearBasketError: TextResource? = null,
    val undoMessage: TextResource? = null,
) {

    val itemDeleteConfirmation: DestructiveConfirmationUi? = deletingItem?.let { item ->
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.item_delete_title),
            message = TextResource.Resource(
                Res.string.item_delete_message,
                args = listOf(item.displayName()),
            ),
            confirmText = TextResource.Resource(Res.string.item_delete_confirm),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    }
    val clearBasketConfirmation: DestructiveConfirmationUi? = if (basketToClear.isEmpty()) {
        null
    } else {
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.basket_clear_title),
            message = TextResource.Resource(Res.string.basket_clear_message),
            confirmText = TextResource.Resource(Res.string.basket_clear),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    }
    val deletingSingleItem: Boolean = deletingItem?.id in savingItemIds

    val deleteConfirmation: DestructiveConfirmationUi? = deletingList?.let { target ->
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.list_delete_title),
            message = TextResource.Resource(
                Res.string.list_delete_message,
                args = listOf(target.name),
            ),
            confirmText = TextResource.Resource(Res.string.list_delete),
            cancelText = TextResource.Resource(Res.string.ui_cancel),
        )
    }
    val displayError: TextResource? = error ?: loadError

    val activeLists: ImmutableList<ShoppingListDomain> = snapshot.activeLists
        .inSavedOrder(order = listOrder) { it.id }
        .toImmutableList()
    val archivedList: ShoppingListDomain? = snapshot.lists
        .firstOrNull { it.id == archivedListId && it.archived }
    val selectedList: ShoppingListDomain? = if (archivedList == null) {
        activeLists.firstOrNull { it.id == selectedListId }
    } else {
        null
    }
    val shownList: ShoppingListDomain? = archivedList ?: selectedList
    private val shownListId: String = archivedList?.id ?: selectedListId

    // The items to clear are matched by version, so none may be on its way to the server.
    val canClearBasket: Boolean = !busy && savingItemIds.isEmpty()

    private val openItem: ShoppingItemDomain? = openItemId?.let { id ->
        snapshot.items.firstOrNull { it.id == id }
    }

    // The open item with what was typed in its sheet, so its menu acts on that too.
    val openItemDraft: ShoppingItemDomain? = openItem
        ?.withDetails(name = name, quantity = quantity, category = category)
    val openItemBusy: Boolean = busy ||
        openItem?.let { item -> snapshot.groupFor(item).any { it.id in savingItemIds } } == true
    val favorites: ImmutableList<ShoppingFavoriteUi> = snapshot
        .favorites(selectedListId)
        .map { item ->
            ShoppingFavoriteUi(
                item = item,
                alreadyOnList = snapshot.containsUncheckedItem(
                    listId = selectedListId,
                    name = item.name,
                ),
            )
        }
        .toImmutableList()
    val items: ImmutableList<ShoppingItemDomain> = snapshot
        .itemsOf(listId = shownListId)
        .toImmutableList()
    private val itemById = items.associateBy { it.id }

    private fun groupCompleted(item: ShoppingItemDomain): Boolean =
        itemById[item.parentId]?.checked ?: item.checked

    val uncheckedItems: ImmutableList<ShoppingItemDomain> = items
        .filterNot(::groupCompleted)
        .toImmutableList()
    val completedItems: ImmutableList<ShoppingItemDomain> = items
        .filter(::groupCompleted)
        .toImmutableList()
    val indentedItemIds: ImmutableSet<String> = items
        .filter { it.parentId in itemById }
        .map { it.id }
        .toPersistentSet()
    val nestingParentIds: ImmutableMap<String, String> = snapshot
        .nestingParents(selectedListId)
        .toImmutableMap()
    val addingInline: Boolean = pendingEntries.any { it.saving }
    val visiblePendingEntries: ImmutableList<ShoppingEntryUi> = pendingEntries
        .filter { entry ->
            entry.item.listId == shownListId &&
                snapshot.items.none { it.id == entry.item.id }
        }
        .toImmutableList()
    // Unchecked rows in display order. The newest line below a row is closest to it, matching the
    // server, which always inserts directly below the anchor.
    val uncheckedRows: ImmutableList<ShoppingRowUi> = buildList {
        val anchored = visiblePendingEntries.filter { it.afterId != null }.groupBy { it.afterId }
        val placed = mutableSetOf<String>()
        fun addBelow(id: String, indented: Boolean) {
            if (draftAfterId == id) add(ShoppingRowUi.Draft(indented = indented))
            anchored[id].orEmpty().asReversed().forEach { entry ->
                if (placed.add(entry.item.id)) {
                    add(ShoppingRowUi.Pending(entry = entry, indented = indented))
                    addBelow(id = entry.item.id, indented = indented)
                }
            }
        }
        uncheckedItems.forEach { item ->
            add(ShoppingRowUi.Item(item = item, indented = item.id in indentedItemIds))
            addBelow(
                id = item.id,
                indented = snapshot
                    .placeBelow(item = item, afterId = item.id)
                    .first()
                    .parentId != null,
            )
        }
        visiblePendingEntries
            .filter { it.item.id !in placed }
            .forEach { add(ShoppingRowUi.Pending(entry = it, indented = false)) }
        if (draftAfterId != null && none { it is ShoppingRowUi.Draft })
            add(ShoppingRowUi.Draft(indented = false))
    }.toImmutableList()
    // Counts lines that are still being saved.
    val toBuyCount: Int = items.count { !it.checked } + visiblePendingEntries.size
    // Counts ticked items whose group is still open, although they stay among the rows above.
    val basketCount: Int = items.count { it.checked }
    private val toBuyByList: Map<String, Int> = snapshot.activeItems
        .filterNot { it.checked }
        .groupingBy { it.listId }
        .eachCount()
    private val archivedLists: List<ShoppingListDomain> = snapshot.lists
        .filter { it.archived }
        .sortedBy { it.name.lowercase() }

    // Only the lists in use have an order of their own; the archived ones wait below.
    val managedLists: ImmutableList<ShoppingManagedListUi> = (activeLists + archivedLists)
        .map { list ->
            ShoppingManagedListUi(
                list = list,
                toBuyCount = toBuyByList[list.id] ?: 0,
                selected = list.id == shownListId,
            )
        }
        .toImmutableList()
    // The household always keeps one to write on.
    private val canArchive: Boolean = activeLists.size > 1
    val canToggleArchive: Boolean = archivedList != null || canArchive

    // Lists change as a whole, so nothing on its way to the server may belong to one.
    val listsBusy: Boolean = busy || addingInline || savingItemIds.isNotEmpty()
    val canAddInline: Boolean = inlineName.isNotBlank() &&
        selectedList != null &&
        !busy &&
        !refreshing

    val moveTargets: ImmutableList<ShoppingListDomain> = activeLists
        .filterNot { it.id == (movingItem?.listId ?: selectedListId) }
        .toImmutableList()
}
