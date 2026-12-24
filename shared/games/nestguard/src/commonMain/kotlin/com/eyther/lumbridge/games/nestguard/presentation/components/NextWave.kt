package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.first_wave
import com.eyther.lumbridge.games.nestguard.generated.resources.first_wave_text
import com.eyther.lumbridge.games.nestguard.generated.resources.last_wave
import com.eyther.lumbridge.games.nestguard.generated.resources.last_wave_text
import com.eyther.lumbridge.games.nestguard.generated.resources.next_bonus
import com.eyther.lumbridge.games.nestguard.generated.resources.next_wave_now
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance
import org.jetbrains.compose.resources.stringResource

/** Lets the next wave in before its time, which pays. */
@Composable
internal fun NextWave(glance: NestGlance, onNextWave: () -> Unit, modifier: Modifier = Modifier) {
    val first = glance.wavesCome == 0
    // Nothing hurries whoever has just come back to a round.
    val waiting = glance.early == 0
    val last = glance.wavesCome == glance.waves
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (last) {
            Text(
                text = stringResource(Res.string.last_wave),
                style = MaterialTheme.typography.titleMedium,
            )
        } else {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("nest_next_wave"),
                text = stringResource(
                    if (first) Res.string.first_wave else Res.string.next_wave_now,
                ),
                onClick = onNextWave,
                compact = true,
            )
        }
        Text(
            text = when {
                last -> stringResource(Res.string.last_wave_text)
                waiting -> stringResource(Res.string.first_wave_text)
                else -> stringResource(Res.string.next_bonus, glance.early)
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
