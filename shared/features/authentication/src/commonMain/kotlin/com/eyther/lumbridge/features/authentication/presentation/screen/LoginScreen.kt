package com.eyther.lumbridge.features.authentication.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.PageHeading
import com.eyther.lumbridge.core.presentation.components.drawing.SceneBanner
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.authentication.domain.model.EmailCodePurposeDomain
import com.eyther.lumbridge.features.authentication.generated.resources.Res
import com.eyther.lumbridge.features.authentication.generated.resources.login_description
import com.eyther.lumbridge.features.authentication.generated.resources.login_email_code
import com.eyther.lumbridge.features.authentication.generated.resources.login_or
import com.eyther.lumbridge.features.authentication.generated.resources.login_terms
import com.eyther.lumbridge.features.authentication.generated.resources.login_use_password
import com.eyther.lumbridge.features.authentication.generated.resources.ui_welcome_home
import com.eyther.lumbridge.features.authentication.presentation.components.EmailInput
import com.eyther.lumbridge.features.authentication.presentation.components.GoogleSignInButton
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.LoginScreenViewModelContract
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.LoginScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.legal.domain.model.LegalDocumentDomain
import com.eyther.lumbridge.features.legal.presentation.components.LegalSentence
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoginScreen(
    viewModel: LoginScreenViewModelContract,
    onUsePassword: (email: String) -> Unit,
    onVerifyEmail: (email: String, codeRequested: Boolean, purpose: EmailCodePurposeDomain) -> Unit,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleRedirects(
        redirectTo = state.redirectTo,
        onUsePassword = onUsePassword,
        onVerifyEmail = onVerifyEmail,
        onHandled = viewModel::onRedirectHandled,
    )
    InnerLoginScreen(
        email = state.email,
        busy = state.busy,
        requestingCode = state.requestingCode,
        startingGoogle = state.startingGoogle,
        canRequestCode = state.canRequestCode,
        error = state.displayError,
        onEmailChanged = viewModel::onEmailChanged,
        onGoogleSignIn = viewModel::onGoogleSignIn,
        onUsePassword = viewModel::onUsePassword,
        onRequestCode = viewModel::onRequestEmailCode,
        onDismissError = viewModel::onDismissError,
        onOpenLegalDocument = onOpenLegalDocument,
    )
}

@Composable
private fun InnerLoginScreen(
    email: String,
    busy: Boolean,
    requestingCode: Boolean,
    startingGoogle: Boolean,
    canRequestCode: Boolean,
    error: TextResource?,
    onEmailChanged: (email: String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onUsePassword: () -> Unit,
    onRequestCode: () -> Unit,
    onDismissError: () -> Unit,
    onOpenLegalDocument: (document: LegalDocumentDomain) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().imePadding()) {
        Column(
            modifier = Modifier
                .testTag("login_content")
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
                SceneBanner()
                Column(
                    modifier = Modifier.padding(horizontal = LoomSpacing.content),
                    verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
                ) {
                    PageHeading(
                        title = stringResource(Res.string.ui_welcome_home),
                        subtitle = stringResource(Res.string.login_description),
                    )
                    error?.let { message ->
                        ErrorNotice(message = message, onDismiss = onDismissError)
                    }
                    GoogleSignInButton(
                        onClick = onGoogleSignIn,
                        loading = startingGoogle,
                        enabled = !requestingCode,
                    )
                    OrDivider()
                    EmailInput(value = email, onValueChanged = onEmailChanged, enabled = !busy)
                    LoomButton(
                        modifier = Modifier.fillMaxWidth().testTag("login_email_code"),
                        text = stringResource(Res.string.login_email_code),
                        onClick = onRequestCode,
                        loading = requestingCode,
                        enabled = canRequestCode && !startingGoogle,
                    )
                    LoomSecondaryButton(
                        modifier = Modifier.fillMaxWidth().testTag("login_use_password"),
                        text = stringResource(Res.string.login_use_password),
                        onClick = onUsePassword,
                        enabled = !busy,
                    )
                }
            }
            LegalSentence(
                modifier = Modifier.fillMaxWidth().padding(LoomSpacing.content),
                sentence = Res.string.login_terms,
                onOpenDocument = onOpenLegalDocument,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun OrDivider() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        LoomDivider(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(Res.string.login_or),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LoomDivider(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun HandleRedirects(
    redirectTo: RedirectTo?,
    onUsePassword: (email: String) -> Unit,
    onVerifyEmail: (email: String, codeRequested: Boolean, purpose: EmailCodePurposeDomain) -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        val destination = redirectTo ?: return@LaunchedEffect
        onHandled()
        when (destination) {
            is RedirectTo.Password -> onUsePassword(destination.email)
            is RedirectTo.VerifyEmail ->
                onVerifyEmail(destination.email, destination.codeRequested, destination.purpose)
        }
    }
}
