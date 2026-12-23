package com.eyther.lumbridge.games.tidyup.domain.datasource

import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain

interface TidySaveDataSource {
    /** Null when this person has not played yet. */
    suspend fun getSave(): TidyProgressDomain?

    suspend fun save(progress: TidyProgressDomain)
}
