package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import androidx.compose.foundation.layout.size
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

data class MealFormState(
    val userId: String,
    val meal: MealDomain? = null,
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val name: String = "",
    val minutes: Int? = null,
    val serves: Int = MealDomain.DEFAULT_SERVES,
    val ingredients: ImmutableList<IngredientDraft> = persistentListOf(),
    val lovedBy: Set<String> = emptySet(),
    val notes: String = "",
    val loading: Boolean = true,
    val busy: Boolean = false,
    val redirectTo: MealFormScreenViewModelContract.RedirectTo? = null,
    val error: TextResource? = null,
) {
    val canSave: Boolean = meal != null && !busy && name.isNotBlank()
    val canAddIngredient: Boolean = ingredients.size < MealDomain.MAX_INGREDIENTS
}
