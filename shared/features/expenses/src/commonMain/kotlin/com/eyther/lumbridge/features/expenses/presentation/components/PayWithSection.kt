package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.presentation.mapper.details
import com.eyther.lumbridge.features.account.presentation.mapper.glyph
import com.eyther.lumbridge.features.account.presentation.mapper.label
import com.eyther.lumbridge.features.account.presentation.mapper.title
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.pay_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_copy
import com.eyther.lumbridge.features.expenses.generated.resources.pay_copy_iban
import com.eyther.lumbridge.features.expenses.generated.resources.pay_copy_number
import com.eyther.lumbridge.features.expenses.generated.resources.pay_hint
import com.eyther.lumbridge.features.expenses.generated.resources.pay_iban_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_iban_number_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_mbway_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_mbway_number_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_open
import com.eyther.lumbridge.features.expenses.generated.resources.pay_other_ways
import com.eyther.lumbridge.features.expenses.generated.resources.pay_paypal_amount
import com.eyther.lumbridge.features.expenses.generated.resources.pay_revolut_hint
import com.eyther.lumbridge.features.expenses.generated.resources.pay_title
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
import org.jetbrains.compose.resources.stringResource

private const val MbWayAppLink = "mbway://"

/**
 * Sends the money in another app. Their favourite way comes first with a button of its own, and
 * the others are listed below. PayPal opens with the amount filled in, Revolut opens the
 * profile, and MB Way, which has no link that fills anything in, copies the number and opens the
 * app. An IBAN and free text are only copied. The payment form passes its own [hint] about coming
 * back to record the payment; a profile passes null for [title] and puts its own heading above.
 * [isMainAction] fills the favourite's button, for a page with no Save of its own.
 */
@Composable
fun PayWithSection(
    options: PayOptionsUi,
    modifier: Modifier = Modifier,
    title: String? = stringResource(Res.string.pay_title, options.recipientName),
    hint: String? = stringResource(Res.string.pay_hint),
    isMainAction: Boolean = false,
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    // Belongs to these details: somebody else's number or IBAN is not what was copied.
    var copiedId by remember(options.handles) { mutableStateOf<String?>(null) }
    val pay: (option: PaymentOptionDomain) -> Unit = { option ->
        val copied = option.textToCopy(amount = options.amount)
        copied?.let {
            clipboard.setText(AnnotatedString(it))
            copiedId = option.id
        }
        option.appToOpen(options = options)?.let { runCatching { uriHandler.openUri(it) } }
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        title?.let { GroupHeading(text = it) }
        options.favourite?.let { option ->
            GroupedSurface {
                PayRow(
                    option = option,
                    options = options,
                    copied = copiedId == option.id,
                    onClick = { pay(option) },
                )
            }
            FavouriteButton(
                text = option.actionLabel(),
                isMainAction = isMainAction,
                onClick = { pay(option) },
            )
        }
        if (options.others.isNotEmpty()) {
            TitledGroup(
                modifier = Modifier.padding(top = LoomSpacing.content),
                title = stringResource(Res.string.pay_other_ways),
            ) {
                GroupedSurface {
                    options.others.forEachIndexed { index, option ->
                        if (index > 0) LoomDivider()
                        PayRow(
                            option = option,
                            options = options,
                            copied = copiedId == option.id,
                            onClick = { pay(option) },
                        )
                    }
                }
            }
        }
        hint?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FavouriteButton(text: String, isMainAction: Boolean, onClick: () -> Unit) {
    val modifier = Modifier.fillMaxWidth().testTag("pay_favourite")
    if (isMainAction) LoomButton(modifier = modifier, text = text, onClick = onClick)
    else LoomSecondaryButton(modifier = modifier, text = text, onClick = onClick)
}

@Composable
private fun PayRow(
    option: PaymentOptionDomain,
    options: PayOptionsUi,
    copied: Boolean,
    onClick: () -> Unit,
) {
    NavigationRow(
        modifier = Modifier.testTag("pay_${option.id}"),
        title = option.title(),
        description = option.tapHint(amount = options.amountLabel, copied = copied)
            ?: option.details(),
        glyph = option.kind.glyph(),
        onClick = onClick,
    )
}

/**
 * What a tap did or will do, in place of the details. Null while those say more. Before a tap it
 * keeps the username, which tells two of a kind apart.
 */
@Composable
private fun PaymentOptionDomain.tapHint(amount: String?, copied: Boolean): String? =
    when (kind) {
        PaymentOptionKindDomain.MB_WAY ->
            when {
                !copied -> null
                amount != null -> stringResource(Res.string.pay_mbway_copied, amount)
                else -> stringResource(Res.string.pay_mbway_number_copied)
            }
        PaymentOptionKindDomain.IBAN ->
            when {
                !copied -> null
                amount != null -> stringResource(Res.string.pay_iban_copied, amount)
                else -> stringResource(Res.string.pay_iban_number_copied)
            }
        PaymentOptionKindDomain.REVOLUT ->
            amount?.let { "${formatted()} · ${stringResource(Res.string.pay_revolut_hint)}" }
        PaymentOptionKindDomain.PAYPAL ->
            amount?.let { "${formatted()} · ${stringResource(Res.string.pay_paypal_amount, it)}" }
        PaymentOptionKindDomain.OTHER ->
            if (copied) stringResource(Res.string.pay_copied) else null
    }

@Composable
private fun PaymentOptionDomain.actionLabel(): String =
    when (kind) {
        PaymentOptionKindDomain.MB_WAY -> stringResource(Res.string.pay_copy_number)
        PaymentOptionKindDomain.IBAN -> stringResource(Res.string.pay_copy_iban)
        PaymentOptionKindDomain.REVOLUT,
        PaymentOptionKindDomain.PAYPAL,
        -> stringResource(Res.string.pay_open, stringResource(kind.label()))
        PaymentOptionKindDomain.OTHER -> stringResource(Res.string.pay_copy)
    }

/** Revolut fills nothing in, so the amount is what helps there. */
private fun PaymentOptionDomain.textToCopy(amount: String?): String? =
    when (kind) {
        PaymentOptionKindDomain.MB_WAY,
        PaymentOptionKindDomain.IBAN,
        PaymentOptionKindDomain.OTHER,
        -> value
        PaymentOptionKindDomain.REVOLUT -> amount
        PaymentOptionKindDomain.PAYPAL -> null
    }

private fun PaymentOptionDomain.appToOpen(options: PayOptionsUi): String? =
    if (kind == PaymentOptionKindDomain.MB_WAY) MbWayAppLink else options.link(option = this)
