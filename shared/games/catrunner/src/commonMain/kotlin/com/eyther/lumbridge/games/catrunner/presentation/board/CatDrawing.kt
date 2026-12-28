package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSprite
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels

// Where the loot hangs, from the top of its head.
private val Mouth = Offset(x = 13f, y = 24f)

/** One of the cats, with whatever it has on. */
internal class CatDrawing(
    private val sheet: PixelSheet,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
) {
    private val poses = CatPose.entries.associateWith { pose ->
        List(pose.frames) { frame -> sheet["${runner.spriteName}_${pose.name.lowercase()}$frame"] }
    }
    private val hat = worn?.let { sheet[it.spriteName] }

    /**
     * @param at where its feet are.
     * @param carries what it has in its mouth, and [swings] how far that has been thrown up.
     */
    fun DrawScope.draw(
        at: Offset,
        pose: CatPose,
        frame: Int = 0,
        scale: Float = PIXEL,
        alpha: Float = 1f,
        carries: LootDomain? = null,
        swings: Float = 0f,
    ) {
        val sprite = poses.getValue(pose)[frame]
        val head = at + sprite.headFromFeet() * scale
        if (carries != null) {
            drawPixels(
                sheet = sheet,
                sprite = sheet[carries.spriteName],
                at = head + (Mouth - Offset(x = 0f, y = swings)) * scale,
                scale = scale,
                turn = swings * 2,
            )
        }
        drawPixels(sheet = sheet, sprite = sprite, at = at, scale = scale, alpha = alpha)
        if (hat != null) {
            drawPixels(sheet = sheet, sprite = hat, at = head, scale = scale, alpha = alpha)
        }
    }

    private fun PixelSprite.headFromFeet(): Offset {
        val between = mark - anchor
        return Offset(x = between.x.toFloat(), y = between.y.toFloat())
    }
}
