package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.card_description
import com.eyther.lumbridge.games.buttonbox.generated.resources.title
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.rememberPixelSheet
import org.jetbrains.compose.resources.stringResource

private val CardArea = PlayArea(top = 0f, bottom = 192f)
internal const val BOX_SPRITES = "files/pixels/box"

/** The way into this game from the Games page. */
@Composable
fun ButtonBoxCard(onClick: () -> Unit) {
    val sprites = rememberBoxSprites()
    GameCard(
        modifier = Modifier.testTag("open_button_box"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
    ) { modifier ->
        BoardPicture(modifier = modifier, playArea = CardArea) { area ->
            if (sprites != null) drawSewingBox(area = area, sprites = sprites)
        }
    }
}

@Composable
internal fun rememberBoxSprites(): PixelSheet? =
    rememberPixelSheet(file = BOX_SPRITES, read = Res::readBytes)
