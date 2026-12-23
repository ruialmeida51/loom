package com.eyther.lumbridge.features.household.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eyther.lumbridge.core.presentation.components.ActionProgress
import com.eyther.lumbridge.core.presentation.components.DestructiveButton
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LoadingLine
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.share.rememberTextSharer
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.invitation_copied
import com.eyther.lumbridge.features.household.generated.resources.invitation_copy
import com.eyther.lumbridge.features.household.generated.resources.invitation_expires_at
import com.eyther.lumbridge.features.household.generated.resources.invitation_expiry_details
import com.eyther.lumbridge.features.household.generated.resources.invitation_legacy
import com.eyther.lumbridge.features.household.generated.resources.invitation_replace
import com.eyther.lumbridge.features.household.generated.resources.invitation_revoke
import com.eyther.lumbridge.features.household.generated.resources.invitation_share
import com.eyther.lumbridge.features.household.generated.resources.invitation_share_text
import com.eyther.lumbridge.features.household.generated.resources.invitation_title
import com.eyther.lumbridge.features.household.presentation.model.HouseholdInvitationUi
import org.jetbrains.compose.resources.stringResource

private val CodeSize = 44.sp
private val CodeLetterSpacing = 3.sp
private const val CODE_GROUP = 3
private const val WAITING_CODE_WIDTH = 0.6f

/**
 * The household's code, large enough to read out. It opens while the code is still being made, and
 * stays open while a new one replaces it.
 */
@Suppress("DEPRECATION")
@Composable
fun InvitationBottomSheet(
    invitation: HouseholdInvitationUi?,
    copied: Boolean,
    busy: Boolean,
    creating: Boolean,
    loading: Boolean,
    error: TextResource?,
    onCopied: () -> Unit,
    onReplace: () -> Unit,
    onRevoke: () -> Unit,
    onShareUnavailable: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val share = rememberTextSharer()
    val code = invitation?.invitation?.code
    val expiry = invitation?.let {
        stringResource(
            Res.string.invitation_expiry_details,
            calendarDateText(it.expiry.date),
            it.hour,
            it.minute,
        )
    }
    val shareText = if (code != null && expiry != null) {
        stringResource(Res.string.invitation_share_text, code, expiry)
    } else {
        null
    }
    FormBottomSheet(
        title = stringResource(Res.string.invitation_title),
        titleAlign = TextAlign.Center,
    ) {
        InvitationCodeCard(
            code = code,
            expiry = expiry,
            creating = creating,
            loading = loading,
        )
        error?.let { ErrorNotice(message = it) }
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("share_invitation"),
            text = stringResource(Res.string.invitation_share),
            onClick = { if (shareText != null && !share(shareText)) onShareUnavailable() },
            enabled = !busy && shareText != null,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            LoomSecondaryButton(
                modifier = Modifier.weight(1f).testTag("copy_invitation"),
                text = stringResource(
                    if (copied) Res.string.invitation_copied else Res.string.invitation_copy,
                ),
                onClick = {
                    code?.let { clipboard.setText(AnnotatedString(it)) }
                    onCopied()
                },
                enabled = !busy && code != null,
            )
            LoomSecondaryButton(
                modifier = Modifier.weight(1f).testTag("replace_invitation"),
                text = stringResource(Res.string.invitation_replace),
                onClick = onReplace,
                enabled = !busy && !loading,
            )
        }
        if (invitation != null)
            DestructiveButton(
                modifier = Modifier.fillMaxWidth().testTag("revoke_invitation"),
                text = stringResource(Res.string.invitation_revoke),
                onClick = onRevoke,
                enabled = !busy,
            )
    }
}

@Composable
private fun InvitationCodeCard(
    code: String?,
    expiry: String?,
    creating: Boolean,
    loading: Boolean,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(LoomTone.MINT).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 112.dp)
                .padding(LoomSpacing.content),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                space = LoomSpacing.extraSmall,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            when {
                creating -> ActionProgress()
                loading ->
                    LoadingLine(
                        widthFraction = WAITING_CODE_WIDTH,
                        style = MaterialTheme.typography.displayMedium,
                    )
                code != null ->
                    SelectionContainer {
                        Text(
                            modifier = Modifier.testTag("active_invitation_code"),
                            text = code.chunked(CODE_GROUP).joinToString(separator = " "),
                            style = MaterialTheme.typography.displayMedium,
                            color = LoomColors.tone(LoomTone.MINT).content,
                            fontSize = CodeSize,
                            letterSpacing = CodeLetterSpacing,
                        )
                    }
                expiry != null ->
                    Text(
                        text = stringResource(Res.string.invitation_legacy),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
            }
            if (code != null && expiry != null)
                Text(
                    text = stringResource(Res.string.invitation_expires_at, expiry),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
        }
    }
}
