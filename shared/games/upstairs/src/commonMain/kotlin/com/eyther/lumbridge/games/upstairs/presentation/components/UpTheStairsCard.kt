package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.sprites.rememberCast
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_description
import com.eyther.lumbridge.games.upstairs.generated.resources.title
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.board.wallColours
import org.jetbrains.compose.resources.stringResource

private val CardArea = PlayArea(top = 4f, bottom = 168f)

/** The way into this game from the Games page. */
@Composable
fun UpTheStairsCard(onClick: () -> Unit) {
    val cast = rememberCast()
    GameCard(
        modifier = Modifier.testTag("open_up_the_stairs"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
        forOlder = true,
    ) { modifier ->
        BoardPicture(modifier = modifier, playArea = CardArea) { area ->
            drawRect(
                color = wallColours(floor = 0).wall,
                topLeft = area.topLeft,
                size = area.size,
            )
            drawSteps(area)
            drawWatcher(Offset(x = 352f, y = 24f))
            if (cast != null) {
                drawSprite(
                    sprite = cast[HeroDomain.WICK.picture.sprite],
                    at = Offset(x = 78f, y = 116f),
                    scale = 1.7f,
                )
            }
        }
    }
}
