package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.KitchenDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.merged
import com.eyther.lumbridge.features.dinner.presentation.mapper.daysOfWeek
import com.eyther.lumbridge.features.dinner.presentation.mapper.startOfWeek
import com.eyther.lumbridge.features.dinner.presentation.mapper.toIngredients
import com.eyther.lumbridge.features.dinner.presentation.mapper.toNeeds
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.IngredientStatusUi
import com.eyther.lumbridge.features.dinner.presentation.model.MealNeedsUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

data class DinnerState(
    val userId: String,
    val today: LocalDate,
    val book: DinnerBookDomain = DinnerBookDomain(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val kitchen: KitchenDomain = KitchenDomain(),
    val weekStart: LocalDate = today.startOfWeek(),
    val shuffles: Int = 0,
    val loading: Boolean = true,
    val refreshing: Boolean = false,
    val acting: DinnerActionUi? = null,
    val loadError: TextResource? = null,
    val actionError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val busy: Boolean = acting != null
    val people: ImmutableList<MemberDomain> = members.filter { it.active }.toImmutableList()
    val list: ShoppingListDomain? = kitchen.list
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

    private fun plannedMeals(): List<MealDomain> =
        week
            .filter { it >= today }
            .mapNotNull { day -> book.day(day) }
            .mapNotNull { planned -> book.mealOn(day = planned) }

    private fun suggestion(): MealDomain? {
        val meals = book.suggestions(today = today)
        return meals.getOrNull(shuffles % maxOf(meals.size, 1))
    }

    private fun servingsFor(meal: MealDomain): Int =
        if (people.isEmpty()) meal.serves else people.size

    private fun needs(meal: MealDomain): ImmutableList<IngredientDomain> =
        kitchen.toNeeds(meal = meal, servings = servingsFor(meal = meal))

    private fun needsUi(meal: MealDomain): MealNeedsUi {
        val (onList, notOnList) =
            kitchen
                .toIngredients(meal = meal, servings = servingsFor(meal = meal))
                .partition { it.status == IngredientStatusUi.ON_LIST }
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
}
