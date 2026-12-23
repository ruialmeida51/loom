package com.eyther.lumbridge.features.authentication.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.PageHeading
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.authentication.generated.resources.Res
import com.eyther.lumbridge.features.authentication.generated.resources.verification_description
import com.eyther.lumbridge.features.authentication.generated.resources.verification_not_sent
import com.eyther.lumbridge.features.authentication.generated.resources.verification_resend
import com.eyther.lumbridge.features.authentication.generated.resources.verification_resend_countdown
import com.eyther.lumbridge.features.authentication.generated.resources.verification_send
import com.eyther.lumbridge.features.authentication.generated.resources.verification_submit
import com.eyther.lumbridge.features.authentication.generated.resources.verify_email_title
import com.eyther.lumbridge.features.authentication.presentation.components.AuthenticationLayout
import com.eyther.lumbridge.features.authentication.presentation.components.VerificationCodeInput
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.EmailVerificationScreenViewModelContract
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun EmailVerificationScreen(
    viewModel: EmailVerificationScreenViewModelContract,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    InnerEmailVerificationScreen(
        email = state.email,
        codeRequested = state.codeRequested,
        code = state.code,
        verifying = state.verifying,
        resending = state.resending,
        canVerify = state.canVerify,
        canResend = state.canResend,
        resendInSeconds = state.resendInSeconds,
        error = state.error,
        message = state.message,
        onCodeChanged = viewModel::onCodeChanged,
        onVerify = viewModel::onVerify,
        onResend = viewModel::onResendCode,
        onDismissError = viewModel::onDismissError,
        onBack = onBack,
    )
}

@Composable
private fun InnerEmailVerificationScreen(
    email: String,
    codeRequested: Boolean,
    code: String,
    verifying: Boolean,
    resending: Boolean,
    canVerify: Boolean,
    canResend: Boolean,
    resendInSeconds: Int,
    error: TextResource?,
    message: TextResource?,
    onCodeChanged: (code: String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
) {
    AuthenticationLayout(onBack = onBack) {
        PageHeading(
            title = stringResource(Res.string.verify_email_title),
            subtitle = stringResource(
                if (codeRequested) Res.string.verification_description
                else Res.string.verification_not_sent,
                email,
            ),
        )
        VerificationCodeInput(
            code = code,
            onCodeChanged = onCodeChanged,
            enabled = !verifying && !resending,
            onSubmit = onVerify,
        )
        error?.let { value -> ErrorNotice(message = value, onDismiss = onDismissError) }
        message?.let { value ->
            Text(text = value.getString(), color = MaterialTheme.colorScheme.secondary)
        }
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("verification_submit"),
            text = stringResource(Res.string.verification_submit),
            onClick = onVerify,
            loading = verifying,
            enabled = canVerify,
        )
        if (resendInSeconds > 0) {
            Text(
                modifier = Modifier.fillMaxWidth().testTag("verification_countdown"),
                text = pluralStringResource(
                    Res.plurals.verification_resend_countdown,
                    resendInSeconds,
                    resendInSeconds,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("verification_resend"),
                text = stringResource(
                    if (codeRequested) Res.string.verification_resend
                    else Res.string.verification_send,
                ),
                onClick = onResend,
                loading = resending,
                enabled = canResend,
            )
        }
    }
}
