package com.eyther.lumbridge.features.expenses.presentation.model

import androidx.compose.runtime.Immutable
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitMethodDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate

/**
 * @param originalAmount "Paid £48.00 · 1 GBP = 1.1546 EUR" for an expense paid in another currency.
 */
@Immutable
data class ExpenseDetailsUi(
    val title: String,
    val amount: String,
    val category: ExpenseCategoryDomain,
    val occurredOn: LocalDate,
    val payerId: String,
    val payerName: String?,
    val payerAvatarPath: String?,
    val isPayerCurrentUser: Boolean,
    val accountGlyph: Glyph,
    val accountName: String,
    val isEveryday: Boolean,
    val recurring: Boolean,
    val splitMethod: ExpenseSplitMethodDomain,
    val ownShare: String?,
    val shares: ImmutableList<ExpenseShareUi>,
    val originalAmount: String? = null,
    val originalRate: String? = null,
)
