package com.eyther.lumbridge.features.household.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.join_household_description
import com.eyther.lumbridge.features.household.generated.resources.join_household_title
import com.eyther.lumbridge.features.household.generated.resources.ui_invitation_code
import com.eyther.lumbridge.features.household.generated.resources.ui_join_household
import com.eyther.lumbridge.features.household.presentation.components.HouseholdFormLayout
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.JoinHouseholdScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun JoinHouseholdScreen(
    viewModel: JoinHouseholdScreenViewModelContract,
    onJoined: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleRedirects(state.redirectTo, onJoined, viewModel::onRedirectHandled)
    InnerJoinHouseholdScreen(
        token = state.token,
        busy = state.busy,
        canSubmit = state.canSubmit,
        error = state.error,
        onTokenChanged = viewModel::onInvitationCodeChanged,
        onSubmit = viewModel::onSubmit,
        onDismissError = viewModel::onDismissError,
        onBack = onBack,
    )
}

@Composable
private fun InnerJoinHouseholdScreen(
    token: String,
    busy: Boolean,
    canSubmit: Boolean,
    error: TextResource?,
    onTokenChanged: (code: String) -> Unit,
    onSubmit: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
) {
    HouseholdFormLayout(
        title = stringResource(Res.string.join_household_title),
        subtitle = stringResource(Res.string.join_household_description),
        onBack = onBack,
        action = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("join_household_submit"),
                text = stringResource(Res.string.ui_join_household),
                onClick = onSubmit,
                loading = busy,
                enabled = canSubmit,
            )
        },
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("invitation_code"),
            label = stringResource(Res.string.ui_invitation_code),
            value = token,
            onValueChange = onTokenChanged,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { if (canSubmit) onSubmit() }),
        )
        error?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismissError)
        }
    }
}

@Composable
private fun HandleRedirects(
    redirectTo: JoinHouseholdScreenViewModelContract.RedirectTo?,
    onJoined: () -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        val destination = redirectTo ?: return@LaunchedEffect
        onHandled()
        when (destination) {
            JoinHouseholdScreenViewModelContract.RedirectTo.Households -> onJoined()
        }
    }
}
