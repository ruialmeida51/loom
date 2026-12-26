package com.eyther.lumbridge.features.expenses.domain.datasource

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import kotlinx.coroutines.flow.StateFlow

/** The order somebody gave the Money accounts on this phone. It never leaves it. */
interface ExpenseAccountOrderDataSource {
    /** Ids, first to last. Those it does not name come after them. */
    fun stream(): StateFlow<List<String>>

    suspend fun save(ids: List<String>): AppResult<Unit>
}
