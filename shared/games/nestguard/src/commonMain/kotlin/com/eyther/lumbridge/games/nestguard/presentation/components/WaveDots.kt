package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.presentation.board.ReadyColour

private val DotHeight = 6.dp
private const val BOSS_DOT = 1.8f

/** Ten waves to a room, or ten floors to a landing. The last one brings a boss. */
@Composable
internal fun WaveDots(wave: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        for (dot in 1..NestTuning.WAVES) {
            val boss = dot == NestTuning.WAVES
            Box(
                Modifier
                    .weight(if (boss) BOSS_DOT else 1f)
                    .height(DotHeight)
                    .background(
                        color = when {
                            dot < wave -> LoomColors.action
                            dot == wave -> ReadyColour
                            boss -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
}
