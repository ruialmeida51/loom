package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.keep_war
import com.eyther.lumbridge.games.shedwar.generated.resources.new_war_text
import com.eyther.lumbridge.games.shedwar.generated.resources.new_war_title
import com.eyther.lumbridge.games.shedwar.generated.resources.start_over
import org.jetbrains.compose.resources.stringResource

/** Asks before a war that is under way is given up for another. */
@Composable
internal fun LeaveWarDialog(onStartOver: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(Res.string.new_war_title)) },
        text = { Text(stringResource(Res.string.new_war_text)) },
        confirmButton = {
            DialogActions(
                dismissText = stringResource(Res.string.keep_war),
                confirmText = stringResource(Res.string.start_over),
                onDismiss = onKeep,
                onConfirm = onStartOver,
            )
        },
    )
}
