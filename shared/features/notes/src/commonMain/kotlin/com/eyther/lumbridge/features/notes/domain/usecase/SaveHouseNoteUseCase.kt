package com.eyther.lumbridge.features.notes.domain.usecase

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.domain.wrapper.safeCall
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain

class SaveHouseNoteUseCase(private val houseNotesDataSource: HouseNotesDataSource) {
    suspend operator fun invoke(note: HouseNoteDomain): AppResult<Unit> = safeCall {
        houseNotesDataSource.save(note = note.validated()).getOrThrow()
    }
}
