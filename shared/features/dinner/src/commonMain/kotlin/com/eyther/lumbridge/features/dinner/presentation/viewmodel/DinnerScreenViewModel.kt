package com.eyther.lumbridge.features.dinner.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayFirstAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ALERT_DURATION
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanEmptyDaysUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetIngredientAtHomeUseCase
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_added
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_already_planned
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_planned
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_week_planned
import com.eyther.lumbridge.features.dinner.presentation.mapper.movedByWeeks
import com.eyther.lumbridge.features.dinner.presentation.mapper.toDinnerTextResource
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.UnsavedItems
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerState
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

private const val TAG = "DinnerScreenViewModel"

/** Tonight and the week around it. */
@OptIn(ExperimentalCoroutinesApi::class)
class DinnerScreenViewModel(
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getShoppingStreamUseCase: GetShoppingStreamUseCase,
    private val getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
    private val getKitchenChoicesStreamUseCase: GetKitchenChoicesStreamUseCase,
    private val setIngredientAtHomeUseCase: SetIngredientAtHomeUseCase,
    private val planEmptyDaysUseCase: PlanEmptyDaysUseCase,
    private val addIngredientsToListUseCase: AddIngredientsToListUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : DinnerScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)

    private val unsavedItems = UnsavedItems()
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
                                kitchen = kitchen.copy(
                                    people = result.value.count { it.active },
                                ),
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
                                kitchen = kitchen.withShopping(loaded = result.value),
                            )
                        // Without the list nothing is marked as on it; planning still works.
                        is AppResult.Failure -> this
                    }
                }
        }
        .observeWith(viewModelScope) { state ->
            getShoppingSelectionStreamUseCase().updateState(state) { listId ->
                copy(
                    kitchen = kitchen.copy(
                        preferredListId = listId.orEmpty(),
                    ),
                )
            }
        }
        .observeWith(viewModelScope) { state ->
            refreshRequests
                .flatMapLatest { getKitchenChoicesStreamUseCase() }
                .updateState(state) { choices ->
                    copy(
                        kitchen = kitchen.copy(
                            choices = choices,
                        ),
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
            message = Res.string.dinner_planned,
        )
    }

    override fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean) {
        logManager.debug(TAG, "📝 onIngredientToggled(atHome($atHome))")

        setIngredientAtHomeUseCase(ingredient = ingredient, atHome = atHome)
    }

    override fun onAddToList(ingredients: List<IngredientDomain>) {
        logManager.debug(TAG, "📝 onAddToList(ingredients(${ingredients.size}))")

        val list = state.value.list ?: return
        if (state.value.busy || ingredients.isEmpty()) return
        val items = unsavedItems.byId(ingredients = ingredients, listId = list.id)
        startAction(action = DinnerActionUi.ADD_TO_LIST)
        launch {
            val result = addIngredientsToListUseCase(
                ingredientsByItemId = items,
                listId = list.id,
            )
            if (result is AppResult.Success) {
                unsavedItems.onSaved()
                mutableState.update { oldState ->
                    oldState.copy(
                        kitchen = oldState.kitchen.copy(
                            added = oldState.kitchen.added + items,
                        ),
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
            message = Res.string.dinner_week_planned,
        )
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                actionError = null,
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

    /** Never over what somebody else planned a moment ago. */
    private fun planDays(
        days: List<DinnerDayDomain>,
        action: DinnerActionUi,
        message: StringResource,
    ) {
        if (state.value.busy) return
        startAction(action = action)
        launch {
            val result = planEmptyDaysUseCase(days = days)
            finishAction(result = result)
            if (result is AppResult.Success) {
                showFeedback(
                    TextResource.Resource(
                        if (result.value) message else Res.string.dinner_already_planned,
                    ),
                )
            }
        }
    }

    private fun startAction(action: DinnerActionUi) {
        mutableState.update { oldState ->
            oldState.copy(
                acting = action,
                actionError = null,
            )
        }
    }

    private fun finishAction(result: AppResult<*>) {
        mutableState.update { oldState ->
            oldState.copy(
                acting = null,
                actionError = when (result) {
                    is AppResult.Success -> null
                    is AppResult.Failure -> result.error.toDinnerTextResource()
                },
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
