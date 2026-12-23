package com.eyther.lumbridge.features.dinner.data.local.model

import com.eyther.lumbridge.features.dinner.domain.model.MealTagDomain
import org.jetbrains.compose.resources.StringArrayResource

/** @param text The name, the notes, then every ingredient as "name|amount". */
internal data class StarterMeal(
    val key: String,
    val minutes: Int,
    val text: StringArrayResource,
    val tags: List<MealTagDomain> = emptyList(),
)
