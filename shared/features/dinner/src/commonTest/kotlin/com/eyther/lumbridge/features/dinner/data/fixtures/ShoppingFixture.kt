package com.eyther.lumbridge.features.dinner.data.fixtures

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import kotlinx.coroutines.flow.MutableStateFlow

/** Two lists whose new items only show once [snapshot] has them, as with a slow reload. */
class ShoppingFixture : ShoppingDataSource {
    val added = mutableListOf<List<ShoppingItemDomain>>()
    var offline = false
    val snapshot = MutableStateFlow(
        AppResult.Success(
            ShoppingSnapshotDomain(
                lists = listOf(
                    ShoppingListDomain(id = "groceries", name = "Groceries"),
                    ShoppingListDomain(id = "market", name = "Market"),
                ),
            ),
        ),
    )

    override fun stream() = snapshot

    override suspend fun addItems(
        items: List<ShoppingItemDomain>,
    ): AppResult<List<ShoppingItemDomain>> {
        added += items
        return if (offline) AppResult.Failure(CommonError.NoConnection())
        else AppResult.Success(items)
    }

    override suspend fun insertItemAfter(
        item: ShoppingItemDomain,
        afterId: String,
    ): AppResult<List<ShoppingItemDomain>> = unused()

    override suspend fun reorderItems(
        listId: String,
        itemIds: List<String>,
    ): AppResult<List<ShoppingItemDomain>> = unused()

    override suspend fun saveItem(item: ShoppingItemDomain): AppResult<ShoppingItemDomain> =
        unused()

    override suspend fun saveGroup(
        items: List<ShoppingItemDomain>,
    ): AppResult<List<ShoppingItemDomain>> = unused()

    override suspend fun saveList(list: ShoppingListDomain): AppResult<ShoppingListDomain> =
        unused()

    override suspend fun removeCompletedItems(
        items: List<ShoppingItemDomain>,
    ): AppResult<List<ShoppingItemDomain>> = unused()

    override suspend fun deleteList(list: ShoppingListDomain): AppResult<Unit> = unused()

    private fun unused(): Nothing = error("Dinner only adds to a list.")
}
