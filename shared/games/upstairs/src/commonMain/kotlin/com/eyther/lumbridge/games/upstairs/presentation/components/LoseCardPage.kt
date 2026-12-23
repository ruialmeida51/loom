package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.lose_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LoseCardPage(
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onCardLost: (index: Int) -> Unit,
    onNeverMind: () -> Unit,
) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.lose_title),
        text = null,
        actions = { NeverMind(onNeverMind) },
    ) {
        climb.deck.forEachIndexed { index, card ->
            CardRow(card = card, sprites = sprites, onClick = { onCardLost(index) })
        }
    }
}
