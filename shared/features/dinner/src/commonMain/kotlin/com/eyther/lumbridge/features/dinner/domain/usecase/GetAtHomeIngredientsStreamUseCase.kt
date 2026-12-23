package com.eyther.lumbridge.features.dinner.domain.usecase

import com.eyther.lumbridge.features.dinner.domain.datasource.AtHomeIngredientsDataSource
import kotlinx.coroutines.flow.Flow

class GetAtHomeIngredientsStreamUseCase(
    private val atHomeIngredientsDataSource: AtHomeIngredientsDataSource,
) {
    operator fun invoke(): Flow<Set<String>> = atHomeIngredientsDataSource.stream()
}
