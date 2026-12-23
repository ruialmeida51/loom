package com.eyther.lumbridge.features.authentication.presentation.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.CheckCircle
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.PageHeading
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.authentication.generated.resources.Res
import com.eyther.lumbridge.features.authentication.generated.resources.accept_terms
import com.eyther.lumbridge.features.authentication.generated.resources.accept_terms_label
import com.eyther.lumbridge.features.authentication.generated.resources.password_description
import com.eyther.lumbridge.features.authentication.generated.resources.password_new_account
import com.eyther.lumbridge.features.authentication.generated.resources.password_title
import com.eyther.lumbridge.features.authentication.generated.resources.ui_create_account
import com.eyther.lumbridge.features.authentication.generated.resources.ui_sign_in
import com.eyther.lumbridge.features.authentication.presentation.components.AuthenticationLayout
import com.eyther.lumbridge.features.authentication.presentation.components.EmailInput
import com.eyther.lumbridge.features.authentication.presentation.components.PasswordInput
import com.eyther.lumbridge.features.authentication.presentation.model.PasswordModeUi
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.PasswordScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.PasswordScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.legal.domain.model.LegalDocumentDomain
import com.eyther.lumbridge.features.legal.presentation.components.LegalSentence
import org.jetbrains.compose.resources.stringResource

@Composable
fun PasswordScreen(
    viewModel: PasswordScreenViewModelContract,
    onVerifyEmail: (email: String, codeRequested: Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleRedirects(
        redirectTo = state.redirectTo,
        onVerifyEmail = onVerifyEmail,
        onHandled = viewModel::onRedirectHandled,
    )
    InnerPasswordScreen(
        mode = state.mode,
        isNewAccount = state.isNewAccount,
        email = state.email,
        password = state.password,
        acceptedTerms = state.acceptedTerms,
        busy = state.busy,
        canSubmit = state.canSubmit,
        error = state.error,
        onModeChanged = viewModel::onModeChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onTermsAccepted = viewModel::onTermsAcceptedChanged,
        onSubmit = viewModel::onSubmit,
        onDismissError = viewModel::onDismissError,
        onBack = onBack,
        onOpenLegalDocument = onOpenLegalDocument,
    )
}

@Composable
private fun InnerPasswordScreen(
    mode: PasswordModeUi,
    isNewAccount: Boolean,
    email: String,
    password: String,
    acceptedTerms: Boolean,
    busy: Boolean,
    canSubmit: Boolean,
    error: TextResource?,
    onModeChanged: (mode: PasswordModeUi) -> Unit,
    onEmailChanged: (email: String) -> Unit,
    onPasswordChanged: (password: String) -> Unit,
    onTermsAccepted: (accepted: Boolean) -> Unit,
    onSubmit: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
) {
    val submitLabel = if (isNewAccount) Res.string.ui_create_account else Res.string.ui_sign_in
    AuthenticationLayout(onBack = onBack) {
        PageHeading(
            title = stringResource(Res.string.password_title),
            subtitle = stringResource(Res.string.password_description),
        )
        SegmentedTabs(
            tabs = listOf(
                SegmentedTab(
                    label = stringResource(Res.string.ui_sign_in),
                    tag = "password_sign_in",
                ),
                SegmentedTab(
                    label = stringResource(Res.string.password_new_account),
                    tag = "password_new_account",
                ),
            ),
            selectedIndex = PasswordModeUi.entries.indexOf(mode),
            onSelect = { index -> onModeChanged(PasswordModeUi.entries[index]) },
        )
        EmailInput(value = email, onValueChanged = onEmailChanged, enabled = !busy)
        PasswordInput(
            value = password,
            onValueChanged = onPasswordChanged,
            isNew = isNewAccount,
            enabled = !busy,
            onSubmit = { if (canSubmit) onSubmit() },
        )
        if (isNewAccount) {
            TermsRow(
                accepted = acceptedTerms,
                enabled = !busy,
                onAcceptedChanged = onTermsAccepted,
                onOpenLegalDocument = onOpenLegalDocument,
            )
        }
        error?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismissError)
        }
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("password_submit"),
            text = stringResource(submitLabel),
            onClick = onSubmit,
            loading = busy,
            enabled = canSubmit,
        )
    }
}

/** Only the circle ticks the box, so opening a document from the sentence never agrees to it. */
@Composable
private fun TermsRow(
    accepted: Boolean,
    enabled: Boolean,
    onAcceptedChanged: (accepted: Boolean) -> Unit,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
) {
    val label = stringResource(Res.string.accept_terms_label)
    Row(verticalAlignment = Alignment.CenterVertically) {
        CheckCircle(
            modifier = Modifier.testTag("accept_terms").semantics { contentDescription = label },
            checked = accepted,
            onCheckedChange = onAcceptedChanged,
            enabled = enabled,
        )
        LegalSentence(
            sentence = Res.string.accept_terms,
            onOpenDocument = onOpenLegalDocument,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    onVerifyEmail: (email: String, codeRequested: Boolean) -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        val destination = redirectTo ?: return@LaunchedEffect
        onHandled()
        when (destination) {
            is RedirectTo.VerifyEmail ->
                onVerifyEmail(destination.email, destination.codeRequested)
        }
    }
}
