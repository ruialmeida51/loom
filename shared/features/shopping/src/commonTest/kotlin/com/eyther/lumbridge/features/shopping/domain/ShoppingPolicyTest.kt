package com.eyther.lumbridge.features.shopping.domain

import com.eyther.lumbridge.features.shopping.domain.errors.ShoppingError
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ShoppingPolicyTest {

    @Test
    fun archivedAndRemovedItemsDoNotAppearOnActiveLists() {
        val snapshot =
            ShoppingSnapshotDomain(
                listOf(
                    ShoppingListDomain("food", "Groceries"),
                    ShoppingListDomain("old", "Old", true),
                ),
                listOf(
                    item("milk", "Milk", "food"),
                    item("bread", "Bread", "food").copy(removed = true),
                    item("paint", "Paint", "old"),
                ),
            )
        assertEquals(listOf("Milk"), snapshot.activeItems.map { it.name })
        assertEquals(listOf("food"), snapshot.activeLists.map { it.id })
    }

    @Test
    fun suggestionsReuseFavoritesWithoutDuplicatingOutstandingItems() {
        val snapshot =
            ShoppingSnapshotDomain(
                listOf(ShoppingListDomain("food", "Groceries")),
                listOf(
                    item("a", "Milk", "food"),
                    item("b", "milk", "other").copy(checked = true, favorite = true),
                    item("c", "Coffee", "food").copy(checked = true, favorite = true),
                    item("d", "Bread", "food").copy(removed = true),
                ),
            )
        assertEquals(listOf("Coffee", "Bread"), snapshot.suggestions("food").map { it.name })
    }

    @Test
    fun invalidInputsCannotReachTheDataBoundary() {
        assertFailsWith<ShoppingError.InvalidItemName> { item("a", " ", "food").validated() }
        assertFailsWith<ShoppingError.InvalidListOrCategory> { item("a", "Milk", "").validated() }
        assertFailsWith<ShoppingError.InvalidListName> {
            ShoppingListDomain("list", "x".repeat(61)).validated()
        }
        assertEquals("Milk", item("a", " Milk ", "food").validated().name)
    }

    @Test
    fun reorderingTradesPositionsAndLeavesUnlistedRowsAlone() {
        val rows = listOf("a" to 2L, "b" to 5L, "new" to 6L, "c" to 9L)
            .map { (id, position) -> item(id, id, "food").copy(position = position) }
        val snapshot = ShoppingSnapshotDomain(
            lists = listOf(ShoppingListDomain("food", "Groceries")),
            items = rows + item("other", "other", "old").copy(position = 1),
        )
        val moved = snapshot.reorder(listId = "food", itemIds = listOf("c", "a", "b", "other"))
        assertEquals(
            mapOf("c" to 2L, "a" to 5L, "b" to 9L),
            moved.associate { it.id to it.position },
        )
        val saved = snapshot.withPositions(positions = moved.associate { it.id to it.position })
        assertEquals(listOf("c", "a", "new", "b"), saved.activeItems.map { it.id })
        assertEquals(emptyList(), saved.reorder(listId = "food", itemIds = listOf("c", "a", "b")))
    }

    private fun item(id: String, name: String, list: String) =
        ShoppingItemDomain(id, name, "", "Pantry", false, list)
}
