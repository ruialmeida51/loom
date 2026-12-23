package com.eyther.lumbridge.features.dinner.presentation.viewmodel

import androidx.compose.foundation.layout.size
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.DeleteMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_added
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_day_cleared
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meal_deleted
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meal_saved
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_planned
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_week_planned
import com.eyther.lumbridge.features.dinner.presentation.mapper.daysOfWeek
import com.eyther.lumbridge.features.dinner.presentation.mapper.movedByWeeks
import com.eyther.lumbridge.features.dinner.presentation.mapper.toDinnerTextResource
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

private const val TAG = "DinnerScreenViewModel"

// The server takes at most this many shopping items at a time.
private const val ITEMS_AT_ONCE = 50

/** Tonight, the week, the list of meals and one opened meal all share this. */
@OptIn(ExperimentalCoroutinesApi::class)
class DinnerScreenViewModel(
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getShoppingStreamUseCase: GetShoppingStreamUseCase,
    private val planDinnersUseCase: PlanDinnersUseCase,
    private val deleteMealUseCase: DeleteMealUseCase,
    private val addShoppingItemsUseCase: AddShoppingItemsUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : DinnerScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        DinnerState(userId = context.userId, today = today(context.timeZone)),
    )
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest {
                    getDinnerBookStreamUseCase()
                        .delayFirstAtLeast(
                            enabled = state.value.loading || state.value.refreshing,
                        )
                }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                book = result.value,
                                loading = false,
                                refreshing = false,
                                loadError = null,
                            )
                        is AppResult.Failure ->
                            copy(
                                loading = false,
                                refreshing = false,
                                loadError = result.error.toDinnerTextResource(),
                            )
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getMembersStreamUseCase(householdId = context.id) }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                members = result.value.toImmutableList(),
                            )
                        // Names are extra here; the people themselves are House's to report.
                        is AppResult.Failure -> this
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getShoppingStreamUseCase() }
                .updateState(state) { result ->
                    when (result) {
                        is AppResult.Success ->
                            copy(
                                shopping = result.value,
                            )
                        // Without the list nothing is marked as on it; planning still works.
                        is AppResult.Failure -> this
                    }
                }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        mutableState.update { oldState ->
            oldState.copy(
                today = today(context.timeZone),
                refreshing = true,
                loadError = null,
                actionError = null,
            )
        }
        refreshRequests.update { oldState -> oldState + 1 }
    }

    override fun onShuffle() {
        logManager.debug(TAG, "📝 onShuffle()")

        mutableState.update { oldState ->
            oldState.copy(
                shuffles = oldState.shuffles + 1,
            )
        }
    }

    override fun onCookTonight() {
        logManager.debug(TAG, "📝 onCookTonight()")

        val current = state.value
        val meal = current.tonightMeal ?: return
        planDays(
            days = listOf(
                DinnerDayDomain.of(day = current.today, meal = meal, cookId = context.userId),
            ),
            message = Res.string.dinner_planned,
        )
    }

    override fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean) {
        logManager.debug(TAG, "📝 onIngredientToggled(atHome($atHome))")

        mutableState.update { oldState ->
            oldState.copy(
                atHome = if (atHome) oldState.atHome + ingredient.key
                else oldState.atHome - ingredient.key,
            )
        }
    }

    override fun onServingsChanged(meal: MealDomain, servings: Int) {
        logManager.debug(TAG, "📝 onServingsChanged(servings($servings))")

        mutableState.update { oldState ->
            oldState.copy(
                servings = oldState.servings +
                    (meal.key to servings.coerceIn(1, MealDomain.MAX_SERVES)),
            )
        }
    }

    override fun onAddToList(ingredients: List<IngredientDomain>) {
        logManager.debug(TAG, "📝 onAddToList(ingredients(${ingredients.size}))")

        val list = state.value.list ?: return
        if (state.value.busy || ingredients.isEmpty()) return
        val items = ingredients.map { ingredient ->
            ShoppingItemDomain(
                id = newId(),
                name = ingredient.name,
                quantity = ingredient.amount,
                category = "Other",
                checked = false,
                listId = list.id,
            )
        }
        startAction()
        launch {
            val result = safeCall {
                items.chunked(ITEMS_AT_ONCE).forEach { addShoppingItemsUseCase(it).getOrThrow() }
            }
            finishAction(result = result)
            if (result is AppResult.Success)
                showFeedback(
                    TextResource.Plural(
                        Res.plurals.dinner_added,
                        quantity = items.size,
                        args = listOf(items.size, list.name),
                    ),
                )
        }
    }

    override fun onWeekMoved(weeks: Int) {
        logManager.debug(TAG, "📝 onWeekMoved(weeks($weeks))")

        mutableState.update { oldState ->
            oldState.copy(
                weekStart = oldState.weekStart.movedByWeeks(weeks = weeks),
            )
        }
    }

    override fun onFillWeek() {
        logManager.debug(TAG, "📝 onFillWeek()")

        val current = state.value
        val days = current.book.fill(
            dates = current.emptyDays,
            cooks = current.people.map { it.id },
            today = current.today,
        )
        if (days.isNotEmpty()) planDays(days = days, message = Res.string.dinner_week_planned)
    }

    override fun onPlanDay(day: LocalDate) {
        logManager.debug(TAG, "📝 onPlanDay(day($day))")

        val current = state.value
        if (current.busy) return
        val planned = current.book.day(day)
        openPlan(
            DinnerPlanUi(
                day = day,
                cookId = planned?.cookId ?: context.userId,
                kind = planned?.kind ?: DinnerKindDomain.MEAL,
                mealKey = planned?.let { current.book.mealOn(day = it) }?.key,
                title = if (planned?.kind == DinnerKindDomain.MEAL) ""
                else planned?.title.orEmpty(),
            ),
        )
    }

    override fun onPlanMeal(meal: MealDomain) {
        logManager.debug(TAG, "📝 onPlanMeal(meal(${meal.key}))")

        val current = state.value
        if (current.busy) return
        val free = current.today.daysOfWeek().firstOrNull { current.book.day(it) == null }
        openPlan(
            DinnerPlanUi(
                day = free ?: current.today,
                cookId = context.userId,
                choosesDay = true,
                mealKey = meal.key,
            ),
        )
    }

    override fun onPlanChanged(plan: DinnerPlanUi) {
        logManager.debug(TAG, "📝 onPlanChanged()")

        if (state.value.busy) return
        val short = plan.copy(title = plan.title.take(DinnerDayDomain.MAX_TITLE_LENGTH))
        mutableState.update { oldState ->
            oldState.copy(
                plan = short,
            )
        }
    }

    override fun onSavePlan() {
        logManager.debug(TAG, "📝 onSavePlan()")

        val current = state.value
        val plan = current.plan ?: return
        if (current.busy || !plan.complete) return
        val meal = plan.mealKey?.let { current.book.meal(key = it) }
        val day = if (plan.kind == DinnerKindDomain.MEAL) {
            // The meal was deleted by someone else while the sheet was open.
            DinnerDayDomain.of(day = plan.day, meal = meal ?: return, cookId = plan.cookId)
        } else {
            DinnerDayDomain(day = plan.day, kind = plan.kind, title = plan.title.trim())
        }
        planDays(
            days = listOf(day),
            message = if (plan.kind == null) Res.string.dinner_day_cleared
            else Res.string.dinner_planned,
        )
    }

    override fun onClosePlan() {
        logManager.debug(TAG, "📝 onClosePlan()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                plan = null,
                planError = null,
            )
        }
    }

    override fun onMealSaved() {
        logManager.debug(TAG, "📝 onMealSaved()")

        showFeedback(TextResource.Resource(Res.string.dinner_meal_saved))
    }

    override fun onDeleteMeal(meal: MealDomain) {
        logManager.debug(TAG, "📝 onDeleteMeal(meal(${meal.key}))")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = meal,
                deleteError = null,
            )
        }
    }

    override fun onConfirmDelete() {
        logManager.debug(TAG, "📝 onConfirmDelete()")

        val meal = state.value.deleting ?: return
        if (state.value.busy) return
        startAction()
        launch {
            val result = deleteMealUseCase(meal = meal)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            deleting = null,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            deleteError = result.error.toDinnerTextResource(),
                        )
                }
            }
            if (result is AppResult.Success)
                showFeedback(TextResource.Resource(Res.string.dinner_meal_deleted))
        }
    }

    override fun onDismissDelete() {
        logManager.debug(TAG, "📝 onDismissDelete()")

        if (state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                deleting = null,
                deleteError = null,
            )
        }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                actionError = null,
                planError = null,
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    private fun openPlan(plan: DinnerPlanUi) {
        mutableState.update { oldState ->
            oldState.copy(
                plan = plan,
                planError = null,
            )
        }
    }

    private fun planDays(days: List<DinnerDayDomain>, message: StringResource) {
        if (state.value.busy) return
        startAction()
        launch {
            val result = planDinnersUseCase(days = days)
            finishAction(result = result)
            if (result is AppResult.Success) {
                mutableState.update { oldState ->
                    oldState.copy(
                        plan = null,
                    )
                }
                showFeedback(TextResource.Resource(message))
            }
        }
    }

    private fun startAction() {
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                actionError = null,
                planError = null,
                deleteError = null,
            )
        }
    }

    private fun finishAction(result: AppResult<Unit>) {
        mutableState.update { oldState ->
            when (result) {
                is AppResult.Success ->
                    oldState.copy(
                        busy = false,
                    )
                is AppResult.Failure -> {
                    val message = result.error.toDinnerTextResource()
                    oldState.copy(
                        busy = false,
                        // The sheet covers the page, so it shows its own failure.
                        planError = message.takeIfOpen(open = oldState.plan != null),
                        actionError = message.takeIfOpen(open = oldState.plan == null),
                    )
                }
            }
        }
    }

    private fun TextResource.takeIfOpen(open: Boolean): TextResource? = if (open) this else null

    private fun showFeedback(message: TextResource) {
        mutableState.update { oldState ->
            oldState.copy(
                feedback = message,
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
