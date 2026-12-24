package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.board.TownLayer
import com.eyther.lumbridge.games.catrunner.presentation.board.look
import com.eyther.lumbridge.games.catrunner.presentation.theme.DistrictLook
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private val PictureArea = PlayArea(top = 0f, bottom = 190f)
private const val LEFT_ROOF_ENDS = 266f
private const val RIGHT_ROOF_STARTS = 322f

/** The cat with a stolen fish, over the moon and away from the evidence. */
@Composable
internal fun RoofPicture(
    sprites: SpriteSheet?,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    modifier: Modifier = Modifier,
) {
    val town = remember { TownLayer(apart = 62f, lowest = 20f, varies = 70f, seed = 5) }
    val night = DistrictLook.OLD_TOWN.colours
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(night.top, Color(0xFF7A3A8A)),
                startY = area.top,
                endY = area.bottom,
            ),
            topLeft = area.topLeft,
            size = area.size,
        )
        drawCircle(
            color = Color(0xFFFFF1CC),
            radius = 62f,
            center = Offset(x = 250f, y = 82f),
        )
        with(town) {
            draw(
                area = area,
                skyline = DistrictLook.OLD_TOWN.skyline,
                ground = 176f,
                gone = 40f,
                colour = night.farTown,
                lit = Color(0xFFA8763F),
            )
        }
        drawRoof(left = area.left, right = LEFT_ROOF_ENDS, top = 156f, bottom = area.bottom)
        drawRoof(left = RIGHT_ROOF_STARTS, right = area.right, top = 144f, area.bottom)
        if (sprites == null) return@BoardPicture
        drawSprite(sprite = sprites["loot_vase"], at = Offset(x = 40f, y = 156f))
        drawSprite(sprite = sprites["loot_pumpkin"], at = Offset(x = 76f, y = 156f))
        drawSprite(sprite = sprites["loot_urn"], at = Offset(x = 116f, y = 150f), turn = 34f)
        with(CatDrawing(sprites)) {
            draw(
                at = Offset(x = 228f, y = 120f),
                scale = 1.7f,
                pose = CatPose(
                    stride = 0.4f,
                    inAir = true,
                    fall = -260f,
                    look = runner.look,
                    worn = worn,
                    hasFish = true,
                ),
            )
        }
    }
}

private fun DrawScope.drawRoof(left: Float, right: Float, top: Float, bottom: Float) {
    val night = DistrictLook.OLD_TOWN.colours
    drawRect(
        color = night.roof,
        topLeft = Offset(x = left, y = top),
        size = Size(width = right - left, height = bottom - top),
    )
    drawRect(
        color = night.trim,
        topLeft = Offset(x = left - 4, y = top),
        size = Size(width = right - left + 8, height = 5f),
    )
}
