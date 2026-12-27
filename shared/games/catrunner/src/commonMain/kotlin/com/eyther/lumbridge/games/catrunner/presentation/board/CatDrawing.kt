package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels

private const val STRIDE = 8

/** One of the cats, with whatever it has on. */
internal class CatDrawing(
    private val sheet: PixelSheet,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
) {
    private val run = List(STRIDE) { frame -> sheet["${runner.spriteName}_run$frame"] }
    private val poses = (CatPose.entries - CatPose.RUN).associateWith { pose ->
        sheet["${runner.spriteName}_${pose.name.lowercase()}"]
    }
    private val hat = worn?.let { sheet[it.spriteName] }

    /**
     * @param at where its feet are.
     * @param frame which part of a stride it is in, for one that runs.
     */
    fun DrawScope.draw(
        at: Offset,
        pose: CatPose,
        frame: Int = 0,
        scale: Float = PIXEL,
        alpha: Float = 1f,
    ) {
        val sprite = if (pose == CatPose.RUN) run[frame] else poses.getValue(pose)
        drawPixels(sheet = sheet, sprite = sprite, at = at, scale = scale, alpha = alpha)
        if (hat != null) {
            val head = at + sprite.headFromFeet() * scale
            drawPixels(sheet = sheet, sprite = hat, at = head, scale = scale, alpha = alpha)
        }
    }

    private fun PixelSprite.headFromFeet(): Offset {
        val between = mark - anchor
        return Offset(x = between.x.toFloat(), y = between.y.toFloat())
    }
}
