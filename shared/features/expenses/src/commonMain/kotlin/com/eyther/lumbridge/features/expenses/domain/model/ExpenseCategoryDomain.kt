package com.eyther.lumbridge.features.expenses.domain.model

/**
 * What an expense was for, keyed as the server stores it. Older or unknown keys read as [OTHER], so
 * a category added later never breaks an older app.
 */
enum class ExpenseCategoryDomain(val key: String) {
    GROCERIES("Groceries"),
    FOOD_DRINK("Food & drink"),
    BILLS("Bills"),
    HOME("Home"),
    TRAVEL("Travel"),
    HEALTH("Health"),
    PETS("Pets"),
    GIFTS("Gifts"),
    OTHER("Other");

    companion object {
        fun fromKey(key: String): ExpenseCategoryDomain =
            entries.firstOrNull { it.key == key } ?: OTHER
    }
}
