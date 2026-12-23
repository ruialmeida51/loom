package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import kotlinx.coroutines.flow.StateFlow

abstract class DinnerScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<DinnerState>

    abstract fun onRefresh()

    abstract fun onShuffle()

    abstract fun onCookTonight()

    abstract fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean)

    abstract fun onAddToList(ingredients: List<IngredientDomain>)

    abstract fun onWeekMoved(weeks: Int)

    abstract fun onFillWeek()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
