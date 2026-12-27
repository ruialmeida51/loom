package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdMemberActionDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.management_demote
import com.eyther.lumbridge.features.household.generated.resources.management_promote
import com.eyther.lumbridge.features.household.generated.resources.management_remove
import com.eyther.lumbridge.features.household.presentation.model.HouseholdMemberUi

/** The dots of somebody's profile for an owner: their role, and taking them out of the home. */
@Composable
fun MemberMenu(
    member: HouseholdMemberUi,
    enabled: Boolean,
    onAction: (action: HouseholdMemberActionDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    ActionMenu(
        modifier = modifier.testTag("member_menu"),
        heading = true,
        items = listOf(
            ActionMenuItem(
                text = TextResource.Resource(
                    if (member.isOwner) Res.string.management_demote
                    else Res.string.management_promote,
                ),
                enabled = enabled,
                onClick = {
                    onAction(
                        if (member.isOwner) HouseholdMemberActionDomain.DEMOTE
                        else HouseholdMemberActionDomain.PROMOTE,
                    )
                },
            ),
            ActionMenuItem(
                text = TextResource.Resource(Res.string.management_remove),
                enabled = enabled,
                destructive = true,
                onClick = { onAction(HouseholdMemberActionDomain.REMOVE) },
            ),
        ),
    )
}
