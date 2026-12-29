package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.OriginalAmountDomain
import com.eyther.lumbridge.features.expenses.domain.model.TravelCurrencyDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.currency_change_rate
import com.eyther.lumbridge.features.expenses.generated.resources.currency_choose_description
import com.eyther.lumbridge.features.expenses.generated.resources.currency_converted
import com.eyther.lumbridge.features.expenses.generated.resources.currency_rate
import com.eyther.lumbridge.features.expenses.generated.resources.currency_rate_label
import com.eyther.lumbridge.features.expenses.generated.resources.currency_rate_loading
import com.eyther.lumbridge.features.expenses.generated.resources.currency_rate_title
import com.eyther.lumbridge.features.expenses.generated.resources.currency_rate_today
import com.eyther.lumbridge.features.expenses.generated.resources.currency_rate_yours
import com.eyther.lumbridge.features.expenses.generated.resources.form_description
import com.eyther.lumbridge.features.expenses.generated.resources.form_description_hint
import com.eyther.lumbridge.features.expenses.generated.resources.form_save
import com.eyther.lumbridge.features.expenses.generated.resources.ui_cancel
import org.jetbrains.compose.resources.stringResource

private val TitleSize = 18.sp

/** Draft capture is independent of reference-data loading; IME Next moves into the description. */
@Composable
internal fun ExpenseCaptureFields(
    tone: LoomTone,
    amount: String,
    title: String,
    currency: String?,
    enabled: Boolean,
    onAmount: (amount: String) -> Unit,
    onTitle: (title: String) -> Unit,
    onCurrency: ((currency: String) -> Unit)? = null,
    conversion: ConversionUi? = null,
    onChangeRate: (rate: String) -> Unit = {},
    corner: (@Composable () -> Unit)? = null,
) {
    val focusManager = LocalFocusManager.current
    MoneyEntryCard(
        tone = tone,
        amount = amount,
        currency = currency,
        enabled = enabled,
        imeAction = ImeAction.Next,
        onAmount = onAmount,
        corner = corner,
        amountModifier = Modifier.testTag("expense_amount"),
        currencyAction = if (onCurrency == null || currency == null) {
            null
        } else {
            { CurrencyMenu(currency = currency, enabled = enabled, onCurrency = onCurrency) }
        },
    ) {
        CardTextField(
            modifier = Modifier.fillMaxWidth().testTag("expense_title"),
            value = title,
            label = stringResource(Res.string.form_description),
            placeholder = stringResource(Res.string.form_description_hint),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = TitleSize,
                fontWeight = FontWeight.Medium,
            ),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            onValue = onTitle,
        )
    }
    conversion?.let {
        ConversionCard(conversion = it, enabled = enabled, onChangeRate = onChangeRate)
    }
}

/** The caret after the amount: another currency for an expense paid while travelling. */
@Composable
private fun CurrencyMenu(
    currency: String,
    enabled: Boolean,
    onCurrency: (currency: String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val description = stringResource(Res.string.currency_choose_description, currency)
    Box {
        IconButton(
            modifier = Modifier
                .testTag("expense_currency")
                .semantics { contentDescription = description },
            onClick = { expanded = true },
            enabled = enabled,
        ) {
            LoomIcon(
                modifier = Modifier.size(20.dp),
                glyph = Glyph.CHEVRON_DOWN,
                decorative = true,
            )
        }
        LoomMenu(
            modifier = Modifier.heightIn(max = 360.dp),
            expanded = expanded,
            onDismiss = { expanded = false },
        ) {
            TravelCurrencyDomain.codes.forEach { code ->
                LoomMenuItem(
                    modifier = Modifier.testTag("currency_$code"),
                    text = code,
                    selected = code == currency,
                    onClick = {
                        expanded = false
                        onCurrency(code)
                    },
                )
            }
        }
    }
}

/** What a foreign amount becomes in the account, at which rate, and a way to change the rate. */
@Immutable
internal data class ConversionUi(
    val from: String,
    val to: String,
    val converted: String?,
    val rate: String?,
    val custom: Boolean,
    val loading: Boolean,
    val error: TextResource?,
)

@Composable
private fun ConversionCard(
    conversion: ConversionUi,
    enabled: Boolean,
    onChangeRate: (rate: String) -> Unit,
) {
    var editing by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxWidth().testTag("expense_conversion"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                when {
                    conversion.loading ->
                        Text(
                            stringResource(Res.string.currency_rate_loading),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    conversion.error != null && conversion.rate == null ->
                        Text(
                            conversion.error.getString(),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    else -> {
                        conversion.converted?.let {
                            Text(
                                stringResource(Res.string.currency_converted, it),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        conversion.rate?.let { rate ->
                            Text(
                                stringResource(
                                    Res.string.currency_rate,
                                    conversion.from,
                                    rate,
                                    conversion.to,
                                    stringResource(
                                        if (conversion.custom) Res.string.currency_rate_yours
                                        else Res.string.currency_rate_today,
                                    ),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.heightIn(min = 44.dp).testTag("change_rate"),
                onClick = { editing = true },
                enabled = enabled && !conversion.loading,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                    Text(
                        modifier = Modifier.padding(vertical = 12.dp),
                        text = stringResource(Res.string.currency_change_rate),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
    if (editing) RateDialog(conversion = conversion, onDismiss = { editing = false }, onSave = {
        onChangeRate(it)
        editing = false
    })
}

@Composable
private fun RateDialog(
    conversion: ConversionUi,
    onDismiss: () -> Unit,
    onSave: (rate: String) -> Unit,
) {
    var text by remember { mutableStateOf(conversion.rate.orEmpty()) }
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.currency_rate_title)) },
        text = {
            LabelledTextField(
                modifier = Modifier.testTag("rate_field"),
                value = text,
                onValueChange = { text = it },
                label = stringResource(
                    Res.string.currency_rate_label,
                    conversion.from,
                    conversion.to,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        },
        confirmButton = {
            DialogActions(
                confirmText = stringResource(Res.string.form_save),
                dismissText = stringResource(Res.string.ui_cancel),
                confirmEnabled = OriginalAmountDomain.normalizeRate(text) != null,
                confirmModifier = Modifier.testTag("confirm_rate"),
                onConfirm = { onSave(text) },
                onDismiss = onDismiss,
            )
        },
    )
}
