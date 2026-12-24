package com.eyther.lumbridge.games.nestguard.domain.datasource

import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain

interface NestSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): NestProgressDomain?

    suspend fun save(progress: NestProgressDomain)
}
