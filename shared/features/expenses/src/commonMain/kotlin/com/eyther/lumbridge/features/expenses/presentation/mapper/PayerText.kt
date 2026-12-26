package com.eyther.lumbridge.features.expenses.presentation.mapper

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.bill_monthly_pays
import com.eyther.lumbridge.features.expenses.generated.resources.bill_monthly_you_pay
import com.eyther.lumbridge.features.expenses.generated.resources.former_member
import com.eyther.lumbridge.features.expenses.generated.resources.payer_paid
import com.eyther.lumbridge.features.expenses.generated.resources.payer_paid_amount
import com.eyther.lumbridge.features.expenses.generated.resources.payer_pays
import com.eyther.lumbridge.features.expenses.generated.resources.payer_you_paid
import com.eyther.lumbridge.features.expenses.generated.resources.payer_you_paid_amount
import com.eyther.lumbridge.features.expenses.generated.resources.payer_you_pay
import org.jetbrains.compose.resources.stringResource

/** Who paid an expense: "You paid" or "Alex paid". */
@Composable
internal fun paidText(name: String?, isYou: Boolean): String =
    if (isYou) {
        stringResource(Res.string.payer_you_paid)
    } else {
        stringResource(Res.string.payer_paid, name ?: stringResource(Res.string.former_member))
    }

/** Who paid an expense and its whole price: "You paid €15.00" or "Alex paid €39.90". */
@Composable
internal fun paidAmountText(name: String?, isYou: Boolean, amount: String): String =
    if (isYou) {
        stringResource(Res.string.payer_you_paid_amount, amount)
    } else {
        stringResource(
            Res.string.payer_paid_amount,
            name ?: stringResource(Res.string.former_member),
            amount,
        )
    }

/** Who pays a regular bill: "You pay" or "Alex pays". */
@Composable
internal fun paysText(name: String?, isYou: Boolean): String =
    if (isYou) {
        stringResource(Res.string.payer_you_pay)
    } else {
        stringResource(Res.string.payer_pays, name ?: stringResource(Res.string.former_member))
    }

/** Who pays it and how often: "Every month, you pay" or "Every month, Alex pays". */
@Composable
internal fun monthlyPayerText(name: String?, isYou: Boolean): String =
    if (isYou) {
        stringResource(Res.string.bill_monthly_you_pay)
    } else {
        stringResource(
            Res.string.bill_monthly_pays,
            name ?: stringResource(Res.string.former_member),
        )
    }
