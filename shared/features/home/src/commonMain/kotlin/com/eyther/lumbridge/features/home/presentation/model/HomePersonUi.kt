package com.eyther.lumbridge.features.home.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class HomePersonUi(
    val memberId: String,
    val name: String,
    val avatarPath: String?,
)
