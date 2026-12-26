package com.eyther.lumbridge.features.dinner.presentation.components

import androidx.compose.foundation.lazy.LazyListScope
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.generated.resources.Res
import com.eyther.lumbridge.features.dinner.generated.resources.ui_try_again
import org.jetbrains.compose.resources.stringResource

/** What went wrong while loading or saving, above the dinners. */
internal fun LazyListScope.noticeItems(
    loadError: TextResource?,
    actionError: TextResource?,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
) {
    loadError?.let { message ->
        item(key = "load_error") {
            RetryNotice(
                message = message,
                onRetry = onRetry,
                retryText = stringResource(Res.string.ui_try_again),
            )
        }
    }
    actionError?.let { message ->
        item(key = "action_error") {
            ErrorNotice(message = message, onDismiss = onDismissError)
        }
    }
}
