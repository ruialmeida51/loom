package com.eyther.lumbridge.features.account.presentation.components.bottomsheet

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.payment_details_help
import com.eyther.lumbridge.features.account.generated.resources.payment_details_mbway
import com.eyther.lumbridge.features.account.generated.resources.payment_details_mbway_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_paypal
import com.eyther.lumbridge.features.account.generated.resources.payment_details_paypal_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_revolut
import com.eyther.lumbridge.features.account.generated.resources.payment_details_revolut_hint
import com.eyther.lumbridge.features.account.generated.resources.payment_details_title
import org.jetbrains.compose.resources.stringResource

/**
 * How housemates can pay this person back. Every field is optional.
 *
 * @param ready What is stored has loaded. Until then there is nothing to type in or save.
 */
@Composable
fun PaymentDetailsBottomSheet(
    mbwayPhone: String,
    revolutUsername: String,
    paypalUsername: String,
    ready: Boolean,
    error: TextResource?,
    busy: Boolean,
    onMbwayPhone: (phone: String) -> Unit,
    onRevolutUsername: (username: String) -> Unit,
    onPaypalUsername: (username: String) -> Unit,
    onRetry: () -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    FormBottomSheet(
        title = stringResource(Res.string.payment_details_title),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = ready,
        busy = busy,
        actionModifier = Modifier.testTag("save_payment_details"),
    ) {
        when {
            ready -> {
                PaymentFields(
                    mbwayPhone = mbwayPhone,
                    revolutUsername = revolutUsername,
                    paypalUsername = paypalUsername,
                    enabled = !busy,
                    onMbwayPhone = onMbwayPhone,
                    onRevolutUsername = onRevolutUsername,
                    onPaypalUsername = onPaypalUsername,
                )
                error?.let { ErrorNotice(message = it, onDismiss = null) }
            }
            error != null -> RetryNotice(
                message = error,
                onRetry = onRetry,
                retryModifier = Modifier.testTag("retry_payment_details"),
            )
            else -> LoadingForm()
        }
    }
}

@Composable
private fun PaymentFields(
    mbwayPhone: String,
    revolutUsername: String,
    paypalUsername: String,
    enabled: Boolean,
    onMbwayPhone: (phone: String) -> Unit,
    onRevolutUsername: (username: String) -> Unit,
    onPaypalUsername: (username: String) -> Unit,
) {
    Text(
        text = stringResource(Res.string.payment_details_help),
        style = MaterialTheme.typography.bodyMedium,
    )
    PaymentField(
        value = mbwayPhone,
        label = stringResource(Res.string.payment_details_mbway),
        hint = stringResource(Res.string.payment_details_mbway_hint),
        keyboardType = KeyboardType.Phone,
        enabled = enabled,
        onValue = onMbwayPhone,
        tag = "payment_mbway",
    )
    PaymentField(
        value = revolutUsername,
        label = stringResource(Res.string.payment_details_revolut),
        hint = stringResource(Res.string.payment_details_revolut_hint),
        keyboardType = KeyboardType.Ascii,
        enabled = enabled,
        onValue = onRevolutUsername,
        tag = "payment_revolut",
    )
    PaymentField(
        value = paypalUsername,
        label = stringResource(Res.string.payment_details_paypal),
        hint = stringResource(Res.string.payment_details_paypal_hint),
        keyboardType = KeyboardType.Ascii,
        enabled = enabled,
        onValue = onPaypalUsername,
        tag = "payment_paypal",
    )
}

@Composable
private fun PaymentField(
    value: String,
    label: String,
    hint: String,
    keyboardType: KeyboardType,
    enabled: Boolean,
    onValue: (value: String) -> Unit,
    tag: String,
) {
    LabelledTextField(
        modifier = Modifier.testTag(tag),
        value = value,
        onValueChange = onValue,
        label = label,
        supportingText = hint,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    )
}
