package com.eyther.lumbridge.games.tidyup.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.ThingDomain
import com.eyther.lumbridge.games.tidyup.presentation.board.ThingDrawing
import com.eyther.lumbridge.games.tidyup.presentation.theme.CandleGlow
import com.eyther.lumbridge.games.tidyup.presentation.theme.DeepWood
import com.eyther.lumbridge.games.tidyup.presentation.theme.InkColour

private val PictureArea = PlayArea(top = 0f, bottom = 180f)
private const val SHELF_TOP = 150f

/** A tidy shelf by candlelight, with a little of everything. */
@Composable
internal fun ParlourPicture(sprites: SpriteSheet?, modifier: Modifier = Modifier) {
    BoardPicture(modifier = modifier, playArea = PictureArea) { area ->
        drawRect(color = DeepWood, topLeft = area.topLeft, size = area.size)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(CandleGlow.copy(alpha = 0.6f), Color.Transparent),
                center = Offset(x = 195f, y = 60f),
                radius = 240f,
            ),
            topLeft = area.topLeft,
            size = area.size,
        )
        drawRect(
            color = Color(0xFF3F6353),
            topLeft = Offset(x = area.left, y = SHELF_TOP),
            size = Size(width = area.width, height = area.bottom - SHELF_TOP),
        )
        drawLine(
            color = InkColour,
            start = Offset(x = area.left, y = SHELF_TOP),
            end = Offset(x = area.right, y = SHELF_TOP),
            strokeWidth = 2f,
        )
        if (sprites != null) {
            with(ThingDrawing(sprites)) {
                for ((x, thing) in OnShow) {
                    draw(
                        thing = thing,
                        at = Offset(x = x, y = SHELF_TOP),
                        seconds = 0f,
                        lit = 1f,
                    )
                }
            }
        }
    }
}

private val OnShow = listOf(
    34f to onShow(ThingDomain.POTION, rank = 3, look = 0, home = 2),
    82f to onShow(ThingDomain.BOTTLE, rank = 5, look = 0, home = 0),
    122f to onShow(ThingDomain.CAT, rank = 0),
    156f to onShow(ThingDomain.GHOST, rank = 3),
    202f to onShow(ThingDomain.ROBOT, rank = 5),
    246f to onShow(ThingDomain.CANDLE, rank = 2),
    276f to onShow(ThingDomain.CANDLE, rank = 6),
    338f to onShow(ThingDomain.PICTURE, rank = 0, look = 1).copy(tilt = 8f),
)

private fun onShow(kind: ThingDomain, rank: Int, look: Int = 5, home: Int = 3) =
    StoodThingDomain(
        id = rank,
        kind = kind,
        home = home,
        rank = rank,
        of = 7,
        look = look,
        shade = 1,
    )
