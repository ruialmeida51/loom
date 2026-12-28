package com.eyther.lumbridge.features.expenses.presentation.mapper

import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.presentation.mapper.label
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_share_pay_me
import com.eyther.lumbridge.features.expenses.generated.resources.reminder_share_text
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

/** One line for each way someone likes to be paid, the favourite first. */
internal suspend fun PaymentHandlesDomain.payMeLines(): List<String> = options.map { option ->
    val kind = getString(option.kind.label())
    val title = if (option.name == null) kind else "${option.name} ($kind)"
    val link = option.link(amount = null, currency = "")?.removePrefix("https://")
    "$title: ${link ?: option.formatted()}"
}
