package com.eyther.lumbridge.features.feed.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.feed.generated.resources.Res
import com.eyther.lumbridge.features.feed.generated.resources.feed_add
import com.eyther.lumbridge.features.feed.generated.resources.feed_edit
import com.eyther.lumbridge.features.feed.generated.resources.ui_feed_url_hint
import org.jetbrains.compose.resources.stringResource

@Composable
fun FeedSubscriptionFormBottomSheet(
    url: String,
    editing: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    onUrl: (url: String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
    menu: (@Composable () -> Unit)?,
) {
    FormBottomSheet(
        title = stringResource(if (editing) Res.string.feed_edit else Res.string.feed_add),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = canSave,
        busy = busy,
        menu = menu,
        actionModifier = Modifier.testTag("save_feed_subscription"),
    ) {
        LabelledTextField(
            value = url,
            onValueChange = onUrl,
            label = stringResource(Res.string.ui_feed_url_hint),
            enabled = !busy,
        )
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}
