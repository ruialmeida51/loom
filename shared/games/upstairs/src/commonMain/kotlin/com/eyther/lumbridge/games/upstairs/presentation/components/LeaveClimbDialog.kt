package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.keep_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.new_climb_text
import com.eyther.lumbridge.games.upstairs.generated.resources.new_climb_title
import com.eyther.lumbridge.games.upstairs.generated.resources.start_over
import org.jetbrains.compose.resources.stringResource

/** Asks before a climb that is under way is given up for another. */
@Composable
internal fun LeaveClimbDialog(climb: ClimbDomain, onStartOver: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        onDismissRequest = onKeep,
        title = { Text(stringResource(Res.string.new_climb_title)) },
        text = { Text(stringResource(Res.string.new_climb_text, climb.stairs)) },
        confirmButton = {
            DialogActions(
                dismissText = stringResource(Res.string.keep_climb),
                confirmText = stringResource(Res.string.start_over),
                onDismiss = onKeep,
                onConfirm = onStartOver,
            )
        },
    )
}
