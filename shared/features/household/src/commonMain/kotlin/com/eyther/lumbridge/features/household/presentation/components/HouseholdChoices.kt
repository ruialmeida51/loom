package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.details_you
import com.eyther.lumbridge.features.household.generated.resources.households_just_you
import com.eyther.lumbridge.features.household.generated.resources.households_people
import com.eyther.lumbridge.features.household.presentation.model.HouseholdChoiceUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val ChoiceBadgeSize = 44.dp

/** Your homes as rows of one card, with a tick on the one you are in. */
@Composable
internal fun HouseholdChoices(
    choices: ImmutableList<HouseholdChoiceUi>,
    currentHouseholdId: String?,
    onSelect: (household: HouseholdDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupedSurface(modifier = modifier) {
        choices.forEachIndexed { index, choice ->
            val household = choice.household
            val current = household.id == currentHouseholdId
            key(household.id) {
                if (index > 0) LoomDivider()
                NavigationRow(
                    modifier = Modifier
                        .testTag("household_choice_${household.name}")
                        .semantics { selected = current },
                    title = household.name,
                    description = peopleText(others = choice.others),
                    leading = {
                        HouseholdBadge(
                            id = household.id,
                            name = household.name,
                            size = ChoiceBadgeSize,
                            picturePath = household.imagePath,
                        )
                    },
                    trailingContent = {
                        if (current)
                            LoomIcon(
                                modifier = Modifier.size(20.dp),
                                glyph = Glyph.CHECK,
                                tint = MaterialTheme.colorScheme.primary,
                                decorative = true,
                            )
                    },
                    onClick = { onSelect(household) },
                )
            }
        }
    }
}

/** Such as "You, Alex and Sam". */
@Composable
private fun peopleText(others: ImmutableList<String>?): String? =
    when {
        others == null -> null
        others.isEmpty() -> stringResource(Res.string.households_just_you)
        else -> {
            val everyoneElse = listOf(stringResource(Res.string.details_you)) + others.dropLast(1)
            stringResource(
                Res.string.households_people,
                everyoneElse.joinToString(separator = ", "),
                others.last(),
            )
        }
    }
