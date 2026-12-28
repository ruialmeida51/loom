package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.upstairs.presentation.board.StairsStage
import kotlinx.coroutines.flow.first

private const val NANOS = 1_000_000_000f
private const val LONGEST_FRAME = 0.05f

/** Draws what flies about, over everything else. */
@Composable
internal fun StageLayer(stage: StairsStage, modifier: Modifier = Modifier) {
    LaunchedEffect(stage) {
        while (true) {
            snapshotFlow { stage.isBusy }.first { it }
            var before = withFrameNanos { it }
            while (stage.isBusy) {
                val now = withFrameNanos { it }
                stage.onFrame(((now - before) / NANOS).coerceAtMost(LONGEST_FRAME))
                before = now
            }
        }
    }
    Canvas(modifier) { with(stage) { draw() } }
}
