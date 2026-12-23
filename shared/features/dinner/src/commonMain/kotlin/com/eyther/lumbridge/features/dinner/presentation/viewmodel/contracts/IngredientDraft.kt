package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

/** A line of the form. [id] keeps the cursor in its own line while others move. */
data class IngredientDraft(val id: Int, val name: String = "", val amount: String = "")
