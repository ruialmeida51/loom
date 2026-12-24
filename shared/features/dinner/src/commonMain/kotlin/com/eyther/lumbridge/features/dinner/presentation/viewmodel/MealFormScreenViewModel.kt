package com.eyther.lumbridge.features.dinner.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.coroutines.extensions.delayAtLeast
import com.eyther.lumbridge.core.coroutines.stateflow.launchWith
import com.eyther.lumbridge.core.coroutines.stateflow.observeWith
import com.eyther.lumbridge.core.coroutines.stateflow.updateState
import com.eyther.lumbridge.core.domain.newId
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.viewmodel.SavedDraft
import com.eyther.lumbridge.features.dinner.domain.errors.DinnerError
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SaveMealUseCase
import com.eyther.lumbridge.features.dinner.presentation.mapper.toDinnerTextResource
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormState
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.draft.IngredientDraft
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

private const val TAG = "MealFormScreenViewModel"

class MealFormScreenViewModel(
    private val params: MealFormScreenViewModelContract.Params,
    private val getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
    private val getMembersStreamUseCase: GetMembersStreamUseCase,
    private val saveMealUseCase: SaveMealUseCase,
    private val context: HouseholdContextDomain,
    private val logManager: LogManager,
    savedStateHandle: SavedStateHandle,
) : MealFormScreenViewModelContract() {
    @Serializable
    private data class InnerInputState(
        val name: String = "",
        val minutes: Int? = null,
        val serves: Int = MealDomain.DEFAULT_SERVES,
        val ingredients: List<IngredientDraft> = listOf(IngredientDraft(id = 0)),
        val lovedBy: Set<String> = emptySet(),
        val notes: String = "",
    )

    private val inputState = MutableStateFlow(InnerInputState())
    private val savedDraft = SavedDraft(
        savedStateHandle = savedStateHandle,
        serializer = InnerInputState.serializer(),
        linkedFields = listOf(
            setOf(InnerInputState::serves, InnerInputState::ingredients),
        ),
        currentInput = { inputState.value },
    )

    // One id for every try, so a lost answer never saves the meal twice.
    private val newMealId = if (params.mealKey == null) savedDraft.newRecordId() else newId()
    private val mutableState = MutableStateFlow(
        MealFormState(
            userId = context.userId,
            redirectTo = if (savedDraft.wasSaved) RedirectTo.Saved else null,
        ),
    )
        .observeWith(viewModelScope) { state ->
            inputState.updateState(state) { input ->
                copy(
                    name = input.name,
                    minutes = input.minutes,
                    serves = input.serves,
                    ingredients = input.ingredients.toImmutableList(),
                    lovedBy = input.lovedBy.toImmutableSet(),
                    notes = input.notes,
                )
            }
        }
        .launchWith(viewModelScope) { state -> loadForm(state = state) }
    override val state = mutableState.asStateFlow()

    override fun onNameChanged(value: String) {
        logManager.debug(TAG, "📝 onNameChanged()")

        changeInput { it.copy(name = value.take(MealDomain.MAX_NAME_LENGTH)) }
    }

    override fun onMinutesChanged(value: Int?) {
        logManager.debug(TAG, "📝 onMinutesChanged()")

        changeInput { it.copy(minutes = value) }
    }

    override fun onServesChanged(value: Int) {
        logManager.debug(TAG, "📝 onServesChanged()")

        changeInput { it.copy(serves = value) }
    }

    override fun onNotesChanged(value: String) {
        logManager.debug(TAG, "📝 onNotesChanged()")

        changeInput { it.copy(notes = value.take(MealDomain.MAX_NOTES_LENGTH)) }
    }

    override fun onLovedByToggled(memberId: String) {
        logManager.debug(TAG, "📝 onLovedByToggled()")

        changeInput { input ->
            input.copy(
                lovedBy = if (memberId in input.lovedBy) input.lovedBy - memberId
                else input.lovedBy + memberId,
            )
        }
    }

    override fun onAddIngredient() {
        logManager.debug(TAG, "📝 onAddIngredient()")

        if (!state.value.canAddIngredient) return
        changeInput { input ->
            val id = (input.ingredients.maxOfOrNull { it.id } ?: 0) + 1
            input.copy(ingredients = input.ingredients + IngredientDraft(id = id))
        }
    }

    override fun onIngredientChanged(ingredient: IngredientDraft) {
        logManager.debug(TAG, "📝 onIngredientChanged()")

        val line = ingredient.copy(
            name = ingredient.name.take(IngredientDomain.MAX_NAME_LENGTH),
            amount = ingredient.amount.take(IngredientDomain.MAX_AMOUNT_LENGTH),
        )
        changeInput { input ->
            input.copy(ingredients = input.ingredients.map { if (it.id == line.id) line else it })
        }
    }

    override fun onIngredientMoved(id: Int, by: Int) {
        logManager.debug(TAG, "📝 onIngredientMoved(by($by))")

        changeInput { input ->
            val from = input.ingredients.indexOfFirst { it.id == id }
            val to = from + by
            if (from < 0 || to !in input.ingredients.indices) input
            else
                input.copy(
                    ingredients = input.ingredients
                        .toMutableList()
                        .apply { add(to, removeAt(from)) },
                )
        }
    }

    override fun onRemoveIngredient(id: Int) {
        logManager.debug(TAG, "📝 onRemoveIngredient()")

        changeInput { input ->
            input.copy(ingredients = input.ingredients.filterNot { it.id == id })
        }
    }

    override fun onSave() {
        logManager.debug(TAG, "📝 onSave()")

        val meal = state.value.meal ?: return
        if (!state.value.canSave) return
        val input = inputState.value
        mutableState.update { oldState ->
            oldState.copy(
                busy = true,
                error = null,
            )
        }
        launch {
            val changed = meal.copy(
                // The home's version of a starter meal is a new record under the same key.
                id = if (meal.isNew) newMealId else meal.id,
                name = input.name,
                minutes = input.minutes,
                serves = input.serves,
                ingredients = input.ingredients.map {
                    IngredientDomain(name = it.name, amount = it.amount)
                },
                lovedBy = input.lovedBy,
                notes = input.notes,
            )
            savedDraft.markSaving(record = changed.toInput())
            val result = saveMealUseCase(meal = changed)
            if (result is AppResult.Success) savedDraft.markSaved()
            mutableState.update { oldState ->
                when (result) {
                    is AppResult.Success ->
                        oldState.copy(
                            busy = false,
                            redirectTo = RedirectTo.Saved,
                        )
                    is AppResult.Failure ->
                        oldState.copy(
                            busy = false,
                            error = result.error.toDinnerTextResource(),
                        )
                }
            }
        }
    }

    override fun onRetry() {
        logManager.debug(TAG, "📝 onRetry()")

        if (state.value.loading || state.value.busy) return
        mutableState.update { oldState ->
            oldState.copy(
                loading = true,
                error = null,
            )
        }
        launch { loadForm(state = mutableState) }
    }

    override fun onDismissError() {
        logManager.debug(TAG, "📝 onDismissError()")

        mutableState.update { oldState ->
            oldState.copy(
                error = null,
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

    private fun changeInput(change: (input: InnerInputState) -> InnerInputState) {
        if (!state.value.busy) inputState.update(change)
    }

    private suspend fun loadForm(state: MutableStateFlow<MealFormState>) {
        val mealKey = params.mealKey
        val result = safeCall {
            delayAtLeast {
                val members = getMembersStreamUseCase(householdId = context.id).first().getOrThrow()
                val saved = if (mealKey != null || savedDraft.mayBeOnServer) {
                    getDinnerBookStreamUseCase()
                        .first()
                        .getOrThrow()
                        .meal(key = mealKey ?: newMealId)
                } else {
                    null
                }
                if (saved == null && mealKey != null) throw DinnerError.NotFound()
                (saved ?: MealDomain(id = newMealId, name = "")) to members
            }
        }
        when (result) {
            is AppResult.Success -> {
                val (meal, members) = result.value
                val isNew = mealKey == null && meal.isNew
                val draft = savedDraft.openOnce(
                    recordId = mealKey ?: newMealId,
                    isNew = isNew,
                    initial = if (isNew) InnerInputState() else meal.toInput(),
                )
                if (draft != null) inputState.value = draft.input
                state.update { oldState ->
                    oldState.copy(
                        meal = meal,
                        members = members.filter { it.active }.toImmutableList(),
                        loading = false,
                        error = null,
                        notice = if (draft == null) oldState.notice else draft.notice,
                        redirectTo = if (draft?.isSaved == true) {
                            RedirectTo.Saved
                        } else {
                            oldState.redirectTo
                        },
                    )
                }
            }
            is AppResult.Failure ->
                state.update { oldState ->
                    oldState.copy(
                        loading = false,
                        error = result.error.toDinnerTextResource(),
                    )
                }
        }
    }

    // What the server keeps: without spaces around it or empty lines, and people in a fixed order.
    private fun MealDomain.toInput(): InnerInputState =
        InnerInputState(
            name = name.trim(),
            minutes = minutes,
            serves = serves,
            ingredients = ingredients
                .filter { it.name.isNotBlank() }
                .mapIndexed { index, ingredient ->
                    IngredientDraft(
                        id = index,
                        name = ingredient.name.trim(),
                        amount = ingredient.amount.trim(),
                    )
                },
            lovedBy = lovedBy.sorted().toSet(),
            notes = notes.trim(),
        )
}
