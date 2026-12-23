package com.eyther.lumbridge.games.catrunner.domain.datasource

import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain

interface CatSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): CatProgressDomain?

    suspend fun save(progress: CatProgressDomain)
}
