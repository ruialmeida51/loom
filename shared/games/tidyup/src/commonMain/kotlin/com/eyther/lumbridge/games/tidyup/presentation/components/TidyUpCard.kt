package com.eyther.lumbridge.games.tidyup.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.rememberSpriteSheet
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.generated.resources.card_description
import com.eyther.lumbridge.games.tidyup.generated.resources.title
import com.eyther.lumbridge.games.tidyup.presentation.board.TIDY_SPRITES
import org.jetbrains.compose.resources.stringResource

/** The way into this game from the Games page. */
@Composable
fun TidyUpCard(onClick: () -> Unit) {
    val sprites = rememberSpriteSheet(file = TIDY_SPRITES, read = Res::readBytes)
    GameCard(
        modifier = Modifier.testTag("open_tidy_up"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
    ) { modifier -> ParlourPicture(modifier = modifier, sprites = sprites) }
}
