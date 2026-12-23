package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.KitchenDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cancel
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_delete
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_delete_message
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_delete_title
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_restore
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_restore_message
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_restore_title
import com.eyther.lumbridge.features.dinner.presentation.mapper.toIngredients
import com.eyther.lumbridge.features.dinner.presentation.mapper.toNeeds
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

/** @param servingsInput What was chosen here, or null while it follows how many live here. */
data class MealState(
    val userId: String,
    val today: LocalDate,
    val meal: MealDomain? = null,
    val book: DinnerBookDomain = DinnerBookDomain(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val kitchen: KitchenDomain = KitchenDomain(),
    val servingsInput: Int? = null,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val acting: DinnerActionUi? = null,
    val deleting: MealDomain? = null,
    val deleted: Boolean = false,
    val loadError: TextResource? = null,
    val actionError: TextResource? = null,
    val deleteError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val busy: Boolean = acting != null
    val people: ImmutableList<MemberDomain> = members.filter { it.active }.toImmutableList()
    val list: ShoppingListDomain? = kitchen.list
    val servings: Int = servingsInput ?: usualServings()
    val ingredients: ImmutableList<IngredientUi> = meal
        ?.let { kitchen.toIngredients(meal = it, servings = servings) }
        ?: persistentListOf()
    val needed: ImmutableList<IngredientDomain> = meal
        ?.let { kitchen.toNeeds(meal = it, servings = servings) }
        ?: persistentListOf()
    val cooked: ImmutableList<DinnerDayDomain> = meal
        ?.let { book.cookedOn(meal = it, today = today) }
        .orEmpty()
        .toImmutableList()
    val deleteConfirmation: DestructiveConfirmationUi? = deleting?.let { confirmation(meal = it) }

    private fun confirmation(meal: MealDomain): DestructiveConfirmationUi {
        val restores = meal.starterKey != null
        return DestructiveConfirmationUi(
            title = TextResource.Resource(
                if (restores) Res.string.dinner_restore_title else Res.string.dinner_delete_title,
            ),
            message = TextResource.Resource(
                if (restores) Res.string.dinner_restore_message
                else Res.string.dinner_delete_message,
                args = listOf(meal.name),
            ),
            confirmText = TextResource.Resource(
                if (restores) Res.string.dinner_restore else Res.string.dinner_delete,
            ),
            cancelText = TextResource.Resource(Res.string.dinner_cancel),
        )
    }

    private fun usualServings(): Int =
        when {
            people.isNotEmpty() -> people.size
            meal != null -> meal.serves
            else -> 1
        }
}
