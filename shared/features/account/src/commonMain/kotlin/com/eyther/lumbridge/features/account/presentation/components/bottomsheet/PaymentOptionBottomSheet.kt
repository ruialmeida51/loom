package com.eyther.lumbridge.features.account.presentation.components.bottomsheet

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.payment_details_iban
import com.eyther.lumbridge.features.account.generated.resources.payment_details_iban_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_mbway
import com.eyther.lumbridge.features.account.generated.resources.payment_details_mbway_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_other
import com.eyther.lumbridge.features.account.generated.resources.payment_details_other_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_paypal
import com.eyther.lumbridge.features.account.generated.resources.payment_details_paypal_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_revolut
import com.eyther.lumbridge.features.account.generated.resources.payment_details_revolut_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_option_edit
import com.eyther.lumbridge.features.account.generated.resources.payment_option_kind
import com.eyther.lumbridge.features.account.generated.resources.payment_option_name
import com.eyther.lumbridge.features.account.generated.resources.payment_option_name_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_option_new
import com.eyther.lumbridge.features.account.presentation.mapper.glyph
import com.eyther.lumbridge.features.account.presentation.mapper.label
import org.jetbrains.compose.resources.stringResource

private const val MAX_VISIBLE_LINES = 4

/** One way to be paid back, new or being changed. */
@Composable
fun PaymentOptionBottomSheet(
    option: PaymentOptionDomain,
    isNew: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    onKind: (kind: PaymentOptionKindDomain) -> Unit,
    onValue: (value: String) -> Unit,
    onName: (value: String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
    menu: (@Composable () -> Unit)?,
) {
    FormBottomSheet(
        title = stringResource(
            if (isNew) Res.string.payment_option_new else Res.string.payment_option_edit,
        ),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = canSave,
        busy = busy,
        menu = menu,
        actionModifier = Modifier.testTag("save_payment_option"),
    ) {
        GroupedSurface {
            ChoiceRow(
                title = stringResource(Res.string.payment_option_kind),
                tag = "payment_option_kind",
                glyph = option.kind.glyph(),
                choices = PaymentOptionKindDomain.entries,
                selected = option.kind,
                label = { kind -> stringResource(kind.label()) },
                enabled = !busy,
                onSelected = onKind,
            )
        }
        ValueField(option = option, enabled = !busy, onValue = onValue)
        LabelledTextField(
            modifier = Modifier.testTag("payment_option_name"),
            label = stringResource(Res.string.payment_option_name),
            supportingText = stringResource(Res.string.payment_option_name_hint),
            value = option.name.orEmpty(),
            enabled = !busy,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onValueChange = onName,
        )
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

@Composable
private fun ValueField(
    option: PaymentOptionDomain,
    enabled: Boolean,
    onValue: (value: String) -> Unit,
) {
    val (label, hint) = when (option.kind) {
        PaymentOptionKindDomain.MB_WAY ->
            Res.string.payment_details_mbway to Res.string.payment_details_mbway_hint
        PaymentOptionKindDomain.IBAN ->
            Res.string.payment_details_iban to Res.string.payment_details_iban_hint
        PaymentOptionKindDomain.REVOLUT ->
            Res.string.payment_details_revolut to Res.string.payment_details_revolut_hint
        PaymentOptionKindDomain.PAYPAL ->
            Res.string.payment_details_paypal to Res.string.payment_details_paypal_hint
        PaymentOptionKindDomain.OTHER ->
            Res.string.payment_details_other to Res.string.payment_details_other_hint
    }
    LabelledTextField(
        modifier = Modifier.testTag("payment_option_value"),
        label = stringResource(label),
        supportingText = stringResource(hint),
        value = option.value,
        enabled = enabled,
        maxLines = if (option.kind == PaymentOptionKindDomain.OTHER) MAX_VISIBLE_LINES else 1,
        keyboardOptions = option.kind.keyboard(),
        onValueChange = onValue,
    )
}

private fun PaymentOptionKindDomain.keyboard(): KeyboardOptions =
    when (this) {
        PaymentOptionKindDomain.MB_WAY -> KeyboardOptions(keyboardType = KeyboardType.Phone)
        PaymentOptionKindDomain.IBAN ->
            KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Ascii,
            )
        PaymentOptionKindDomain.REVOLUT,
        PaymentOptionKindDomain.PAYPAL,
        -> KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Ascii)
        PaymentOptionKindDomain.OTHER ->
            KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
    }
