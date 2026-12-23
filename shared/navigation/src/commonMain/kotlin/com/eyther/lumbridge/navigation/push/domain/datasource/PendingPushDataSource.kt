package com.eyther.lumbridge.navigation.push.domain.datasource

import com.eyther.lumbridge.navigation.push.domain.model.PushDestinationDomain
import kotlinx.coroutines.flow.StateFlow

interface PendingPushDataSource {
    fun stream(): StateFlow<PushDestinationDomain?>

    fun clear()
}
