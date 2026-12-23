package com.eyther.lumbridge.features.savings.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain

class DeleteSavingsEntryUseCase(private val savingsDataSource: SavingsDataSource) {
    suspend operator fun invoke(entry: SavingsEntryDomain): AppResult<Unit> =
        savingsDataSource.deleteEntry(entry = entry)
}
