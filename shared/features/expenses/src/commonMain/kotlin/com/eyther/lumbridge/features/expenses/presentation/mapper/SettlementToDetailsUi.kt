package com.eyther.lumbridge.features.expenses.presentation.mapper

import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.features.expenses.presentation.mapper.glyph
import com.eyther.lumbridge.features.expenses.presentation.model.PaymentDetailsUi
import com.eyther.lumbridge.features.expenses.presentation.model.PaymentPersonUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain

fun SettlementDomain.toDetailsUi(
    account: ExpenseAccountDomain,
    members: List<MemberDomain>,
    userId: String,
): PaymentDetailsUi =
    PaymentDetailsUi(
        amount = MoneyDomain(minorUnits = amountMinor, currency = account.currency).formatted(),
        from = members.toPaymentPerson(id = from),
        to = members.toPaymentPerson(id = to),
        isUserSender = from == userId,
        isUserRecipient = to == userId,
        occurredOn = occurredOn,
        accountName = account.name,
        isEveryday = account.isDefault,
        accountGlyph = account.glyph(),
    )

internal fun List<MemberDomain>.toPaymentPerson(id: String): PaymentPersonUi {
    val member = firstOrNull { it.id == id }
    return PaymentPersonUi(id = id, name = member?.name, avatarPath = member?.avatarPath)
}
