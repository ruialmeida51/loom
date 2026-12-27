package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.draft.IngredientDraft
import kotlinx.coroutines.flow.StateFlow

abstract class MealFormScreenViewModelContract : LoomViewModel() {
    sealed interface RedirectTo {
        @Stable data object Saved : RedirectTo
    }

    /** @param mealKey Null for a new meal. */
    data class Params(val mealKey: String?)

    abstract val state: StateFlow<MealFormState>

    abstract fun onNameChanged(value: String)

    abstract fun onMinutesChanged(value: Int?)

    abstract fun onServesChanged(value: Int)

    abstract fun onNotesChanged(value: String)

    abstract fun onLovedByToggled(memberId: String)

    abstract fun onAddIngredient()

    abstract fun onIngredientChanged(ingredient: IngredientDraft)

    abstract fun onIngredientsReordered(ids: List<Int>)

    abstract fun onRemoveIngredient(id: Int)

    abstract fun onSave()

    abstract fun onRetry()

    abstract fun onDismissError()

    abstract fun onNavigationHandled()
}
