package com.eyther.lumbridge.features.dinner.domain.datasource

import kotlinx.coroutines.flow.Flow

/** What was ticked as already in the kitchen. Every page of Dinner agrees on it for the day. */
interface AtHomeIngredientsDataSource {
    /** The keys of the ingredients. */
    fun stream(): Flow<Set<String>>

    fun setAtHome(ingredientKey: String, atHome: Boolean)
}
