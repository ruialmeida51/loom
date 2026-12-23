package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.LocalDate

abstract class DinnerHostViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<DinnerHostState>

    abstract fun onPlanDay(
        day: LocalDate,
        book: DinnerBookDomain,
        people: ImmutableList<MemberDomain>,
    )

    abstract fun onPlanMeal(
        meal: MealDomain,
        book: DinnerBookDomain,
        people: ImmutableList<MemberDomain>,
    )

    abstract fun onPlanChanged(plan: DinnerPlanUi)

    abstract fun onSavePlan()

    abstract fun onClosePlan()

    abstract fun onDismissPlanError()

    abstract fun onMealSaved()

    abstract fun onMealDeleted()

    abstract fun onFeedbackDismissed()
}
