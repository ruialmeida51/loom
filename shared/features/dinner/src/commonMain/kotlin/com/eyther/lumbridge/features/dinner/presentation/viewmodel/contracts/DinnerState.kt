package com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain
import com.eyther.lumbridge.features.dinner.domain.model.KitchenDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.model.merged
import com.eyther.lumbridge.features.dinner.presentation.mapper.daysFrom
import com.eyther.lumbridge.features.dinner.presentation.mapper.toNeeds
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerActionUi
import com.eyther.lumbridge.features.dinner.presentation.model.DinnerPeriodUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

/**
 * @param period Which days the page is about.
 * @param weeksMoved How far the page went from the days it opened on, back or ahead.
 */
data class DinnerState(
    val userId: String,
    val today: LocalDate,
    val period: DinnerPeriodUi = DinnerPeriodUi.NEXT,
    val book: DinnerBookDomain = DinnerBookDomain(),
    val members: ImmutableList<MemberDomain> = persistentListOf(),
    val kitchen: KitchenDomain = KitchenDomain(),
    val weeksMoved: Int = 0,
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

    // Everything the page plans for: tonight has a card, the rest are rows.
    private val dates: List<LocalDate> = period.daysFrom(today = today, weeksMoved = weeksMoved)
    val days: ImmutableList<LocalDate> = dates.filter { it != today }.toImmutableList()
    val emptyDays: ImmutableList<LocalDate> = dates
        .filter { it >= today && book.day(it) == null }
        .toImmutableList()

    // What the dinners on show still need, each thing once. A mere proposal needs nothing.
    val needs: ImmutableList<IngredientDomain> = dates
        .filter { it >= today }
        .mapNotNull { day -> book.day(day) }
        .mapNotNull { planned -> book.mealOn(day = planned) }
        .flatMap { kitchen.toNeeds(meal = it) }
        .merged()
        .toImmutableList()

    // Each page stops where the next one begins.
    val canGoBack: Boolean = period == DinnerPeriodUi.EARLIER || weeksMoved > 0
    val canGoAhead: Boolean = period == DinnerPeriodUi.LATER || weeksMoved < 0

    private fun suggestion(): MealDomain? {
        val meals = book.suggestions(today = today)
        return meals.getOrNull(shuffles % maxOf(meals.size, 1))
    }
}
