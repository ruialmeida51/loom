package com.eyther.lumbridge.features.dinner.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_day_cleared
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meal_deleted
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meal_saved
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_planned
import com.eyther.lumbridge.features.dinner.presentation.mapper.daysOfWeek
import com.eyther.lumbridge.features.dinner.presentation.mapper.toDinnerTextResource
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerHostState
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerHostViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

private const val TAG = "DinnerHostViewModel"

/** What more than one page of Dinner uses: planning a day, and what a closed page says. */
class DinnerHostViewModel(
    private val planDinnersUseCase: PlanDinnersUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : DinnerHostViewModelContract() {
    private val planInput = MutableStateFlow<DinnerPlanUi?>(null)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        DinnerHostState(userId = context.userId, today = today(context.timeZone)),
    )
        .observeWith(viewModelScope) { state ->
            planInput.updateState(state) { input ->
                copy(
                    plan = input,
                )
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onPlanDay(
        day: LocalDate,
        book: DinnerBookDomain,
        people: ImmutableList<MemberDomain>,
    ) {
        logManager.debug(TAG, "📝 onPlanDay(day($day))")

        if (state.value.busy) return
        val planned = book.day(day)
        openPlan(
            plan = DinnerPlanUi(
                day = day,
                cookId = planned?.cookId ?: context.userId,
                kind = planned?.kind ?: DinnerKindDomain.MEAL,
                mealKey = planned?.let { book.mealOn(day = it) }?.key,
                title = if (planned?.kind == DinnerKindDomain.MEAL) ""
                else planned?.title.orEmpty(),
            ),
            book = book,
            people = people,
        )
    }

    override fun onPlanMeal(
        meal: MealDomain,
        book: DinnerBookDomain,
        people: ImmutableList<MemberDomain>,
    ) {
        logManager.debug(TAG, "📝 onPlanMeal(meal(${meal.key}))")

        if (state.value.busy) return
        val today = today(context.timeZone)
        val free = today.daysOfWeek().firstOrNull { book.day(it) == null }
        openPlan(
            plan = DinnerPlanUi(
                day = free ?: today,
                cookId = context.userId,
                choosesDay = true,
                mealKey = meal.key,
            ),
            book = book,
            people = people,
        )
    }

    override fun onPlanChanged(plan: DinnerPlanUi) {
        logManager.debug(TAG, "📝 onPlanChanged()")

        if (state.value.busy) return
        val short = plan.copy(title = plan.title.take(DinnerDayDomain.MAX_TITLE_LENGTH))
        planInput.value = short
    }

    override fun onSavePlan() {
        logManager.debug(TAG, "📝 onSavePlan()")

        val current = state.value
        val plan = planInput.value ?: return
        if (current.busy || !plan.complete) return
        val meal = plan.mealKey?.let { current.book.meal(key = it) }
        val day = if (plan.kind == DinnerKindDomain.MEAL) {
            // The meal was deleted by someone else while the sheet was open.
            DinnerDayDomain.of(day = plan.day, meal = meal ?: return, cookId = plan.cookId)
        } else {
            DinnerDayDomain(day = plan.day, kind = plan.kind, title = plan.title.trim())
        }
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                planError = null,
            )
        }
        launch {
            // The sheet shows what the day already has, so saving it may replace that.
            val result = planDinnersUseCase(days = listOf(day), onlyIfEmpty = false)
            mutableState.update { oldState ->
                oldState.copy(
                    busy = false,
                    planError = when (result) {
                        is AppResult.Success -> null
                        is AppResult.Failure -> result.error.toDinnerTextResource()
                    },
                )
            }
            if (result is AppResult.Success) {
                planInput.value = null
                showFeedback(
                    if (plan.kind == null) Res.string.dinner_day_cleared
                    else Res.string.dinner_planned,
                )
            }
        }
    }

    override fun onClosePlan() {
        logManager.debug(TAG, "📝 onClosePlan()")

        if (state.value.busy) return
        planInput.value = null
        mutableState.update { oldState ->
            oldState.copy(
                planError = null,
            )
        }
    }

    override fun onDismissPlanError() {
        logManager.debug(TAG, "📝 onDismissPlanError()")

        mutableState.update { oldState ->
            oldState.copy(
                planError = null,
            )
        }
    }

    override fun onMealSaved() {
        logManager.debug(TAG, "📝 onMealSaved()")

        showFeedback(Res.string.dinner_meal_saved)
    }

    override fun onMealDeleted() {
        logManager.debug(TAG, "📝 onMealDeleted()")

        showFeedback(Res.string.dinner_meal_deleted)
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun openPlan(
        plan: DinnerPlanUi,
        book: DinnerBookDomain,
        people: ImmutableList<MemberDomain>,
    ) {
        val today = today(context.timeZone)
        planInput.value = plan
        mutableState.update { oldState ->
            oldState.copy(
                today = today,
                book = book,
                people = people,
                planError = null,
            )
        }
    }

    private fun showFeedback(message: StringResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = TextResource.Resource(message),
            )
        }
        feedbackJob?.cancel()
        feedbackJob = launch {
            delay(DEFAULT_ALERT_DURATION)
            clearFeedback()
        }
    }

    private fun clearFeedback() {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = null,
            )
        }
    }
}
