package com.eyther.lumbridge.features.receipts.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.mapToResult
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemMatchingDomain
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import kotlinx.coroutines.flow.first

/** Finds what a receipt holds from the household's shopping lists as they are right now. */
class FindBoughtItemsUseCase(private val getShoppingStreamUseCase: GetShoppingStreamUseCase) {
    suspend operator fun invoke(rows: List<String>): AppResult<List<BoughtItemDomain>> =
        if (rows.isEmpty()) AppResult.Success(emptyList())
        else
            getShoppingStreamUseCase().first().mapToResult { shopping ->
                BoughtItemMatchingDomain.find(shopping = shopping, rows = rows)
            }
}
