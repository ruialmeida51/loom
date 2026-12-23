package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.model.KitchenChoicesDomain
import kotlinx.coroutines.flow.Flow

class GetKitchenChoicesStreamUseCase(
    private val kitchenChoicesDataSource: KitchenChoicesDataSource,
) {
    operator fun invoke(): Flow<KitchenChoicesDomain> = kitchenChoicesDataSource.stream()
}
