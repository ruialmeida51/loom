package com.eyther.lumbridge.games.nestguard.domain.datasource

import com.eyther.lumbridge.games.nestguard.domain.model.NestSaveDomain

interface NestSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): NestSaveDomain?

    suspend fun save(save: NestSaveDomain)
}
