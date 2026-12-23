package com.eyther.lumbridge.features.dinner.domain.model

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.features.dinner.domain.errors.DinnerError

/**
 * Something the home cooks: one of the meals Loom starts with, or the home's own.
 *
 * @param starterKey Which starting meal this is, or is the home's own version of.
 * @param tags Known only for the starting meals as they came.
 * @param version 0 until the home saves its own version.
 */
data class MealDomain(
    val id: String,
    val name: String,
    val starterKey: String? = null,
    val minutes: Int? = null,
    val serves: Int = DEFAULT_SERVES,
    val ingredients: List<IngredientDomain> = emptyList(),
    val notes: String = "",
    val lovedBy: Set<String> = emptySet(),
    val tags: List<MealTagDomain> = emptyList(),
    val version: Long = 0,
) {
    // Stays the same when the home changes a starting meal, so past dinners still count.
    val key: String = starterKey ?: id

    // Not in the home's own book yet: a starting meal as it came, or one being written.
    val isNew: Boolean = version == 0L

    fun validated(): MealDomain {
        requireDomain(name.isNotBlank()) { DinnerError.NameMissing() }
        return copy(
            name = name.trim(),
            notes = notes.trim(),
            ingredients = ingredients
                .filter { it.name.isNotBlank() }
                .map { it.copy(name = it.name.trim(), amount = it.amount.trim()) },
        )
    }

    companion object {
        const val DEFAULT_SERVES = 4
        const val MAX_SERVES = 24
        const val MAX_NAME_LENGTH = 80
        const val MAX_NOTES_LENGTH = 1000
        const val MAX_INGREDIENTS = 50
    }
}
