package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.board.rememberDriftSeconds
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain

/** The time for a finish that moves. It stands still for everything else, which costs nothing. */
@Composable
internal fun rememberFinishSeconds(finish: FinishDomain?): () -> Float {
    if (finish == null || finish == FinishDomain.SEE_THROUGH) return { 0f }
    val seconds = rememberDriftSeconds()
    return { seconds.value }
}
