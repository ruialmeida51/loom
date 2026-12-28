package com.eyther.lumbridge.features.expenses.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** One list, whose items a receipt can tick. */
class ShoppingFixtureDataSource : ShoppingDataSource {
    var items: List<ShoppingItemDomain> = emptyList()
    var saveFailure: AppResult.Failure? = null
    var loadFailure: AppResult.Failure? = null
    var saveCalls = 0

    fun put(vararg names: String) {
        items = names.map { name ->
            ShoppingItemDomain(
                id = name,
                name = name,
                quantity = "",
                category = "Other",
                checked = false,
                listId = "groceries",
                version = 1,
            )
        }
    }

    fun ticked(): List<String> = items.filter { it.checked }.map { it.name }

    override fun stream(): Flow<AppResult<ShoppingSnapshotDomain>> = flow {
        emit(
            loadFailure ?: AppResult.Success(
                ShoppingSnapshotDomain(
                    lists = listOf(ShoppingListDomain(id = "groceries", name = "Groceries")),
                    items = items,
                ),
            ),
        )
    }

    override suspend fun saveGroup(
        items: List<ShoppingItemDomain>,
    ): AppResult<List<ShoppingItemDomain>> {
        saveCalls++
        saveFailure?.let { return it }
        val saved = items.associateBy { it.id }
        this.items = this.items.map { saved[it.id] ?: it }
        return AppResult.Success(items)
    }

    override suspend fun addItems(
        items: List<ShoppingItemDomain>,
    ): AppResult<List<ShoppingItemDomain>> = error("Not used")

    override suspend fun insertItemAfter(
        item: ShoppingItemDomain,
        afterId: String,
    ): AppResult<List<ShoppingItemDomain>> = error("Not used")

    override suspend fun reorderItems(
        listId: String,
        itemIds: List<String>,
    ): AppResult<List<ShoppingItemDomain>> = error("Not used")

    override suspend fun saveItem(item: ShoppingItemDomain): AppResult<ShoppingItemDomain> =
        error("Not used")

    override suspend fun saveList(list: ShoppingListDomain): AppResult<ShoppingListDomain> =
        error("Not used")

    override suspend fun removeCompletedItems(
        items: List<ShoppingItemDomain>,
    ): AppResult<List<ShoppingItemDomain>> = error("Not used")

    override suspend fun deleteList(list: ShoppingListDomain): AppResult<Unit> = error("Not used")
}
