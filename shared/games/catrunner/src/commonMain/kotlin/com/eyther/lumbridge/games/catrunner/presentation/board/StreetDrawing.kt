package com.eyther.lumbridge.games.catrunner.presentation.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.common.presentation.effects.BoardLetters

private const val STALL_X = 38f
private const val STALL_WIDE = 34f
private const val LOOT_X = 55f
private const val SIGN_UP = 46f
private const val SIGN_TEXT_DOWN = 14f
private const val SIGN_LETTERS = 17f
private const val SIGN_WIDTH = 82f

private val StallColour = Color(0xFFB8763F)
private val StallLight = Color(0xFFE8A861)
private val LegColour = Color(0xFF4A3550)
private val SignInk = Color(0xFF4A2F38)

/** The fishmonger's stall, where a level starts, and what the signs say in the first one. */
internal class StreetDrawing(
    private val run: EscapeRun,
    private val pictures: RunPictures,
    private val letters: BoardLetters,
    private val shouts: () -> RunShouts,
) {
    fun DrawScope.drawStall(camera: RunCamera) {
        val waits = run.phase == RunPhaseDomain.READY || run.phase == RunPhaseDomain.GRABBING
        if (!waits) return
        val at = camera.spot(x = STALL_X, height = FeelTuning.STALL_TOP)
        drawBlock(at, across = 4f, down = 4f, wide = 3f, high = 10f, LegColour)
        drawBlock(at, across = STALL_WIDE - 7, down = 4f, wide = 3f, high = 10f, LegColour)
        drawBlock(at, across = 0f, down = 0f, wide = STALL_WIDE, high = 4f, StallColour)
        drawBlock(at, across = 0f, down = 0f, wide = STALL_WIDE, high = 1f, StallLight)
        with(pictures) {
            draw(
                name = run.level.loot.spriteName,
                at = camera.spot(x = LOOT_X, height = FeelTuning.STALL_TOP),
            )
        }
    }

    fun DrawScope.drawSigns(camera: RunCamera, area: Rect) {
        for (sign in run.level.signs) {
            val at = camera.spot(x = sign.x, height = sign.height - SIGN_UP)
            if (at.x < area.left - SIGN_WIDTH || at.x > area.right + SIGN_WIDTH) continue
            with(pictures) { draw(name = "sign", at = at) }
            with(letters) {
                write(
                    text = shouts().lessons.getValue(sign.lesson),
                    at = at + Offset(x = 0f, y = SIGN_TEXT_DOWN * PIXEL),
                    size = SIGN_LETTERS,
                    colour = SignInk,
                    width = SIGN_WIDTH * PIXEL,
                )
            }
        }
    }
}
