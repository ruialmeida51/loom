package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import kotlinx.coroutines.flow.StateFlow

abstract class MealScreenViewModelContract : LoomViewModel() {
    data class Params(val mealKey: String)

    abstract val state: StateFlow<MealState>

    abstract fun onRefresh()

    abstract fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean)

    abstract fun onServingsChanged(servings: Int)

    abstract fun onAddToList(ingredients: List<IngredientDomain>)

    abstract fun onDeleteMeal()

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
