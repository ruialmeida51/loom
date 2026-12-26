package com.eyther.lumbridge.core.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InSavedOrderTest {
    private val lists = listOf("groceries", "ikea", "pharmacy")

    @Test
    fun whatHasASavedPlaceGoesThere() {
        assertEquals(
            listOf("pharmacy", "groceries", "ikea"),
            arranged(order = listOf("pharmacy", "groceries", "ikea")),
        )
    }

    @Test
    fun newOnesGoLastInTheOrderTheyCame() {
        assertEquals(listOf("pharmacy", "groceries", "ikea"), arranged(order = listOf("pharmacy")))
        assertEquals(lists, arranged(order = emptyList()))
    }

    @Test
    fun deletedOnesLeaveNoGap() {
        assertEquals(
            listOf("pharmacy", "groceries", "ikea"),
            arranged(order = listOf("deleted", "pharmacy", "gone", "groceries")),
        )
    }

    @Test
    fun oneStepEndsWhereTheListDoes() {
        assertEquals(
            listOf("ikea", "groceries", "pharmacy"),
            lists.movedOneStep(id = "groceries", later = true),
        )
        assertEquals(
            listOf("groceries", "pharmacy", "ikea"),
            lists.movedOneStep(id = "pharmacy", later = false),
        )
        assertNull(lists.movedOneStep(id = "groceries", later = false))
        assertNull(lists.movedOneStep(id = "pharmacy", later = true))
        assertNull(lists.movedOneStep(id = "deleted", later = true))
    }

    private fun arranged(order: List<String>): List<String> =
        lists.inSavedOrder(order = order) { it }
}
