package com.eyther.lumbridge.features.dinner.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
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
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource

private const val TAG = "DinnerScreenViewModel"

/** Tonight, the week, the list of meals and one opened meal all share this. */
@OptIn(ExperimentalCoroutinesApi::class)
class DinnerScreenViewModel(
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getShoppingStreamUseCase: GetShoppingStreamUseCase,
    private val getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
    private val planDinnersUseCase: PlanDinnersUseCase,
    private val deleteMealUseCase: DeleteMealUseCase,
    private val addIngredientsToListUseCase: AddIngredientsToListUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : DinnerScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)
    private val planInput = MutableStateFlow<DinnerPlanUi?>(null)

    // Kept until the items are saved, so a second try after a lost reply is the same items.
    private val unsavedItemIds = mutableMapOf<String, String>()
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
                .onEach { showToday(state = state) }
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
                                justAdded = persistentSetOf(),
                            )
                        // Without the list nothing is marked as on it; planning still works.
                        is AppResult.Failure -> this
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            getShoppingSelectionStreamUseCase().updateState(state) { listId ->
                copy(
                    preferredListId = listId.orEmpty(),
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            planInput.updateState(state) { input ->
                copy(
                    plan = input,
                )
            }
        }

    override val state = mutableState.asStateFlow()

    override fun onRefresh() {
        logManager.debug(TAG, "📝 onRefresh()")

        if (state.value.refreshing) return
        showToday(state = mutableState)
        mutableState.update { oldState ->
            oldState.copy(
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
            action = DinnerActionUi.COOK,
            onlyIfEmpty = true,
            message = Res.string.dinner_planned,
        )
    }

    override fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean) {
        logManager.debug(TAG, "📝 onIngredientToggled(atHome($atHome))")

        mutableState.update { oldState ->
            oldState.copy(
                atHome = (
                    if (atHome) oldState.atHome + ingredient.key
                    else oldState.atHome - ingredient.key
                ).toImmutableSet(),
            )
        }
    }

    override fun onServingsChanged(meal: MealDomain, servings: Int) {
        logManager.debug(TAG, "📝 onServingsChanged(servings($servings))")

        mutableState.update { oldState ->
            oldState.copy(
                servings = (
                    oldState.servings +
                        (meal.key to servings.coerceIn(1, MealDomain.MAX_SERVES))
                ).toImmutableMap(),
            )
        }
    }

    override fun onAddToList(ingredients: List<IngredientDomain>) {
        logManager.debug(TAG, "📝 onAddToList(ingredients(${ingredients.size}))")

        val list = state.value.list ?: return
        if (state.value.busy || ingredients.isEmpty()) return
        val items = ingredients.associateBy { ingredient ->
            unsavedItemIds.getOrPut("${list.id}/${ingredient.key}/${ingredient.amount}") { newId() }
        }
        startAction(action = DinnerActionUi.ADD_TO_LIST)
        launch {
            val result = addIngredientsToListUseCase(
                ingredientsByItemId = items,
                listId = list.id,
            )
            if (result is AppResult.Success) {
                unsavedItemIds.clear()
                mutableState.update { oldState ->
                    oldState.copy(
                        justAdded = ingredients.map { it.key }.toImmutableSet(),
                    )
                }
                showFeedback(
                    TextResource.Plural(
                        Res.plurals.dinner_added,
                        quantity = items.size,
                        args = listOf(items.size, list.name),
                    ),
                )
            }
            finishAction(result = result)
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
            // Without the list of people, whoever is planning cooks.
            cooks = current.people.map { it.id }.ifEmpty { listOf(context.userId) },
            today = current.today,
        )
        if (days.isEmpty()) return
        planDays(
            days = days,
            action = DinnerActionUi.FILL_WEEK,
            onlyIfEmpty = true,
            message = Res.string.dinner_week_planned,
        )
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
        planDays(
            days = listOf(day),
            action = DinnerActionUi.SAVE_PLAN,
            // The sheet shows what the day already has, so saving it may replace that.
            onlyIfEmpty = false,
            message = if (plan.kind == null) Res.string.dinner_day_cleared
            else Res.string.dinner_planned,
        )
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
        startAction(action = DinnerActionUi.DELETE)
        launch {
            val result = deleteMealUseCase(meal = meal)
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            acting = null,
                            deleting = null,
                            // Deleting the home's version of a starting meal brings that one back.
                            deletedKey = if (meal.starterKey == null) meal.key
                            else oldState.deletedKey,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            acting = null,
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

    /** The page may stay open past midnight. */
    private fun showToday(state: MutableStateFlow<DinnerState>) {
        val today = today(context.timeZone)
        state.update { oldState ->
            oldState.movedToToday(today = today)
        }
    }

    private fun openPlan(plan: DinnerPlanUi) {
        planInput.value = plan
        mutableState.update { oldState ->
            oldState.copy(
                planError = null,
            )
        }
    }

    private fun planDays(
        days: List<DinnerDayDomain>,
        action: DinnerActionUi,
        onlyIfEmpty: Boolean,
        message: StringResource,
    ) {
        if (state.value.busy) return
        startAction(action = action)
        launch {
            val result = planDinnersUseCase(days = days, onlyIfEmpty = onlyIfEmpty)
            finishAction(result = result)
            if (result is AppResult.Success) {
                planInput.value = null
                showFeedback(TextResource.Resource(message))
            }
        }
    }

    private fun startAction(action: DinnerActionUi) {
        mutableState.update { oldState ->
            oldState.copy(
                acting = action,
                actionError = null,
                planError = null,
                deleteError = null,
            )
        }
    }

    private fun finishAction(result: AppResult<Unit>) {
        val message = when (result) {
            is AppResult.Success -> null
            is AppResult.Failure -> result.error.toDinnerTextResource()
        }
        // The sheet covers the page, so it shows its own failure.
        val planOpen = planInput.value != null
        mutableState.update { oldState ->
            oldState.copy(
                acting = null,
                planError = if (planOpen) message else null,
                actionError = if (planOpen) null else message,
            )
        }
    }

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
