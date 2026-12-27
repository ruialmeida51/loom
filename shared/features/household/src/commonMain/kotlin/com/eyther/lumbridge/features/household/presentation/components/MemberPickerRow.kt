package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.MenuRow
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.member_selector_choose
import com.eyther.lumbridge.features.household.generated.resources.member_selector_you
import org.jetbrains.compose.resources.stringResource

// As wide as the icon tiles of the rows around it, so their words line up.
private val PersonAvatarSize = 40.dp

/** Compact picker row with ID-based selection, even when two members share a nickname. */
@Composable
fun MemberPickerRow(
    label: String?,
    members: List<MemberDomain>,
    selectedId: String,
    onSelected: (memberId: String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    currentUserId: String? = null,
    /** Says more than the name, such as "Alex paid". */
    title: String? = null,
    /** A short qualifier shown after a name, such as "Guest" for people outside the household. */
    qualifier: (member: MemberDomain) -> String? = { null },
) {
    val selectedMember = members.firstOrNull { it.id == selectedId }
    val you = stringResource(Res.string.member_selector_you)
    fun nameOf(member: MemberDomain): String {
        val name = if (member.id == currentUserId) you else member.name
        return qualifier(member)?.let { "$name · $it" } ?: name
    }
    MenuRow(
        modifier = modifier,
        title = title
            ?: selectedMember?.let { nameOf(it) }
            ?: stringResource(Res.string.member_selector_choose),
        tag = "member",
        description = label,
        glyph = if (selectedMember == null) Glyph.PERSON else null,
        leading = selectedMember?.let { member ->
            {
                MemberAvatar(
                    memberId = member.id,
                    name = member.name,
                    picturePath = member.avatarPath,
                    size = PersonAvatarSize,
                )
            }
        },
        enabled = enabled,
    ) { onDismiss ->
        members.forEach { member ->
            LoomMenuItem(
                text = nameOf(member),
                selected = member.id == selectedId,
                onClick = {
                    onDismiss()
                    onSelected(member.id)
                },
            )
        }
    }
}
