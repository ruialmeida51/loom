package com.eyther.lumbridge.features.shopping.domain.model

/**
 * @param items Live items (not removed) of every list.
 * @param history The most recently removed items, read only to suggest what to add again.
 */
data class ShoppingSnapshotDomain(
    val lists: List<ShoppingListDomain> = emptyList(),
    val items: List<ShoppingItemDomain> = emptyList(),
    val history: List<ShoppingItemDomain> = emptyList(),
) {

    val activeLists: List<ShoppingListDomain> = lists
        .filterNot { it.archived }
        .sortedBy { it.name.lowercase() }
    private val activeListIds: Set<String> = activeLists.map { it.id }.toSet()

    // In the order they are shown: each group right below the item it belongs to.
    private val liveItems: List<ShoppingItemDomain> = run {
        val live = items.filterNot { it.removed }.sortedBy { it.position }
        val ids = live.map { it.id }.toSet()
        val children = live.groupBy { it.parentId }
        live.filter { it.parentId !in ids }.flatMap { listOf(it) + children[it.id].orEmpty() }
    }
    val activeItems: List<ShoppingItemDomain> = liveItems.filter { it.listId in activeListIds }

    /** What [listId] holds, also when it is archived. */
    fun itemsOf(listId: String): List<ShoppingItemDomain> = liveItems.filter { it.listId == listId }

    fun groupFor(item: ShoppingItemDomain): List<ShoppingItemDomain> {
        val rootId = item.parentId ?: item.id
        return items.filter {
            it.id == rootId || it.id == item.id || (it.parentId == rootId && !it.removed)
        }
    }

    private val nestingParentsByList: Map<String, Map<String, String>> = run {
        val parentsWithChildren = items.filterNot { it.removed }.mapNotNull { it.parentId }.toSet()
        activeItems
            .groupBy { it.listId }
            .mapValues { (_, list) ->
                var previousRoot: ShoppingItemDomain? = null
                buildMap {
                    list.forEach { item ->
                        if (item.parentId == null && !item.checked) {
                            val previous = previousRoot
                            if (previous != null && item.id !in parentsWithChildren)
                                put(item.id, previous.id)
                            previousRoot = item
                        }
                    }
                }
            }
    }

    fun nestingParents(listId: String): Map<String, String> = nestingParentsByList[listId].orEmpty()

    fun nestingParent(item: ShoppingItemDomain): ShoppingItemDomain? =
        nestingParents(item.listId)[item.id]?.let { parentId ->
            items.firstOrNull { it.id == parentId }
        }

    /** Preserve the complete family so the server can validate every version before changing it. */
    fun changeGroup(item: ShoppingItemDomain): List<ShoppingItemDomain> {
        val before = items.first { it.id == item.id }
        val affected = (groupFor(before) +
                item.parentId
                    ?.let { id -> items.firstOrNull { it.id == id }?.let(::groupFor) }
                    .orEmpty())
            .distinctBy { it.id }
        var changed = affected.map { row ->
            when {
                row.id == item.id -> item
                before.parentId == null &&
                    row.parentId == before.id &&
                    item.removed &&
                    !before.removed -> row.copy(parentId = null)
                before.parentId == null &&
                    row.parentId == before.id &&
                    item.listId != before.listId -> row.copy(listId = item.listId)
                before.parentId == null &&
                    row.parentId == before.id &&
                    item.checked != before.checked -> row.copy(checked = item.checked)
                else -> row
            }
        }
        val parents = setOfNotNull(before.parentId, item.parentId)
        parents.forEach { parentId ->
            val children = changed.filter { it.parentId == parentId && !it.removed }
            if (children.isNotEmpty())
                changed = changed.map {
                    if (it.id == parentId)
                        it.copy(checked = children.all { child -> child.checked })
                    else it
                }
        }
        return changed
    }

    /**
     * Mirrors the server's insert-below rule: [item] takes the position after [afterId] and joins
     * the anchor's group. Returns the new row first, then every row that moved; without an active
     * anchor in the same list the item is returned unchanged and is appended.
     */
    fun placeBelow(item: ShoppingItemDomain, afterId: String): List<ShoppingItemDomain> {
        val anchor = items.firstOrNull {
            it.id == afterId && it.listId == item.listId && !it.removed
        }
            ?: return listOf(item)
        val anchorHasChildren = items.any { it.parentId == anchor.id && !it.removed }
        val parentId = anchor.parentId ?: if (anchorHasChildren) anchor.id else null
        val moved = items
            .filter { it.listId == item.listId && it.position > anchor.position }
            .map { it.copy(position = it.position + 1) }
        return listOf(item.copy(parentId = parentId, position = anchor.position + 1)) + moved
    }

    /**
     * Mirrors the server's reorder rule: the listed rows trade the positions they already hold, and
     * every other row stays where it is. Returns the rows that moved.
     */
    fun reorder(listId: String, itemIds: List<String>): List<ShoppingItemDomain> {
        val rows = items.filter { it.listId == listId && !it.removed }.associateBy { it.id }
        val wanted = itemIds.distinct().mapNotNull { rows[it] }
        val positions = wanted.map { it.position }.sorted()
        return wanted
            .zip(positions) { item, position -> item.copy(position = position) }
            .filter { it.position != rows.getValue(it.id).position }
    }

    fun withPositions(positions: Map<String, Long>): ShoppingSnapshotDomain =
        if (positions.isEmpty()) this
        else
            copy(
                items = items.map { item ->
                    positions[item.id]?.let { item.copy(position = it) } ?: item
                },
            )

    fun resolveActiveListId(preferredId: String): String =
        activeLists.firstOrNull { it.id == preferredId }?.id
            ?: activeLists.firstOrNull { it.name == "Groceries" }?.id
            ?: activeLists.firstOrNull()?.id.orEmpty()

    fun findReusableItem(listId: String, name: String): ShoppingItemDomain? = items.firstOrNull {
        it.listId == listId && it.name.equals(name, ignoreCase = true)
    }

    /** Starred history remains reusable after completion/removal within its original list. */
    fun favorites(listId: String): List<ShoppingItemDomain> =
        items
            .filter { it.listId == listId && it.favorite }
            .sortedBy { it.name.lowercase() }
            .distinctBy { it.name.trim().lowercase() }

    fun containsUncheckedItem(listId: String, name: String): Boolean = activeItems.any {
        it.listId == listId && !it.checked && it.name.equals(name, ignoreCase = true)
    }

    fun suggestions(listId: String): List<ShoppingItemDomain> =
        (items + history)
            .filter { it.favorite || it.checked || it.removed }
            .filter { candidate ->
                activeItems.none {
                    it.listId == listId && !it.checked && it.name.equals(candidate.name, true)
                }
            }
            .sortedWith(
                compareByDescending<ShoppingItemDomain> { it.favorite }
                    .thenBy { it.name.lowercase() },
            )
            .distinctBy { it.name.trim().lowercase() }
            .take(8)

    companion object {
        // Removed items kept for suggestions; older history stays on the server only.
        const val HISTORY_SIZE = 100
    }
}
