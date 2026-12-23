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
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.DeleteMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetIngredientAtHomeUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetMealServingsUseCase
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_added
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_meal_deleted
import com.eyther.lumbridge.features.dinner.presentation.mapper.toDinnerTextResource
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.UnsavedItems
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealState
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

private const val TAG = "MealScreenViewModel"

/** One meal: what it takes, what is missing, and when the home had it. */
@OptIn(ExperimentalCoroutinesApi::class)
class MealScreenViewModel(
    private val params: Params,
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val getShoppingStreamUseCase: GetShoppingStreamUseCase,
    private val getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
    private val getKitchenChoicesStreamUseCase: GetKitchenChoicesStreamUseCase,
    private val setIngredientAtHomeUseCase: SetIngredientAtHomeUseCase,
    private val setMealServingsUseCase: SetMealServingsUseCase,
    private val deleteMealUseCase: DeleteMealUseCase,
    private val addIngredientsToListUseCase: AddIngredientsToListUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
) : MealScreenViewModelContract() {
    private val refreshRequests = MutableStateFlow(0)

    private val unsavedItems = UnsavedItems()
    private var feedbackJob: Job? = null
    private val mutableState = MutableStateFlow(
        MealState(userId = context.userId, today = today(context.timeZone)),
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
                                meal = result.value.meal(key = params.mealKey),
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
                                kitchen = kitchen.copy(
                                    shopping = result.value,
                                    added = emptySet(),
                                ),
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

    override fun onIngredientToggled(ingredient: IngredientDomain, atHome: Boolean) {
        logManager.debug(TAG, "📝 onIngredientToggled(atHome($atHome))")

        setIngredientAtHomeUseCase(ingredient = ingredient, atHome = atHome)
    }

    override fun onServingsChanged(servings: Int) {
        logManager.debug(TAG, "📝 onServingsChanged(servings($servings))")

        setMealServingsUseCase(mealKey = params.mealKey, servings = servings)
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
                            added = ingredients.map { it.key }.toSet(),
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

    override fun onDeleteMeal() {
        logManager.debug(TAG, "📝 onDeleteMeal()")

        val meal = state.value.meal ?: return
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
                            // Deleting the home's version of a starter meal brings that one back.
                            redirectTo = if (meal.starterKey == null) RedirectTo.Deleted else null,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            acting = null,
                            deleteError = result.error.toDinnerTextResource(),
                        )
                }
            }
            // A meal that is gone takes its page along, so the Host says so.
            if (result is AppResult.Success && meal.starterKey != null)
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
            )
        }
    }

    override fun onNavigationHandled() {
        logManager.debug(TAG, "📝 onNavigationHandled()")

        mutableState.update { oldState ->
            oldState.copy(
                redirectTo = null,
            )
        }
    }

    override fun onFeedbackDismissed() {
        logManager.debug(TAG, "📝 onFeedbackDismissed()")

        feedbackJob?.cancel()
        clearFeedback()
    }

    /** The page may stay open past midnight. */
    private fun showToday(state: MutableStateFlow<MealState>) {
        val today = today(context.timeZone)
        state.update { oldState ->
            oldState.copy(
                today = today,
            )
        }
    }

    private fun startAction(action: DinnerActionUi) {
        mutableState.update { oldState ->
            oldState.copy(
                acting = action,
                actionError = null,
                deleteError = null,
            )
        }
    }

    private fun finishAction(result: AppResult<Unit>) {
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
