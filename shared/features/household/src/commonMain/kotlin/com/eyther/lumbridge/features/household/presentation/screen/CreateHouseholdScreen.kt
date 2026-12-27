package com.eyther.lumbridge.features.household.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.PillChip
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.domain.model.HouseholdCurrencyDomain
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.create_household_description
import com.eyther.lumbridge.features.household.generated.resources.create_household_title
import com.eyther.lumbridge.features.household.generated.resources.ui_create_household
import com.eyther.lumbridge.features.household.generated.resources.ui_household_currency
import com.eyther.lumbridge.features.household.generated.resources.ui_household_name
import com.eyther.lumbridge.features.household.presentation.components.HouseholdFormLayout
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.CreateHouseholdScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun CreateHouseholdScreen(
    viewModel: CreateHouseholdScreenViewModelContract,
    onCreated: (household: HouseholdDomain) -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    HandleRedirects(state.redirectTo, onCreated, viewModel::onRedirectHandled)
    InnerCreateHouseholdScreen(
        name = state.name,
        currency = state.currency,
        busy = state.busy,
        canSubmit = state.canSubmit,
        error = state.error,
        onNameChanged = viewModel::onNameChanged,
        onCurrencyChanged = viewModel::onCurrencyChanged,
        onSubmit = viewModel::onSubmit,
        onDismissError = viewModel::onDismissError,
        onBack = onBack,
    )
}

@Composable
private fun InnerCreateHouseholdScreen(
    name: String,
    currency: String,
    busy: Boolean,
    canSubmit: Boolean,
    error: TextResource?,
    onNameChanged: (name: String) -> Unit,
    onCurrencyChanged: (currency: String) -> Unit,
    onSubmit: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
) {
    HouseholdFormLayout(
        title = stringResource(Res.string.create_household_title),
        subtitle = stringResource(Res.string.create_household_description),
        onBack = onBack,
        action = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("create_household_submit"),
                text = stringResource(Res.string.ui_create_household),
                onClick = onSubmit,
                loading = busy,
                enabled = canSubmit,
            )
        },
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("household_name"),
            label = stringResource(Res.string.ui_household_name),
            value = name,
            onValueChange = onNameChanged,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
        )
        GroupHeading(text = stringResource(Res.string.ui_household_currency))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            HouseholdCurrencyDomain.supportedCodes.forEach { code ->
                PillChip(
                    text = code,
                    selected = currency == code,
                    onClick = { onCurrencyChanged(code) },
                    role = Role.RadioButton,
                    enabled = !busy,
                )
            }
        }
        error?.let { message ->
            ErrorNotice(message = message, onDismiss = onDismissError)
        }
    }
}

@Composable
private fun HandleRedirects(
    redirectTo: CreateHouseholdScreenViewModelContract.RedirectTo?,
    onCreated: (household: HouseholdDomain) -> Unit,
    onHandled: () -> Unit,
) {
    LaunchedEffect(redirectTo) {
        val destination = redirectTo ?: return@LaunchedEffect
        onHandled()
        when (destination) {
            is CreateHouseholdScreenViewModelContract.RedirectTo.OpenHousehold ->
                onCreated(destination.household)
        }
    }
}
