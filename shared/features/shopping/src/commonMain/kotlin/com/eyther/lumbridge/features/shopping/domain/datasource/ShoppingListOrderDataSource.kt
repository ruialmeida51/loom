package com.eyther.lumbridge.features.shopping.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import kotlinx.coroutines.flow.StateFlow

/** The order somebody gave the shopping lists on this phone. It never leaves it. */
interface ShoppingListOrderDataSource {
    /** Ids, first to last. Those it does not name come after them. */
    fun stream(): StateFlow<List<String>>

    suspend fun save(ids: List<String>): AppResult<Unit>
}
