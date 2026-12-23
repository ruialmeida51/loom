package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.sprites.rememberCast
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.card_description
import com.eyther.lumbridge.games.nestguard.generated.resources.title
import com.eyther.lumbridge.games.nestguard.presentation.board.drawHero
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
            drawRect(color = Color(0xFF8FB7B0), topLeft = area.topLeft, size = area.size)
            drawRect(
                color = Color(0xFFF3E3CC),
                topLeft = Offset(x = area.left, y = 138f),
                size = Size(width = area.width, height = area.bottom - 138),
            )
            if (cast != null) drawEveryone(cast)
        }
    }
}

private fun DrawScope.drawEveryone(cast: SpriteSheet) {
    HeroDomain.entries.forEachIndexed { index, hero ->
        drawHero(
            sprites = cast,
            hero = hero,
            at = Offset(x = 44f + index * 54, y = 122f),
            scale = 1.5f,
        )
    }
    drawSprite(sprite = cast["bunny"], at = Offset(x = 268f, y = 140f), scale = 1.3f)
    drawSprite(sprite = cast["duke"], at = Offset(x = 330f, y = 104f), scale = 1.8f)
}
