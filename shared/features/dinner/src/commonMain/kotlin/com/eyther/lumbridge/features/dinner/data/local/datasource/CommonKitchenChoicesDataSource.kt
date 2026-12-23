package com.eyther.lumbridge.features.dinner.data.local.datasource

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.model.KitchenChoicesDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/** Kept only while Loom runs: tomorrow the cupboard is another one. */
class CommonKitchenChoicesDataSource(
    private val context: HouseholdContextDomain,
) : KitchenChoicesDataSource {
    private val latest = MutableStateFlow(
        ChoicesOfDay(day = today(context.timeZone), choices = KitchenChoicesDomain()),
    )

    override fun stream(): Flow<KitchenChoicesDomain> =
        latest.map { it.on(day = today(context.timeZone)) }

    override fun setAtHome(ingredientKey: String, atHome: Boolean) {
        change { choices -> choices.withAtHome(ingredientKey = ingredientKey, atHome = atHome) }
    }

    override fun setServings(mealKey: String, servings: Int) {
        change { choices -> choices.withServings(mealKey = mealKey, servings = servings) }
    }

    private fun change(block: (choices: KitchenChoicesDomain) -> KitchenChoicesDomain) {
        val today = today(context.timeZone)
        latest.update { oldState ->
            ChoicesOfDay(day = today, choices = block(oldState.on(day = today)))
        }
    }

    private data class ChoicesOfDay(val day: LocalDate, val choices: KitchenChoicesDomain) {
        fun on(day: LocalDate): KitchenChoicesDomain =
            if (day == this.day) choices else KitchenChoicesDomain()
    }
}
