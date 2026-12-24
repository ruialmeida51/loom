package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.isHidden
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_worth
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.hidden_card
import com.eyther.lumbridge.games.upstairs.generated.resources.hidden_card_text
import com.eyther.lumbridge.games.upstairs.presentation.text.cardName
import com.eyther.lumbridge.games.upstairs.presentation.text.trimDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CardSheet(
    climb: ClimbDomain,
    card: CardDomain,
    sprites: SpriteSheet,
    onClose: () -> Unit,
) {
    val hidden = climb.isHidden(card)
    HouseSheet(
        title = if (hidden) stringResource(Res.string.hidden_card) else cardName(card),
        onClose = onClose,
        picture = {
            CardFace(card = card, width = 72.dp, sprites = sprites, hidden = hidden)
        },
    ) {
        if (hidden) {
            SheetText(stringResource(Res.string.hidden_card_text))
            return@HouseSheet
        }
        val points = card.rank.points + card.learned
        SheetText(stringResource(Res.string.card_worth, points.toString()))
        card.trim?.let { trim ->
            SheetText(
                stringResource(
                    Res.string.charm_spoken,
                    stringResource(trim.words.name),
                    trimDoes(trim),
                ),
            )
        }
    }
}
