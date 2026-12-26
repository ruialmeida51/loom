package com.eyther.lumbridge.core.domain

/**
 * Puts what [order] names first, in that order. Anything it does not know stays as it was, after
 * them, and an id that is gone counts for nothing.
 */
fun <T> List<T>.inSavedOrder(order: List<String>, id: (item: T) -> String): List<T> {
    val places = order.withIndex().associate { (place, itemId) -> itemId to place }
    return sortedBy { item -> places[id(item)] ?: order.size }
}

/** These ids with [id] one place [later] or earlier, or null when it cannot go that way. */
fun List<String>.movedOneStep(id: String, later: Boolean): List<String>? {
    val from = indexOf(id)
    val to = if (later) from + 1 else from - 1
    if (from == -1 || to !in indices) return null
    return toMutableList().apply { add(index = to, element = removeAt(from)) }
}
