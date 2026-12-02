package com.eyther.lumbridge.features.expenses.domain

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import kotlin.test.Test
import kotlin.test.assertEquals

class ExpenseCategoryTest {

    @Test
    fun serverKeysRoundTripAndUnknownKeysReadAsOther() {
        ExpenseCategoryDomain.entries.forEach { category ->
            assertEquals(category, ExpenseCategoryDomain.fromKey(category.key))
        }
        assertEquals(ExpenseCategoryDomain.FOOD_DRINK, ExpenseCategoryDomain.fromKey("Food & drink"))
        assertEquals(ExpenseCategoryDomain.OTHER, ExpenseCategoryDomain.fromKey("housing"))
    }
}
