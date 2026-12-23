package com.eyther.lumbridge.games.buttonbox.domain.datasource

import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain

interface BoxSaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): BoxSaveDomain?

    suspend fun save(save: BoxSaveDomain)
}
