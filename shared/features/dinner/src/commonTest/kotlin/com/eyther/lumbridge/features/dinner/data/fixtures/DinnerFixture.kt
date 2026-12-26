package com.eyther.lumbridge.features.dinner.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate

/** @param plans What was planned, with whether days already taken were to be left alone. */
class DinnerFixture(
    meals: List<MealDomain>,
    val plans: MutableList<Pair<List<DinnerDayDomain>, Boolean>> = mutableListOf(),
) : DinnerDataSource {
    private val book = MutableStateFlow(AppResult.Success(DinnerBookDomain(meals = meals)))

    // What another person plans before this app has loaded it.
    var plannedByOthers: List<DinnerDayDomain> = emptyList()

    override fun stream(dates: ClosedRange<LocalDate>?) = book

    override suspend fun saveMeal(meal: MealDomain) = AppResult.Success(Unit)

    override suspend fun deleteMeal(meal: MealDomain) = AppResult.Success(Unit)

    override suspend fun plan(
        days: List<DinnerDayDomain>,
        onlyIfEmpty: Boolean,
    ): AppResult<Unit> {
        plans += days to onlyIfEmpty
        val known = book.value.value.let { it.copy(days = it.days + plannedByOthers) }
        val changed = days.filterNot { onlyIfEmpty && known.day(it.day) != null }
        val kept = known.days.filterNot { day -> changed.any { it.day == day.day } }
        book.value = AppResult.Success(
            known.copy(
                days = kept + changed,
            ),
        )
        return AppResult.Success(Unit)
    }
}
