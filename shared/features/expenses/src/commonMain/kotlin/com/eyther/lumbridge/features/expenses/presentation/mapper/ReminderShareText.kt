package com.eyther.lumbridge.features.expenses.presentation.mapper

import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_share_pay_me
import com.eyther.lumbridge.features.expenses.generated.resources.pay_iban
import com.eyther.lumbridge.features.expenses.generated.resources.pay_mbway
import com.eyther.lumbridge.features.expenses.generated.resources.pay_paypal
import com.eyther.lumbridge.features.expenses.generated.resources.pay_revolut
import com.eyther.lumbridge.features.expenses.generated.resources.reminder_share_text
import com.eyther.lumbridge.features.expenses.presentation.components.formatPhone
import org.jetbrains.compose.resources.getString

/** A friendly nudge to one person, with how to pay back when the sender has said so. */
suspend fun reminderShareText(
    name: String,
    amount: String,
    accountName: String,
    ownHandles: PaymentHandlesDomain?,
): String = buildString {
    append(getString(Res.string.reminder_share_text, name, amount, accountName))
    val ways = ownHandles?.payMeLines().orEmpty()
    if (ways.isNotEmpty()) {
        appendLine()
        appendLine()
        appendLine(getString(Res.string.balance_share_pay_me))
        append(ways.joinToString(separator = "\n"))
    }
}

/** One line for each way someone likes to be paid. */
internal suspend fun PaymentHandlesDomain.payMeLines(): List<String> = listOfNotNull(
    mbwayPhone?.let { "${getString(Res.string.pay_mbway)}: ${formatPhone(it)}" },
    revolutLink()?.let {
        "${getString(Res.string.pay_revolut)}: ${it.removePrefix("https://")}"
    },
    paypalProfileLink()?.let {
        "${getString(Res.string.pay_paypal)}: ${it.removePrefix("https://")}"
    },
    formattedIban()?.let { "${getString(Res.string.pay_iban)}: $it" },
)
