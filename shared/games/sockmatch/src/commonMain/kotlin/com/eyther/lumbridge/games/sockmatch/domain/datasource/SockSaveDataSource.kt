package com.eyther.lumbridge.games.sockmatch.domain.datasource

import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain

interface SockSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): SockProgressDomain?

    suspend fun save(progress: SockProgressDomain)
}
