package com.eyther.lumbridge.features.account.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.picture.EditablePicture
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.account.generated.resources.Res
import com.eyther.lumbridge.features.account.generated.resources.nickname_change
import com.eyther.lumbridge.features.account.generated.resources.picture_description
import com.eyther.lumbridge.features.account.generated.resources.ui_nickname_title
import org.jetbrains.compose.resources.stringResource

private val HeaderAvatarSize = 84.dp

/** The user's photo (or coloured initials) with a pencil to change it, and their name, which
 * opens for editing. */
@Composable
internal fun ProfilePictureHeader(
    userId: String,
    nickname: String,
    email: String,
    avatarPath: String?,
    hasPicture: Boolean,
    enabled: Boolean,
    saving: Boolean,
    onChange: () -> Unit,
    onRemove: () -> Unit,
    canEditName: Boolean,
    onEditName: () -> Unit,
) {
    val description = stringResource(Res.string.picture_description)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        EditablePicture(
            modifier = Modifier.testTag("profile_picture"),
            description = description,
            shape = CircleShape,
            size = HeaderAvatarSize,
            enabled = enabled,
            saving = saving,
            onChoose = onChange,
            onRemove = if (hasPicture) onRemove else null,
        ) {
            MemberAvatar(
                memberId = userId,
                name = nickname,
                picturePath = avatarPath,
                size = HeaderAvatarSize,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    enabled = canEditName,
                    onClickLabel = stringResource(Res.string.nickname_change),
                    role = Role.Button,
                    onClick = onEditName,
                )
                .padding(LoomSpacing.small)
                .testTag("edit_nickname"),
        ) {
            Text(
                text = nickname.ifBlank { stringResource(Res.string.ui_nickname_title) },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = email.ifBlank { stringResource(Res.string.nickname_change) },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
