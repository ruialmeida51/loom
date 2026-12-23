package com.eyther.lumbridge.navigation.push.domain.usecase

import com.eyther.lumbridge.navigation.push.domain.datasource.PendingPushDataSource
import com.eyther.lumbridge.navigation.push.domain.model.PushDestinationDomain
import kotlinx.coroutines.flow.StateFlow

class GetPendingPushStreamUseCase(
    private val pendingPushDataSource: PendingPushDataSource,
) {

    operator fun invoke(): StateFlow<PushDestinationDomain?> = pendingPushDataSource.stream()
}
