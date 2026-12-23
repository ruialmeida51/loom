package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.go_back
import com.eyther.lumbridge.games.nestguard.generated.resources.go_up
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs_best
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs_new
import org.jetbrains.compose.resources.stringResource

/** @param best null until somebody has been up there. */
@Composable
internal fun StairsCard(best: Int?, climbing: Boolean, onStairs: () -> Unit) {
    LoomCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.stairs),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (best == null) {
                        stringResource(Res.string.stairs_new)
                    } else {
                        stringResource(Res.string.stairs_best, best)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomButton(
                modifier = Modifier.testTag("nest_stairs"),
                text = stringResource(
                    if (climbing) Res.string.go_back else Res.string.go_up,
                ),
                onClick = onStairs,
                compact = true,
            )
        }
    }
}
