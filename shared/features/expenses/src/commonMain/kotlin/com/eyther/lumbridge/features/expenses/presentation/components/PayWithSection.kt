package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.pay_hint
import com.eyther.lumbridge.features.expenses.generated.resources.pay_iban
import com.eyther.lumbridge.features.expenses.generated.resources.pay_iban_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_iban_number_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_mbway
import com.eyther.lumbridge.features.expenses.generated.resources.pay_mbway_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_mbway_number_copied
import com.eyther.lumbridge.features.expenses.generated.resources.pay_paypal
import com.eyther.lumbridge.features.expenses.generated.resources.pay_paypal_amount
import com.eyther.lumbridge.features.expenses.generated.resources.pay_revolut
import com.eyther.lumbridge.features.expenses.generated.resources.pay_revolut_hint
import com.eyther.lumbridge.features.expenses.generated.resources.pay_title
import com.eyther.lumbridge.features.expenses.presentation.model.PayOptionsUi
import org.jetbrains.compose.resources.stringResource

private const val MbWayAppLink = "mbway://"

/** "+351912345678" as "+351 912 345 678", the way it is read aloud and typed. */
internal fun formatPhone(phone: String): String =
    if (phone.startsWith("+351") && phone.length == 13)
        "+351 ${phone.substring(4, 7)} ${phone.substring(7, 10)} ${phone.substring(10)}"
    else phone

/**
 * Sends the money in another app: PayPal opens with the amount filled in (or their page when there
 * is no amount), Revolut opens the profile, and MB Way, which has no link that fills anything in,
 * copies the number and opens the app. An IBAN is only copied, since banks share no link. The
 * payment form passes its own [hint] about coming back to record the payment; a profile passes null
 * for [title] and puts its own section heading above.
 */
@Composable
fun PayWithSection(
    options: PayOptionsUi,
    modifier: Modifier = Modifier,
    title: String? = stringResource(Res.string.pay_title, options.recipientName),
    hint: String? = stringResource(Res.string.pay_hint),
) {
    val uriHandler = LocalUriHandler.current
    val clipboard = LocalClipboardManager.current
    // Belongs to these details: somebody else's number or IBAN is not what was copied.
    var copied by remember(options.handles) { mutableStateOf<String?>(null) }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        title?.let { Text(it, style = MaterialTheme.typography.titleSmall) }
        GroupedSurface {
            val rows = listOfNotNull(
                options.handles.mbwayPhone?.let { phone ->
                    @Composable {
                        NavigationRow(
                            modifier = Modifier.testTag("pay_mbway"),
                            title = stringResource(Res.string.pay_mbway),
                            description = when {
                                copied != "mbway" -> formatPhone(phone)
                                options.amount != null ->
                                    stringResource(
                                        Res.string.pay_mbway_copied,
                                        options.amountLabel,
                                    )
                                else -> stringResource(Res.string.pay_mbway_number_copied)
                            },
                            glyph = Glyph.MONEY,
                            onClick = {
                                // MB Way offers no link that fills in someone and an amount, so
                                // copy the number and open the app at its home.
                                clipboard.setText(AnnotatedString(phone))
                                copied = "mbway"
                                runCatching { uriHandler.openUri(MbWayAppLink) }
                            },
                        )
                    }
                },
                options.revolutLink?.let { link ->
                    @Composable {
                        NavigationRow(
                            modifier = Modifier.testTag("pay_revolut"),
                            title = stringResource(Res.string.pay_revolut),
                            description = if (options.amount != null) {
                                stringResource(Res.string.pay_revolut_hint)
                            } else {
                                "@${options.handles.revolutUsername}"
                            },
                            glyph = Glyph.MONEY,
                            onClick = {
                                options.amount?.let {
                                    clipboard.setText(AnnotatedString(it))
                                    copied = "amount"
                                }
                                runCatching { uriHandler.openUri(link) }
                            },
                        )
                    }
                },
                options.paypalLink?.let { link ->
                    @Composable {
                        NavigationRow(
                            modifier = Modifier.testTag("pay_paypal"),
                            title = stringResource(Res.string.pay_paypal),
                            description = if (options.amount != null) {
                                stringResource(
                                    Res.string.pay_paypal_amount,
                                    options.amountLabel,
                                )
                            } else {
                                options.handles.paypalUsername
                            },
                            glyph = Glyph.MONEY,
                            onClick = { runCatching { uriHandler.openUri(link) } },
                        )
                    }
                },
                options.handles.iban?.let { iban ->
                    @Composable {
                        NavigationRow(
                            modifier = Modifier.testTag("pay_iban"),
                            title = stringResource(Res.string.pay_iban),
                            description = when {
                                copied != "iban" -> options.handles.formattedIban()
                                options.amount != null ->
                                    stringResource(
                                        Res.string.pay_iban_copied,
                                        options.amountLabel,
                                    )
                                else -> stringResource(Res.string.pay_iban_number_copied)
                            },
                            glyph = Glyph.MONEY,
                            onClick = {
                                clipboard.setText(AnnotatedString(iban))
                                copied = "iban"
                            },
                        )
                    }
                },
            )
            rows.forEachIndexed { index, row ->
                if (index > 0) LoomDivider()
                row()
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
