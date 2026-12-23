package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.never_mind
import org.jetbrains.compose.resources.stringResource

/** Goes back to the room without choosing. */
@Composable
internal fun NeverMind(onNeverMind: () -> Unit) {
    LoomSecondaryButton(
        text = stringResource(Res.string.never_mind),
        onClick = onNeverMind,
    )
}
