package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPeriodUi
import kotlinx.coroutines.flow.StateFlow

abstract class DinnerScreenViewModelContract : LoomViewModel() {
    data class Params(val period: DinnerPeriodUi)

    abstract val state: StateFlow<DinnerState>

    abstract fun onRefresh()

    abstract fun onShuffle()

    abstract fun onCookTonight()

    abstract fun onAddToList(ingredients: List<IngredientDomain>)

    abstract fun onWeekMoved(weeks: Int)

    abstract fun onFillDays()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
