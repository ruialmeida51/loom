package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.card_description
import com.eyther.lumbridge.games.duststorm.generated.resources.title
import com.eyther.lumbridge.games.duststorm.presentation.board.drawCover
import org.jetbrains.compose.resources.stringResource

private val CardArea = PlayArea(top = 8f, bottom = 184f)
private const val STORM_SPRITES = "files/sprites/storm.txt"

/** The way into this game from the Games page. */
@Composable
fun DustStormCard(onClick: () -> Unit) {
    val sprites = rememberStormSprites()
    GameCard(
        modifier = Modifier.testTag("open_dust_storm"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
        forOlder = true,
    ) { modifier ->
        BoardPicture(modifier = modifier, playArea = CardArea) { area ->
            if (sprites != null) {
                drawCover(area = area, hero = StormHeroDomain.MOSS, sprites = sprites)
            }
        }
    }
}

@Composable
internal fun rememberStormSprites(): SpriteSheet? =
    rememberSpriteSheet(file = STORM_SPRITES, read = Res::readBytes)
