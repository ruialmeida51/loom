package com.eyther.lumbridge.features.shopping.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import kotlinx.coroutines.flow.first

/**
 * Puts several items in the basket, all or none. It starts from the lists as they are now: what
 * somebody else ticked or removed meanwhile is left alone, so trying again is safe.
 */
class TickShoppingItemsUseCase(private val shoppingDataSource: ShoppingDataSource) {
    suspend operator fun invoke(itemIds: Set<String>): AppResult<Unit> = safeCall {
        if (itemIds.isEmpty()) return@safeCall
        val before = shoppingDataSource.stream().first().getOrThrow()
        val changes = before.activeItems
            .filter { it.id in itemIds && !it.checked }
            .fold(emptyMap<String, ShoppingItemDomain>()) { changed, item ->
                // The last thing under a heading ticks the heading too.
                val current = before.copy(items = before.items.map { changed[it.id] ?: it })
                changed + current
                    .changeGroup(item = item.copy(checked = true))
                    .associateBy { it.id }
            }
        if (changes.isNotEmpty())
            shoppingDataSource.saveGroup(items = changes.values.toList()).getOrThrow()
    }
}
