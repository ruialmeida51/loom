package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

abstract class DinnerScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<DinnerState>

    abstract fun onRefresh()

    abstract fun onShuffle()

    abstract fun onCookTonight()

    abstract fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean)

    abstract fun onServingsChanged(meal: MealDomain, servings: Int)

    abstract fun onAddToList(ingredients: List<IngredientDomain>)

    abstract fun onWeekMoved(weeks: Int)

    abstract fun onFillWeek()

    abstract fun onPlanDay(day: LocalDate)

    abstract fun onPlanMeal(meal: MealDomain)

    abstract fun onPlanChanged(plan: DinnerPlanUi)

    abstract fun onSavePlan()

    abstract fun onClosePlan()

    abstract fun onMealSaved()

    abstract fun onDeleteMeal(meal: MealDomain)

    abstract fun onConfirmDelete()

    abstract fun onDismissDelete()

    abstract fun onDismissError()

    abstract fun onFeedbackDismissed()
}
