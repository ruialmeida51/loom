package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.isHidden
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_worth
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.hidden_card
import com.eyther.lumbridge.games.upstairs.generated.resources.hidden_card_text
import com.eyther.lumbridge.games.upstairs.presentation.text.Words
import com.eyther.lumbridge.games.upstairs.presentation.text.cardName
import com.eyther.lumbridge.games.upstairs.presentation.text.trimDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CardSheet(
    climb: ClimbDomain,
    card: CardDomain,
    sprites: PixelSheet,
    onClose: () -> Unit,
) {
    val hidden = climb.isHidden(card)
    HouseSheet(
        title = if (hidden) stringResource(Res.string.hidden_card) else cardName(card),
        onClose = onClose,
        picture = {
            CardFace(card = card, width = SheetPicture, sprites = sprites, hidden = hidden)
        },
    ) {
        if (hidden) SheetText(stringResource(Res.string.hidden_card_text)) else CardWords(card)
    }
}

/** What a card is worth, and what was done to it. */
@Composable
internal fun CardWords(card: CardDomain) {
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
    card.finish?.let { NamedText(it.words) }
    card.wax?.let { NamedText(it.words) }
}

/** A name and what it means, in one sentence. */
@Composable
internal fun NamedText(words: Words) = SheetText(
    stringResource(
        Res.string.charm_spoken,
        stringResource(words.name),
        stringResource(words.does),
    ),
)
