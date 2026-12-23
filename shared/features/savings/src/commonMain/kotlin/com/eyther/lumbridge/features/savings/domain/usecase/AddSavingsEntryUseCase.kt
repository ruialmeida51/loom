package com.eyther.lumbridge.features.savings.domain.usecase

import com.eyther.lumbridge.core.domain.errors.requireDomain
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.errors.SavingsError
import com.eyther.lumbridge.features.savings.domain.model.SavingsEntryDomain

class AddSavingsEntryUseCase(private val savingsDataSource: SavingsDataSource) {
    suspend operator fun invoke(
        entry: SavingsEntryDomain,
        monthly: Boolean,
    ): AppResult<Unit> = safeCall {
        requireDomain(entry.amountMinor != 0L) { SavingsError.InvalidAmount() }
        savingsDataSource
            .addEntry(entry = entry.copy(note = entry.note.trim()), monthly = monthly)
            .getOrThrow()
    }
}
