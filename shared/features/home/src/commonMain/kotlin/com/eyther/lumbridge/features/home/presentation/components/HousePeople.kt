package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.house_invite
import com.eyther.lumbridge.features.home.generated.resources.house_member
import com.eyther.lumbridge.features.home.generated.resources.house_owes_you
import com.eyther.lumbridge.features.home.generated.resources.house_owner
import com.eyther.lumbridge.features.home.generated.resources.house_you_owe
import com.eyther.lumbridge.features.home.generated.resources.member_profile_you
import com.eyther.lumbridge.features.home.presentation.model.HousePersonStatusUi
import com.eyther.lumbridge.features.home.presentation.model.HousePersonUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val FaceSize = 64.dp
private val FaceRing = 4.dp
private val PersonWidth = 92.dp

/** Everyone who lives here. Tapping a face opens that person; Invite brings someone in. */
@Composable
internal fun HousePeople(
    people: ImmutableList<HousePersonUi>,
    canInvite: Boolean,
    onPerson: (memberId: String) -> Unit,
    onAccount: () -> Unit,
    onInvite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = LoomSpacing.small),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        people.forEach { person ->
            Face(
                modifier = Modifier.testTag("house_person_${person.member.id}"),
                name = if (person.isCurrentUser) {
                    stringResource(Res.string.member_profile_you)
                } else {
                    person.member.name
                },
                detail = personDetail(person = person),
                onClick = {
                    if (person.isCurrentUser) onAccount() else onPerson(person.member.id)
                },
            ) {
                MemberAvatar(
                    memberId = person.member.id,
                    name = person.member.name,
                    picturePath = person.member.avatarPath,
                    size = FaceSize,
                )
            }
        }
        if (canInvite)
            Face(
                modifier = Modifier.testTag("house_invite"),
                name = stringResource(Res.string.house_invite),
                nameColor = MaterialTheme.colorScheme.primary,
                detail = null,
                onClick = onInvite,
            ) {
                Box(modifier = Modifier.size(FaceSize), contentAlignment = Alignment.Center) {
                    LoomIcon(
                        modifier = Modifier.size(24.dp),
                        glyph = Glyph.PLUS,
                        tint = MaterialTheme.colorScheme.primary,
                        decorative = true,
                    )
                }
            }
    }
}

@Composable
private fun personDetail(person: HousePersonUi): String {
    val amount = person.amount.orEmpty()
    return when (person.status) {
        HousePersonStatusUi.OWES_YOU -> stringResource(Res.string.house_owes_you, amount)
        HousePersonStatusUi.YOU_OWE -> stringResource(Res.string.house_you_owe, amount)
        HousePersonStatusUi.OWNER -> stringResource(Res.string.house_owner)
        HousePersonStatusUi.MEMBER -> stringResource(Res.string.house_member)
    }
}

@Composable
private fun Face(
    name: String,
    detail: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    nameColor: Color = MaterialTheme.colorScheme.onSurface,
    picture: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .width(PersonWidth)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(bottom = LoomSpacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(width = FaceRing, color = MaterialTheme.colorScheme.surface),
        ) {
            Box(modifier = Modifier.padding(FaceRing)) { picture() }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = nameColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        detail?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
