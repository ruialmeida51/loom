package com.eyther.lumbridge.features.notes.data.fixtures

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.flow

/** What's new, which arrives once [answer] is completed. */
class HouseActivityFixture : HouseActivityDataSource {
    val answer = CompletableDeferred<AppResult<List<HouseActivityDomain>>>()

    override fun stream() = flow { emit(answer.await()) }
}
