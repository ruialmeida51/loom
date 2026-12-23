package com.eyther.lumbridge.games.shedwar.domain.datasource

import com.eyther.lumbridge.games.shedwar.domain.model.ShedRecordDomain

interface ShedSaveDataSource {
    /** Null when nobody has fought yet. */
    suspend fun load(): ShedRecordDomain?

    suspend fun save(record: ShedRecordDomain)
}
