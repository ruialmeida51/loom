package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.example

/** Five cards that make a hand of [kind]. Those that do not count are dim. */
@Composable
internal fun ExampleHand(
    kind: HandKindDomain,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
    width: Dp = 34.dp,
) {
    val example = kind.example
    Row(
        modifier = modifier.clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        example.cards.forEachIndexed { index, card ->
            CardFace(
                card = card,
                width = width,
                sprites = sprites,
                ignored = index >= example.counts,
            )
        }
    }
}
