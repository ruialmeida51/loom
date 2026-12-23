package com.eyther.lumbridge.features.dinner.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** A meal's ingredients, split into what to look for and what is already on the list. */
@Immutable
data class MealNeedsUi(
    val notOnList: ImmutableList<IngredientUi> = persistentListOf(),
    val needed: ImmutableList<IngredientDomain> = persistentListOf(),
    val onList: ImmutableList<String> = persistentListOf(),
)
