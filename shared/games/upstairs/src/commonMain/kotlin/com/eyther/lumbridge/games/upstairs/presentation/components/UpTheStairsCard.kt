package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.common.presentation.components.GameCard
import com.eyther.lumbridge.games.common.presentation.sprites.rememberPixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_description
import com.eyther.lumbridge.games.upstairs.generated.resources.title
import com.eyther.lumbridge.games.upstairs.presentation.navigation.STAIRS_SHEET
import org.jetbrains.compose.resources.stringResource

/** The way into this game from the Games page. */
@Composable
fun UpTheStairsCard(onClick: () -> Unit) {
    val sprites = rememberPixelSheet(file = STAIRS_SHEET, read = Res::readBytes)
    GameCard(
        modifier = Modifier.testTag("open_up_the_stairs"),
        title = stringResource(Res.string.title),
        description = stringResource(Res.string.card_description),
        onClick = onClick,
        forOlder = true,
    ) { modifier ->
        StaircasePicture(modifier = modifier, hero = HeroDomain.WICK, sprites = sprites)
    }
}
