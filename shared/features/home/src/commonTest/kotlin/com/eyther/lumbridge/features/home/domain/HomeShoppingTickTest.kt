package com.eyther.lumbridge.features.home.domain

import com.eyther.lumbridge.features.home.domain.model.HomeShoppingDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeShoppingTickTest {
    private val taco = item(id = "taco", parentId = null)
    private val shells = item(id = "shells", parentId = "taco")
    private val milk = item(id = "milk", parentId = null)
    private val shopping = HomeShoppingDomain(
        list = ShoppingListDomain("groceries", "Groceries"),
        items = listOf(taco, shells, milk),
        snapshot = ShoppingSnapshotDomain(
            lists = listOf(ShoppingListDomain("groceries", "Groceries")),
            items = listOf(taco, shells, milk),
        ),
    )

    @Test
    fun tickingAnItemTakesItsNestedItemsWithIt() {
        val tick = shopping.tick(taco)

        assertEquals(setOf("taco", "shells"), tick.after.map { it.id }.toSet())
        assertTrue(tick.after.all { it.checked })
    }

    @Test
    fun undoRestoresTheOldRowsOnTopOfTheSavedVersions() {
        val tick = shopping.tick(milk)
        val undo = tick.undo(saved = tick.after.map { it.copy(version = 9) })

        assertEquals(listOf(milk.copy(version = 9)), undo)
    }

    @Test
    fun tickedItemsLeaveTheCard() {
        assertEquals(listOf(milk), shopping.withoutItems(setOf("taco", "shells")).items)
    }

    private fun item(id: String, parentId: String?) =
        ShoppingItemDomain(
            id = id,
            name = id,
            quantity = "",
            category = "Other",
            checked = false,
            listId = "groceries",
            version = 1,
            parentId = parentId,
        )
}
