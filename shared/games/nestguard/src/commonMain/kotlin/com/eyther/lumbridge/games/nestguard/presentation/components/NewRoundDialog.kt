package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DialogActions
import com.eyther.lumbridge.games.nestguard.domain.model.NestRunDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.new_round_keep
import com.eyther.lumbridge.games.nestguard.generated.resources.new_round_start
import com.eyther.lumbridge.games.nestguard.generated.resources.new_round_text
import com.eyther.lumbridge.games.nestguard.generated.resources.new_round_title
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** Asks before a round that is still going on is dropped for another. */
@Composable
internal fun NewRoundDialog(run: NestRunDomain, onStart: () -> Unit, onKeep: () -> Unit) {
    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(Res.string.new_round_title)) },
        text = {
            Text(
                stringResource(
                    Res.string.new_round_text,
                    stringResource(run.place.nameText),
                    run.wavesCome + 1,
                ),
            )
        },
        onDismissRequest = onKeep,
        confirmButton = {
            DialogActions(
                confirmText = stringResource(Res.string.new_round_start),
                dismissText = stringResource(Res.string.new_round_keep),
                onConfirm = onStart,
                onDismiss = onKeep,
                destructive = true,
                confirmModifier = Modifier.testTag("nest_new_round"),
            )
        },
    )
}
