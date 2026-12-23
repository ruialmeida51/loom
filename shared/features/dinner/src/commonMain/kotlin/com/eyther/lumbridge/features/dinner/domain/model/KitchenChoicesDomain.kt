package com.eyther.lumbridge.features.dinner.domain.model

/**
 * What was chosen in the kitchen today.
 *
 * @param atHome The keys of ingredients ticked as already there.
 * @param servings How many a meal is cooked for, by the meal's key, where somebody changed it.
 */
data class KitchenChoicesDomain(
    val atHome: Set<String> = emptySet(),
    val servings: Map<String, Int> = emptyMap(),
) {
    fun withAtHome(ingredientKey: String, atHome: Boolean): KitchenChoicesDomain =
        copy(
            atHome = if (atHome) this.atHome + ingredientKey else this.atHome - ingredientKey,
        )

    fun withServings(mealKey: String, servings: Int): KitchenChoicesDomain =
        copy(
            servings = this.servings + (mealKey to servings.coerceIn(1, MealDomain.MAX_SERVES)),
        )
}
