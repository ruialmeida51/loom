package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

class DemoDinnerDataSource(private val store: DemoHouseholdStore) : DinnerDataSource {
    override fun stream(dates: ClosedRange<LocalDate>?) = store.dinner.map { book ->
        val days = book.days.filter { dates == null || it.day in dates }
        AppResult.Success(book.copy(days = days))
    }

    override suspend fun saveMeal(meal: MealDomain) = safeCall {
        val saved = meal.copy(version = meal.version + 1, tags = emptyList())
        store.dinner.update { book ->
            book.copy(meals = book.meals.replacing(item = saved) { it.key == meal.key })
        }
    }

    override suspend fun deleteMeal(meal: MealDomain) = safeCall {
        store.dinner.update { book ->
            book.copy(meals = book.meals.filterNot { it.id == meal.id })
        }
    }

    override suspend fun plan(days: List<DinnerDayDomain>, onlyIfEmpty: Boolean) = safeCall {
        store.dinner.update { book ->
            val changed = days.filterNot { onlyIfEmpty && book.day(it.day) != null }
            val planned = changed.map { it.day }.toSet()
            val kept = book.days.filterNot { it.day in planned }
            book.copy(days = kept + changed.filter { it.kind != null })
        }
    }
}
