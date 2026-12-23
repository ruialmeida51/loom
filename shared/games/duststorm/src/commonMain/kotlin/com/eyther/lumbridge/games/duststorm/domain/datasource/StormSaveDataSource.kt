package com.eyther.lumbridge.games.duststorm.domain.datasource

import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain

interface StormSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): StormSaveDomain?

    suspend fun save(save: StormSaveDomain)
}
