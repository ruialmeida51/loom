package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_kind
import com.eyther.lumbridge.games.upstairs.presentation.board.colours
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.fullText
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

/** A card in a list, with room for everything it says. */
@Composable
internal fun CardRow(
    card: HeldCardDomain,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
    end: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val suit = card.card.suit
    HouseRow(
        modifier = modifier,
        name = card.name(),
        text = card.fullText(),
        picture = {
            DrawnPicture(
                sprites = sprites,
                picture = card.card.picture,
                tile = suit.colours.card,
            )
        },
        tag = stringResource(
            Res.string.card_kind,
            stringResource(suit.nameText),
            card.card.steam,
        ),
        tagColour = suit.colours.bright,
        end = end,
        enabled = enabled,
        onClick = onClick,
    )
}
