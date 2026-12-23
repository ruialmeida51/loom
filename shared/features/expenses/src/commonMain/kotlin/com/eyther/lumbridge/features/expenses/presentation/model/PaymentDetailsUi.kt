package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import kotlinx.datetime.LocalDate

@Immutable
data class PaymentDetailsUi(
    val amount: String,
    val from: PaymentPersonUi,
    val to: PaymentPersonUi,
    val isUserSender: Boolean,
    val isUserRecipient: Boolean,
    val occurredOn: LocalDate,
    val accountName: String,
    val isEveryday: Boolean,
    val accountGlyph: Glyph,
)
