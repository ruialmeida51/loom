package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.games.common.presentation.components.GameResults
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.enough
import com.eyther.lumbridge.games.sockmatch.generated.resources.lost_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.lost_title
import com.eyther.lumbridge.games.sockmatch.generated.resources.try_again
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val FALL_MILLIS = 700L

/** A full short line. The next try is one tap away. */
@Composable
internal fun LineFellCard(onTryAgain: () -> Unit, onLeave: () -> Unit) {
    var settled by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(FALL_MILLIS)
        settled = true
    }
    if (!settled) return
    GameResults(
        modifier = Modifier.testTag("sock_line_fell"),
        title = stringResource(Res.string.lost_title),
        text = stringResource(Res.string.lost_text),
        facts = emptyList(),
    ) {
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("sock_try_again"),
            text = stringResource(Res.string.try_again),
            onClick = onTryAgain,
        )
        LoomTonalButton(text = stringResource(Res.string.enough), onClick = onLeave)
    }
}
