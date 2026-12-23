package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.FighterDomain
import com.eyther.lumbridge.games.shedwar.domain.model.RoleDomain
import com.eyther.lumbridge.games.shedwar.presentation.board.BackdropDrawing
import com.eyther.lumbridge.games.shedwar.presentation.board.Garden
import com.eyther.lumbridge.games.shedwar.presentation.board.shed
import com.eyther.lumbridge.games.shedwar.presentation.board.sprite

private val PictureArea = PlayArea(top = 176f, bottom = 356f)
private const val PICTURE_WIDTH = 390f

/** Both sheds, everybody who wants the ladder, and the ladder. */
@Composable
internal fun GardenPicture(sprites: SpriteSheet, age: AgeDomain, modifier: Modifier = Modifier) {
    val backdrop = remember(sprites) { BackdropDrawing(sprites) }
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        with(backdrop) { draw(age = age, area = area, look = PICTURE_WIDTH / 2, seconds = 0f) }
        drawGarden(sprites = sprites, age = age)
    }
}

private fun DrawScope.drawGarden(sprites: SpriteSheet, age: AgeDomain) {
    val y = Garden.SHED_Y + 4
    drawSprite(sprite = sprites[age.shed], at = Offset(x = 46f, y = y), scale = 1.1f)
    drawSprite(sprite = sprites[age.shed], at = Offset(x = 344f, y = y), scale = 1.1f, flip = true)
    drawSprite(sprite = sprites["ladder"], at = Offset(x = 195f, y = 296f), scale = 1.25f)
    drawSprite(sprite = sprites["bram"], at = Offset(x = 24f, y = y + 11), scale = 0.45f)
    drawSprite(sprite = sprites["gnome"], at = Offset(x = 367f, y = y + 11), scale = 0.55f)
    RoleDomain.entries.forEachIndexed { index, role ->
        val sprite = sprites[FighterDomain.of(age = age, role = role).sprite]
        val x = 162f - index * 30
        drawSprite(sprite = sprite, at = Offset(x = x, y = 306f))
        drawSprite(sprite = sprite, at = Offset(x = PICTURE_WIDTH - x, y = 306f), flip = true)
    }
}
