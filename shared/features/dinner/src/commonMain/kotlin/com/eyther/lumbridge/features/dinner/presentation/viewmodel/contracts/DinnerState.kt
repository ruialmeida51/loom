package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.merged
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_cancel
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_delete
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_delete_message
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_delete_title
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_restore
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_restore_message
import com.eyther.lumbridge.features.dinner.generated.resources.dinner_restore_title
import com.eyther.lumbridge.features.dinner.presentation.mapper.daysOfWeek
import com.eyther.lumbridge.features.dinner.presentation.mapper.startOfWeek
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPlanUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientStatusUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientUi
import com.eyther.lumbridge.features.dinner.presentation.model.MealNeedsUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

data class DinnerState(
    val userId: String,
    val today: LocalDate,
    val book: DinnerBookDomain = DinnerBookDomain(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val shopping: ShoppingSnapshotDomain = ShoppingSnapshotDomain(),
    val preferredListId: String = "",
    // Added a moment ago, until the list itself says so.
    val justAdded: ImmutableSet<String> = persistentSetOf(),
    val weekStart: LocalDate = today.startOfWeek(),
    val shuffles: Int = 0,
    val atHome: ImmutableSet<String> = persistentSetOf(),
    val servings: ImmutableMap<String, Int> = persistentMapOf(),
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val acting: DinnerActionUi? = null,
    val plan: DinnerPlanUi? = null,
    val deleting: MealDomain? = null,
    val deletedKey: String? = null,
    val loadError: TextResource? = null,
    val actionError: TextResource? = null,
    val planError: TextResource? = null,
    val deleteError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val busy: Boolean = acting != null
    val people: ImmutableList<MemberDomain> = members.filter { it.active }.toImmutableList()
    val list: ShoppingListDomain? = shopping
        .resolveActiveListId(preferredId = preferredListId)
        .let { id -> shopping.activeLists.firstOrNull { it.id == id } }
    val tonight: DinnerDayDomain? = book.day(today)

    // What tonight's card shows: the plan, or a proposal to take or shuffle away.
    val tonightMeal: MealDomain? = if (tonight == null) suggestion()
    else book.mealOn(day = tonight)
    val week: ImmutableList<LocalDate> = weekStart.daysOfWeek().toImmutableList()
    val tonightNeeds: MealNeedsUi = tonightMeal?.let { needsUi(meal = it) } ?: MealNeedsUi()
    val emptyDays: ImmutableList<LocalDate> = week
        .filter { it >= today && book.day(it) == null }
        .toImmutableList()

    // What this week's dinners still need, each thing once.
    val weekNeeds: ImmutableList<IngredientDomain> = plannedMeals()
        .flatMap { needs(meal = it) }
        .merged()
        .toImmutableList()
    val deleteConfirmation: DestructiveConfirmationUi? = deleting?.let { meal ->
        val restores = meal.starterKey != null
        DestructiveConfirmationUi(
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

    private fun plannedMeals(): List<MealDomain> =
        week
            .filter { it >= today }
            .mapNotNull { day -> book.day(day) }
            .mapNotNull { planned -> book.mealOn(day = planned) }

    private fun suggestion(): MealDomain? {
        val meals = book.suggestions(today = today)
        return meals.getOrNull(shuffles % maxOf(meals.size, 1))
    }

    fun servingsFor(meal: MealDomain): Int =
        servings[meal.key] ?: if (people.isEmpty()) meal.serves else people.size

    fun ingredients(meal: MealDomain): ImmutableList<IngredientUi> =
        meal.ingredients
            .map { ingredient ->
                IngredientUi(
                    ingredient = ingredient.scaled(
                        from = meal.serves,
                        to = servingsFor(meal = meal),
                    ),
                    status = when {
                        isOnList(ingredient = ingredient) -> IngredientStatusUi.ON_LIST
                        ingredient.key in atHome -> IngredientStatusUi.AT_HOME
                        else -> IngredientStatusUi.NEEDED
                    },
                )
            }
            .toImmutableList()

    fun needs(meal: MealDomain): ImmutableList<IngredientDomain> =
        ingredients(meal = meal)
            .filter { it.status == IngredientStatusUi.NEEDED }
            .map { it.ingredient }
            .merged()
            .toImmutableList()

    private fun needsUi(meal: MealDomain): MealNeedsUi {
        val (onList, notOnList) =
            ingredients(meal = meal).partition { it.status == IngredientStatusUi.ON_LIST }
        return MealNeedsUi(
            notOnList = notOnList.toImmutableList(),
            needed = needs(meal = meal),
            onList = onList.map { it.ingredient.name }.toImmutableList(),
        )
    }

    /** The next morning, "tonight" is another day, and the week may be another week. */
    fun movedToToday(today: LocalDate): DinnerState {
        val showsThisWeek = weekStart == this.today.startOfWeek()
        return copy(
            today = today,
            weekStart = if (showsThisWeek) today.startOfWeek() else weekStart,
        )
    }

    private fun isOnList(ingredient: IngredientDomain): Boolean =
        list != null && (
            ingredient.key in justAdded ||
                shopping.containsUncheckedItem(listId = list.id, name = ingredient.name.trim())
        )
}
