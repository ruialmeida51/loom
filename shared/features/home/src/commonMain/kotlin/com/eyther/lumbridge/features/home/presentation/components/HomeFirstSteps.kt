package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_add_expense
import com.eyther.lumbridge.features.home.generated.resources.home_first_expense_detail
import com.eyther.lumbridge.features.home.generated.resources.home_first_invite
import com.eyther.lumbridge.features.home.generated.resources.home_first_invite_detail
import com.eyther.lumbridge.features.home.generated.resources.home_first_list
import com.eyther.lumbridge.features.home.generated.resources.home_first_list_detail
import com.eyther.lumbridge.features.home.presentation.model.HomeFirstStepUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** The ways into an empty household, in the order that makes the most of it. */
@Composable
internal fun HomeFirstSteps(
    steps: ImmutableList<HomeFirstStepUi>,
    onInvite: () -> Unit,
    onAddItem: () -> Unit,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupedSurface(modifier = modifier.testTag("home_first_steps")) {
        steps.forEachIndexed { index, step ->
            if (index > 0) LoomDivider()
            when (step) {
                HomeFirstStepUi.INVITE -> NavigationRow(
                    glyph = Glyph.HOUSEHOLD,
                    title = stringResource(Res.string.home_first_invite),
                    description = stringResource(Res.string.home_first_invite_detail),
                    onClick = onInvite,
                )
                HomeFirstStepUi.SHOPPING -> NavigationRow(
                    glyph = Glyph.SHOPPING,
                    title = stringResource(Res.string.home_first_list),
                    description = stringResource(Res.string.home_first_list_detail),
                    onClick = onAddItem,
                )
                HomeFirstStepUi.EXPENSE -> NavigationRow(
                    glyph = Glyph.MONEY,
                    title = stringResource(Res.string.home_add_expense),
                    description = stringResource(Res.string.home_first_expense_detail),
                    onClick = onAddExpense,
                )
            }
        }
    }
}
