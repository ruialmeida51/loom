package com.eyther.lumbridge.features.dinner.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingSelectionDataSource
import kotlinx.coroutines.flow.MutableStateFlow

class ShoppingSelectionFixture(listId: String) : ShoppingSelectionDataSource {
    private val selected = MutableStateFlow<String?>(listId)

    override fun stream() = selected

    override suspend fun selectList(id: String) = AppResult.Success(Unit)
}
