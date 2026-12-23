package com.eyther.lumbridge.features.dinner.presentation.model

import com.eyther.lumbridge.features.dinner.domain.model.IngredientDomain

data class IngredientUi(val ingredient: IngredientDomain, val status: IngredientStatusUi)
