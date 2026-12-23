package com.eyther.lumbridge.features.dinner.presentation.model

import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain

/** Keeps their ids until they are saved, so a second try after a lost reply is the same items. */
internal class UnsavedItems {
    private val ids = mutableMapOf<String, String>()

    fun byId(ingredients: List<IngredientDomain>, listId: String): Map<String, IngredientDomain> =
        ingredients.associateBy { ingredient ->
            ids.getOrPut("$listId/${ingredient.key}/${ingredient.amount}") { newId() }
        }

    fun onSaved() = ids.clear()
}
