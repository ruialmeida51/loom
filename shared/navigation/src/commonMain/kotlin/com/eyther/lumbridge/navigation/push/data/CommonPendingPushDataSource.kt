package com.eyther.lumbridge.navigation.push.data

import com.eyther.lumbridge.navigation.push.domain.datasource.PendingPushDataSource
import com.eyther.lumbridge.navigation.push.domain.model.PushDestinationDomain
import kotlinx.coroutines.flow.StateFlow

class CommonPendingPushDataSource : PendingPushDataSource {
    override fun stream(): StateFlow<PushDestinationDomain?> = PendingPush.destination

    override fun clear() {
        PendingPush.clear()
    }
}
