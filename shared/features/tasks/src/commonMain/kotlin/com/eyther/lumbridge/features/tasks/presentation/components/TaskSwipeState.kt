package com.eyther.lumbridge.features.tasks.presentation.components

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val SETTLE_DURATION_MILLIS = 160

/** How far a row has been pulled towards its Delete, in pixels. */
@Stable
internal class TaskSwipeState(private val scope: CoroutineScope) {

    var distance: Float by mutableFloatStateOf(0f)
        private set

    private var animation: Job? = null

    fun onStart() {
        animation?.cancel()
    }

    fun onDrag(amount: Float, width: Float) {
        distance = (distance + amount).coerceIn(0f, width)
    }

    /** Lets go: past [threshold] the row leaves and [onDelete] follows, otherwise it returns. */
    fun onFinish(threshold: Float, width: Float, onDelete: () -> Unit) {
        val deletes = distance >= threshold
        animation = scope.launch {
            if (deletes) {
                settle(width)
                onDelete()
            }
            settle(0f)
        }
    }

    fun onCancel() {
        animation?.cancel()
        animation = scope.launch { settle(0f) }
    }

    private suspend fun settle(target: Float) {
        animate(
            initialValue = distance,
            targetValue = target,
            animationSpec = tween(SETTLE_DURATION_MILLIS),
        ) { value, _ ->
            distance = value
        }
    }
}
