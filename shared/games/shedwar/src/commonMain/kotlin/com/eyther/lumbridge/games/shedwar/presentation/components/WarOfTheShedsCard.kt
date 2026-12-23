package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.card_description
import com.eyther.lumbridge.games.shedwar.generated.resources.title
import com.eyther.lumbridge.games.shedwar.presentation.board.SPRITES
import org.jetbrains.compose.resources.stringResource

/** The way into this game from the Games page. */
@Composable
fun WarOfTheShedsCard(onClick: () -> Unit) {
    val sprites = rememberSpriteSheet(file = SPRITES, read = Res::readBytes)
    GameCard(
        modifier = Modifier.testTag("open_war_of_the_sheds"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
    ) { modifier ->
        if (sprites != null) {
            GardenPicture(modifier = modifier, sprites = sprites, age = AgeDomain.PAWS)
        } else {
            Box(modifier)
        }
    }
}
