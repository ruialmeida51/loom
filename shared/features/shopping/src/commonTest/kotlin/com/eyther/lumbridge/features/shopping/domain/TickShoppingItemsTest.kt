package com.eyther.lumbridge.features.shopping.domain

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.data.fixtures.ShoppingEntryFixtureDataSource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import com.eyther.lumbridge.features.shopping.domain.usecase.TickShoppingItemsUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class TickShoppingItemsTest {
    private val shopping = ShoppingEntryFixtureDataSource()
    private val tickItems = TickShoppingItemsUseCase(shoppingDataSource = shopping)

    @Test
    fun everythingIsTickedInOneGoAndTheLastOfAGroupTicksItsHeading() = runTest {
        put(
            item(id = "fruit"),
            item(id = "apple", parentId = "fruit"),
            item(id = "pear", parentId = "fruit"),
            item(id = "bread"),
            item(id = "salt"),
        )

        val result = tickItems(itemIds = setOf("apple", "pear", "bread"))

        assertEquals(AppResult.Success(Unit), result)
        val saved = shopping.groupSaves.single()
        assertEquals(saved.map { it.id }.distinct(), saved.map { it.id })
        assertEquals(
            setOf("fruit", "apple", "pear", "bread"),
            saved.filter { it.checked }.map { it.id }.toSet(),
        )
    }

    @Test
    fun whatIsGoneOrTickedAlreadyIsLeftAlone() = runTest {
        put(
            item(id = "bread").copy(checked = true),
            item(id = "old").copy(listId = "archive"),
        )

        val result = tickItems(itemIds = setOf("bread", "old", "gone"))

        assertEquals(AppResult.Success(Unit), result)
        assertEquals(emptyList(), shopping.groupSaves)
    }

    private fun put(vararg items: ShoppingItemDomain) {
        shopping.snapshot.value = AppResult.Success(
            ShoppingSnapshotDomain(
                lists = listOf(
                    ShoppingListDomain(id = "home", name = "Groceries"),
                    ShoppingListDomain(id = "archive", name = "Old", archived = true),
                ),
                items = items.toList(),
            ),
        )
    }

    private fun item(id: String, parentId: String? = null): ShoppingItemDomain =
        ShoppingItemDomain(
            id = id,
            name = id,
            quantity = "",
            category = "Other",
            checked = false,
            listId = "home",
            parentId = parentId,
            version = 1,
        )
}
