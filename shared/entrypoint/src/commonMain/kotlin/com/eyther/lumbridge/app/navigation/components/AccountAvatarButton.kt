package com.eyther.lumbridge.app.navigation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.memberInitial
import com.eyther.lumbridge.core.presentation.extensions.shimmer
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.portal_my_account
import org.jetbrains.compose.resources.stringResource

private val AvatarSize = 36.dp

/** The user's own avatar, in their member colour, wherever a toolbar leads to their page. */
@Composable
internal fun AccountAvatarButton(
    userId: String,
    avatarPath: String?,
    nickname: String,
    loadingProfile: Boolean,
    onAccount: () -> Unit,
) {
    val accountLabel = stringResource(Res.string.portal_my_account)
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onAccount)
            .testTag("open_my_account")
            .semantics { contentDescription = accountLabel },
        contentAlignment = Alignment.Center,
    ) {
        if (loadingProfile)
            Box(
                Modifier.size(AvatarSize)
                    .shimmer(true, shape = CircleShape)
                    .testTag("profile_avatar_loading"),
            )
        else {
            val initial = memberInitial(nickname.ifBlank { accountLabel })
            Box(
                Modifier.testTag("profile_avatar_initial").semantics {
                    text = AnnotatedString(initial)
                },
            ) {
                MemberAvatar(
                    modifier = Modifier.size(AvatarSize),
                    memberId = userId,
                    name = nickname.ifBlank { accountLabel },
                    picturePath = avatarPath,
                )
            }
        }
    }
}
