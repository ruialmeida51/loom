package com.eyther.lumbridge.games.upstairs.domain.datasource

import com.eyther.lumbridge.games.upstairs.domain.model.StairsSaveDomain

interface StairsSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): StairsSaveDomain?

    suspend fun save(save: StairsSaveDomain)
}
