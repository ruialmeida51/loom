package com.eyther.lumbridge.features.shopping.presentation

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingEntryUi
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingRowUi
import com.eyther.lumbridge.features.shopping.presentation.model.inOrderOf
import com.eyther.lumbridge.features.shopping.presentation.model.moveBlock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ShoppingRowMoveTest {
    private val rows = listOf(
        row(id = "milk"),
        row(id = "fruit"),
        row(id = "apples", indented = true),
        row(id = "pears", indented = true),
        row(id = "bread"),
        ShoppingRowUi.Pending(
            entry = ShoppingEntryUi(item = item(id = "saving")),
            indented = false,
        ),
    )

    @Test
    fun aPlainRowJumpsOverAWholeGroup() {
        val move = rows.moveBlock(itemId = "milk", down = true)
        assertEquals(
            listOf("fruit", "apples", "pears", "milk", "bread", "saving"),
            move?.rows?.map { it.key },
        )
        assertEquals(setOf("fruit", "apples", "pears"), move?.passedKeys)
    }

    @Test
    fun aGroupTravelsWithItsItemsAndALineBeingSavedStaysAttached() {
        assertEquals(
            listOf("milk", "bread", "saving", "fruit", "apples", "pears"),
            rows.moveBlock(itemId = "fruit", down = true)?.rows?.map { it.key },
        )
        assertEquals(
            listOf("milk", "bread", "saving", "fruit", "apples", "pears"),
            rows.moveBlock(itemId = "bread", down = false)?.rows?.map { it.key },
        )
    }

    @Test
    fun aGroupedItemMovesOnlyInsideItsGroup() {
        assertEquals(
            listOf("milk", "fruit", "pears", "apples", "bread", "saving"),
            rows.moveBlock(itemId = "apples", down = true)?.rows?.map { it.key },
        )
        assertNull(rows.moveBlock(itemId = "apples", down = false))
        assertNull(rows.moveBlock(itemId = "pears", down = true))
    }

    @Test
    fun aHeldOrderKeepsItsShapeWhileRowsComeAndGo() {
        val held = rows.moveBlock(itemId = "milk", down = true)?.rows.orEmpty()
        val eggs = ShoppingRowUi.Pending(
            entry = ShoppingEntryUi(item = item(id = "eggs")),
            indented = false,
        )
        val changed = rows.take(1) + eggs + rows.drop(1).dropLast(1)
        assertEquals(
            listOf("fruit", "apples", "pears", "milk", "eggs", "bread"),
            changed.inOrderOf(order = held).map { it.key },
        )
    }

    @Test
    fun theEndsOfTheListAndUnknownRowsDoNotMove() {
        assertNull(rows.moveBlock(itemId = "milk", down = false))
        assertNull(rows.moveBlock(itemId = "bread", down = true))
        assertNull(rows.moveBlock(itemId = "saving", down = false))
    }

    private fun row(id: String, indented: Boolean = false): ShoppingRowUi =
        ShoppingRowUi.Item(item = item(id = id), indented = indented)

    private fun item(id: String): ShoppingItemDomain = ShoppingItemDomain(
        id = id,
        name = id,
        quantity = "",
        category = "Other",
        checked = false,
        listId = "list",
    )
}
