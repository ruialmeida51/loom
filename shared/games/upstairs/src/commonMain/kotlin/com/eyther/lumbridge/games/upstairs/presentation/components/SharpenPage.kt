package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.sharpen_text
import com.eyther.lumbridge.games.upstairs.generated.resources.sharpen_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SharpenPage(
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onSharpened: (index: Int) -> Unit,
    onNeverMind: () -> Unit,
) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.sharpen_title),
        text = stringResource(Res.string.sharpen_text),
        actions = { NeverMind(onNeverMind) },
    ) {
        climb.deck.forEachIndexed { index, card ->
            if (!card.canSharpen) return@forEachIndexed
            CardRow(
                card = card.copy(sharp = true),
                sprites = sprites,
                onClick = { onSharpened(index) },
            )
        }
    }
}
