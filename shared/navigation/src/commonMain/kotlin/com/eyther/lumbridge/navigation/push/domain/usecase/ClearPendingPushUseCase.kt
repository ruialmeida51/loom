package com.eyther.lumbridge.navigation.push.domain.usecase

import com.eyther.lumbridge.navigation.push.domain.datasource.PendingPushDataSource

class ClearPendingPushUseCase(
    private val pendingPushDataSource: PendingPushDataSource,
) {

    operator fun invoke() {
        pendingPushDataSource.clear()
    }
}
