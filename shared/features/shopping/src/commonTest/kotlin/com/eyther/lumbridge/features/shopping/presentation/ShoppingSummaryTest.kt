package com.eyther.lumbridge.features.shopping.presentation

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ShoppingSummaryTest {

    @Test
    fun aGroupMemberInTheBasketCountsThereWhileItsGroupIsStillOpen() {
        val state = stateOf(
            item(id = "sauce"),
            item(id = "garlic", parentId = "sauce", checked = true),
            item(id = "milk"),
        )

        assertEquals(2, state.toBuyCount)
        assertEquals(1, state.basketCount)
    }

    @Test
    fun theListsSheetCountsEachListOnItsOwnAndKeepsArchivedOnesLastAndEmpty() {
        val state = stateOf(
            item(id = "milk"),
            item(id = "plasters", listId = "pharmacy"),
            item(id = "syrup", listId = "pharmacy"),
            item(id = "charcoal", listId = "old"),
        )

        assertEquals(
            listOf("Groceries" to 1, "Pharmacy" to 2, "Old" to 0),
            state.managedLists.map { it.list.name to it.toBuyCount },
        )
        assertTrue(state.managedLists.single { it.selected }.list.id == "groceries")
    }

    private fun stateOf(vararg items: ShoppingItemDomain): ShoppingState = ShoppingState(
        snapshot = ShoppingSnapshotDomain(
            lists = listOf(
                list(id = "pharmacy", name = "Pharmacy"),
                list(id = "groceries", name = "Groceries"),
                list(id = "old", name = "Old").copy(archived = true),
            ),
            items = items.toList(),
        ),
        selectedListId = "groceries",
    )

    private fun list(id: String, name: String): ShoppingListDomain =
        ShoppingListDomain(id = id, name = name)

    private fun item(
        id: String,
        listId: String = "groceries",
        parentId: String? = null,
        checked: Boolean = false,
    ): ShoppingItemDomain = ShoppingItemDomain(
        id = id,
        name = id,
        quantity = "",
        category = "Household",
        checked = checked,
        listId = listId,
        parentId = parentId,
    )
}
