package com.eyther.lumbridge.features.dinner.data.local.datasource

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.features.dinner.domain.datasource.AtHomeIngredientsDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/** Kept only while Loom runs: tomorrow the cupboard is another one. */
class CommonAtHomeIngredientsDataSource(
    private val context: HouseholdContextDomain,
) : AtHomeIngredientsDataSource {
    private val ticked = MutableStateFlow<Pair<LocalDate, Set<String>>?>(null)

    override fun stream(): Flow<Set<String>> = ticked.map { tickedToday(ticked = it) }

    override fun setAtHome(ingredientKey: String, atHome: Boolean) {
        ticked.update { oldState ->
            val keys = tickedToday(ticked = oldState)
            today(context.timeZone) to if (atHome) keys + ingredientKey else keys - ingredientKey
        }
    }

    private fun tickedToday(ticked: Pair<LocalDate, Set<String>>?): Set<String> =
        if (ticked?.first == today(context.timeZone)) ticked.second else emptySet()
}
