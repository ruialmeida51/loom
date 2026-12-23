package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.cards_count
import com.eyther.lumbridge.games.upstairs.generated.resources.close
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DeckPage(climb: ClimbDomain, sprites: SpriteSheet, onClose: () -> Unit) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.cards_count, climb.deck.size),
        text = null,
        actions = {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_cards_close"),
                text = stringResource(Res.string.close),
                onClick = onClose,
            )
        },
    ) {
        for (card in climb.deck) CardRow(card = card, sprites = sprites)
    }
}
