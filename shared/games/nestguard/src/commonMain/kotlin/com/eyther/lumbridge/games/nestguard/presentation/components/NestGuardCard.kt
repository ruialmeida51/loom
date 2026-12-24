package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.sprites.rememberCast
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.card_description
import com.eyther.lumbridge.games.nestguard.generated.resources.title
import com.eyther.lumbridge.games.nestguard.presentation.board.colour
import com.eyther.lumbridge.games.nestguard.presentation.board.colours
import com.eyther.lumbridge.games.nestguard.presentation.board.drawHelper
import org.jetbrains.compose.resources.stringResource

private val CardArea = PlayArea(top = 20f, bottom = 180f)

/** The way into this game from the Games page. */
@Composable
fun NestGuardCard(onClick: () -> Unit) {
    val cast = rememberCast()
    GameCard(
        modifier = Modifier.testTag("open_nest_guard"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
    ) { modifier ->
        BoardPicture(modifier = modifier, playArea = CardArea) { area ->
            drawFloor(area)
            if (cast != null) drawEveryone(cast)
        }
    }
}

// A bend of the path, with somebody on every side of it.
private fun DrawScope.drawFloor(area: Rect) {
    val colours = RoomDomain.KITCHEN.colours
    drawRect(color = colours.floor, topLeft = area.topLeft, size = area.size)
    val path = Path().apply {
        moveTo(x = area.left - 40, y = 66f)
        lineTo(x = 200f, y = 66f)
        quadraticTo(x1 = 236f, y1 = 66f, x2 = 236f, y2 = 100f)
        quadraticTo(x1 = 236f, y1 = 134f, x2 = 270f, y2 = 134f)
        lineTo(x = area.right + 40, y = 134f)
    }
    for ((colour, width) in listOf(colours.edge to 54f, colours.road to 46f)) {
        drawPath(path = path, color = colour, style = Stroke(width = width))
    }
}

private fun DrawScope.drawEveryone(cast: SpriteSheet) {
    val places = listOf(
        HelperDomain.MOSS to Offset(x = 62f, y = 134f),
        HelperDomain.PIP to Offset(x = 138f, y = 138f),
        HelperDomain.WICK to Offset(x = 296f, y = 70f),
        HelperDomain.BRAM to Offset(x = 352f, y = 66f),
    )
    for ((helper, at) in places) {
        drawHelper(sprites = cast, helper = helper, at = at, scale = 1.45f)
    }
    for (x in listOf(30f, 82f, 134f)) {
        drawSprite(sprite = cast["bunny"], at = Offset(x = x, y = 64f), scale = 1.1f)
    }
    drawSprite(sprite = cast["duke"], at = Offset(x = 198f, y = 60f), scale = 1.15f)
}
