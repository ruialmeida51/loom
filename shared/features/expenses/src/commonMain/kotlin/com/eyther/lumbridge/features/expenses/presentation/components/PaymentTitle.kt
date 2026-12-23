package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.payment_i_paid_person
import com.eyther.lumbridge.features.expenses.generated.resources.payment_person_paid_me
import com.eyther.lumbridge.features.expenses.generated.resources.payment_person_paid_you
import com.eyther.lumbridge.features.expenses.generated.resources.payment_personal_title
import com.eyther.lumbridge.features.expenses.generated.resources.payment_you_paid_person
import org.jetbrains.compose.resources.stringResource

/** A recorded payment as the reader sees it: "Alex paid you", "You paid Sam" or "Sam paid Alex". */
@Composable
internal fun paymentTitle(
    fromName: String?,
    toName: String?,
    isUserSender: Boolean,
    isUserRecipient: Boolean,
): String {
    val former = stringResource(Res.string.former_member)
    return when {
        isUserSender -> stringResource(Res.string.payment_you_paid_person, toName ?: former)
        isUserRecipient -> stringResource(Res.string.payment_person_paid_you, fromName ?: former)
        else -> paymentBetweenOthers(fromName = fromName ?: former, toName = toName ?: former)
    }
}

/** The button that records a payment, in the reader's own voice: "Alex paid me". */
@Composable
internal fun recordPaymentText(
    fromName: String?,
    toName: String?,
    isUserSender: Boolean,
    isUserRecipient: Boolean,
): String {
    val former = stringResource(Res.string.former_member)
    return when {
        isUserSender -> stringResource(Res.string.payment_i_paid_person, toName ?: former)
        isUserRecipient -> stringResource(Res.string.payment_person_paid_me, fromName ?: former)
        else -> paymentBetweenOthers(fromName = fromName ?: former, toName = toName ?: former)
    }
}

@Composable
private fun paymentBetweenOthers(fromName: String, toName: String): String =
    stringResource(Res.string.payment_personal_title, fromName, toName)
