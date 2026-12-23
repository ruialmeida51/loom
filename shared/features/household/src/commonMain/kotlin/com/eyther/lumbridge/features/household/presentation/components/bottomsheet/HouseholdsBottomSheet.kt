package com.eyther.lumbridge.features.household.presentation.components.bottomsheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.households_start_another
import com.eyther.lumbridge.features.household.generated.resources.households_title
import com.eyther.lumbridge.features.household.generated.resources.start_join
import com.eyther.lumbridge.features.household.presentation.components.HouseholdChoices
import com.eyther.lumbridge.features.household.presentation.model.HouseholdChoiceUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** Moves between your homes, or into another one. */
@Composable
fun HouseholdsBottomSheet(
    choices: ImmutableList<HouseholdChoiceUi>,
    currentHouseholdId: String?,
    loading: Boolean,
    error: TextResource?,
    onSelect: (household: HouseholdDomain) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(title = stringResource(Res.string.households_title)) {
        error?.let {
            RetryNotice(message = it, onRetry = onRetry, onDismiss = onDismissError)
        }
        when {
            loading -> LoadingRows()
            choices.isNotEmpty() ->
                HouseholdChoices(
                    choices = choices,
                    currentHouseholdId = currentHouseholdId,
                    onSelect = onSelect,
                )
        }
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("open_create_household"),
            text = stringResource(Res.string.households_start_another),
            onClick = onCreate,
        )
        LoomSecondaryButton(
            modifier = Modifier.fillMaxWidth().testTag("open_join_household"),
            text = stringResource(Res.string.start_join),
            onClick = onJoin,
        )
    }
}
