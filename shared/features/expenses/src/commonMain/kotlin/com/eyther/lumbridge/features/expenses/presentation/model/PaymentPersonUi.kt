package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable

/** One side of a payment; [name] is null for someone who has left. */
@Immutable
data class PaymentPersonUi(val id: String, val name: String?, val avatarPath: String?)
