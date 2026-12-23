package com.eyther.lumbridge.features.household.presentation.components.bottomsheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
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
    onSelect: (household: HouseholdDomain) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
) {
    FormBottomSheet(title = stringResource(Res.string.households_title)) {
        HouseholdChoices(
            choices = choices,
            currentHouseholdId = currentHouseholdId,
            onSelect = onSelect,
        )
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
