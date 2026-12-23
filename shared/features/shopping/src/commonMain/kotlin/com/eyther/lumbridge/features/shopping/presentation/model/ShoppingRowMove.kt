package com.eyther.lumbridge.features.shopping.presentation.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/**
 * One step of a drag.
 *
 * @param rows The checklist after the step.
 * @param passedKeys The rows the moved block swapped places with.
 */
data class ShoppingRowMove(val rows: ImmutableList<ShoppingRowUi>, val passedKeys: Set<String>)

/**
 * The rows that travel with [itemId]: a top-level item takes the items grouped under it, a grouped
 * item moves alone. Lines still being saved below an item stay attached to it.
 */
internal fun List<ShoppingRowUi>.blockOf(itemId: String): IntRange? {
    val start = indexOfFirst { it is ShoppingRowUi.Item && it.key == itemId }
    if (start < 0) return null
    val grouped = this[start].indented
    val next = (start + 1..lastIndex).firstOrNull { startsBlock(index = it, grouped = grouped) }
    return start until (next ?: size)
}

/** The block [itemId] would swap with; a grouped item never leaves its group. */
internal fun List<ShoppingRowUi>.neighbourOf(itemId: String, down: Boolean): IntRange? {
    val block = blockOf(itemId = itemId) ?: return null
    val grouped = this[block.first].indented
    val index = if (down) {
        block.last + 1
    } else {
        (block.first - 1 downTo 0).firstOrNull { startsBlock(index = it, grouped = grouped) }
            ?: return null
    }
    val neighbour = getOrNull(index) ?: return null
    return if (neighbour.indented == grouped) blockOf(itemId = neighbour.key) else null
}

internal fun List<ShoppingRowUi>.moveBlock(itemId: String, down: Boolean): ShoppingRowMove? {
    val block = blockOf(itemId = itemId) ?: return null
    val neighbour = neighbourOf(itemId = itemId, down = down) ?: return null
    val upper = if (down) block else neighbour
    val lower = if (down) neighbour else block
    return ShoppingRowMove(
        rows = buildList {
            addAll(this@moveBlock.take(upper.first))
            addAll(this@moveBlock.slice(lower))
            addAll(this@moveBlock.slice(upper))
            addAll(this@moveBlock.drop(lower.last + 1))
        }
            .toImmutableList(),
        passedKeys = slice(neighbour).map { it.key }.toSet(),
    )
}

/** These rows arranged like [order]; a row it does not hold stays below the one it follows here. */
internal fun List<ShoppingRowUi>.inOrderOf(
    order: List<ShoppingRowUi>,
): ImmutableList<ShoppingRowUi> {
    val current = associateBy { it.key }
    val arranged = order.mapNotNull { current[it.key] }.toMutableList()
    val placed = arranged.map { it.key }.toSet()
    forEachIndexed { index, row ->
        if (row.key !in placed) {
            val above = getOrNull(index - 1)?.key
            arranged.add(index = arranged.indexOfFirst { it.key == above } + 1, element = row)
        }
    }
    return arranged.toImmutableList()
}

internal fun List<ShoppingRowUi>.itemIds(): List<String> =
    filterIsInstance<ShoppingRowUi.Item>().map { it.item.id }

private fun List<ShoppingRowUi>.startsBlock(index: Int, grouped: Boolean): Boolean {
    val row = this[index]
    return row is ShoppingRowUi.Item && (grouped || !row.indented)
}
