package com.eyther.lumbridge.core.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.generated.resources.Res
import com.eyther.lumbridge.core.generated.resources.action_cancel
import com.eyther.lumbridge.core.generated.resources.action_save
import com.eyther.lumbridge.core.presentation.components.DestructiveButton
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import org.jetbrains.compose.resources.stringResource

private val SheetSpacing = 14.dp
private val FooterGap = 6.dp

/**
 * Scroll fields above full-width, stacked actions: primary first, optional Cancel below. Omit
 * onDismiss for immediate-action sheets. [subtitle] is one quiet line under the title.
 * [menu] is the ActionMenu of a sheet that edits something: what else can be done to it.
 * [scrolling] is for fields that something else also scrolls, such as a row being dragged.
 */
@Composable
fun FormBottomSheet(
    title: String,
    onAction: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    actionLabel: String = stringResource(Res.string.action_save),
    actionEnabled: Boolean = true,
    dismissLabel: String = stringResource(Res.string.action_cancel),
    busy: Boolean = false,
    destructiveAction: Boolean = false,
    actionModifier: Modifier = Modifier,
    contentSpacing: Dp = SheetSpacing,
    titleAlign: TextAlign = TextAlign.Start,
    subtitle: String? = null,
    menu: (@Composable () -> Unit)? = null,
    scrolling: Modifier = Modifier.verticalScroll(rememberScrollState()),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().testTag("form_sheet")) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                start = LoomSpacing.content,
                // The dots' own touch target brings them to the page's edge.
                end = if (menu == null) LoomSpacing.content else LoomSpacing.extraSmall,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = title,
                textAlign = titleAlign,
                style = MaterialTheme.typography.headlineSmall,
            )
            menu?.invoke()
        }
        subtitle?.let {
            Text(
                modifier = Modifier.fillMaxWidth().padding(horizontal = LoomSpacing.content),
                text = it,
                textAlign = titleAlign,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .then(scrolling)
                .padding(
                    start = LoomSpacing.content,
                    end = LoomSpacing.content,
                    top = SheetSpacing,
                    bottom = LoomSpacing.small,
                ),
            verticalArrangement = Arrangement.spacedBy(contentSpacing),
            content = content,
        )
        if (onAction != null || onDismiss != null) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(
                    start = LoomSpacing.content,
                    end = LoomSpacing.content,
                    top = FooterGap,
                    bottom = LoomSpacing.content,
                ),
                verticalArrangement = Arrangement.spacedBy(SheetSpacing),
            ) {
                when {
                    onAction != null && destructiveAction -> {
                        DestructiveButton(
                            modifier = actionModifier.fillMaxWidth(),
                            text = actionLabel,
                            onClick = onAction,
                            loading = busy,
                            enabled = actionEnabled,
                        )
                    }
                    onAction != null -> {
                        LoomButton(
                            modifier = actionModifier.fillMaxWidth(),
                            text = actionLabel,
                            onClick = onAction,
                            loading = busy,
                            enabled = actionEnabled,
                        )
                    }
                }
                onDismiss?.let { dismiss ->
                    LoomSecondaryButton(
                        modifier = Modifier.fillMaxWidth(),
                        text = dismissLabel,
                        onClick = dismiss,
                        enabled = !busy,
                    )
                }
            }
        }
    }
}
