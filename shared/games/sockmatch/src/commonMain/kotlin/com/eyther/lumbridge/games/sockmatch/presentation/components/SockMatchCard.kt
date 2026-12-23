package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.card_description
import com.eyther.lumbridge.games.sockmatch.generated.resources.title
import com.eyther.lumbridge.games.sockmatch.presentation.board.SOCK_SPRITES
import org.jetbrains.compose.resources.stringResource

/** The way into this game from the Games page. */
@Composable
fun SockMatchCard(onClick: () -> Unit) {
    val sprites = rememberSpriteSheet(file = SOCK_SPRITES, read = Res::readBytes)
    GameCard(
        modifier = Modifier.testTag("open_sock_match"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
    ) { modifier -> LaunderettePicture(modifier = modifier, sprites = sprites) }
}
