package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.pandulapeter.kubriko.actor.traits.Dynamic
import com.pandulapeter.kubriko.actor.traits.Overlay

private const val MILLIS = 1000f
private const val LONGEST_FRAME = 0.05f

/** Plays a scene inside the engine. */
internal class SceneActor(
    private val scene: () -> GameScene,
    private val frame: DrawScope.() -> BoardFrame,
) : Dynamic, Overlay {

    override fun update(deltaTimeInMilliseconds: Int) {
        scene().onFrame((deltaTimeInMilliseconds / MILLIS).coerceAtMost(LONGEST_FRAME))
    }

    override fun DrawScope.drawToViewport() {
        val frame = frame()
        withTransform(transformBlock = frame::place) {
            with(scene()) { draw(frame.area) }
        }
    }
}
