package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.effects
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CardEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_cactus_hug_sharp
import com.eyther.lumbridge.games.upstairs.generated.resources.card_long_stare_sharp
import com.eyther.lumbridge.games.upstairs.generated.resources.card_odd_pair_sharp
import com.eyther.lumbridge.games.upstairs.generated.resources.card_once
import com.eyther.lumbridge.games.upstairs.generated.resources.card_sharp
import com.eyther.lumbridge.games.upstairs.generated.resources.card_tidy_hand_sharp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** The name on the card. A sharpened one carries a plus. */
@Composable
internal fun HeldCardDomain.name(): String {
    val name = stringResource(card.nameText)
    return if (sharp) stringResource(Res.string.card_sharp, name) else name
}

/** What the card does, with the numbers it has now. */
@Composable
internal fun HeldCardDomain.does(): String {
    val numbers = card.effects.flatMap { it.numbers(this) }
    return stringResource(if (sharp) card.sharpText else card.doesText, *numbers.toTypedArray())
}

/** What the card does, for a list where there is room to say it is gone after one play. */
@Composable
internal fun HeldCardDomain.fullText(): String {
    val does = does()
    return if (card.once) stringResource(Res.string.card_once, does) else does
}

private fun CardEffectDomain.numbers(card: HeldCardDomain): List<Int> = when (this) {
    is CardEffectDomain.Hit -> listOf(strength.of(card), times.of(card))
    is CardEffectDomain.HitAtRandom -> listOf(strength.of(card), times.of(card))
    else -> listOf(strength.of(card))
}

private val CardDomain.sharpText: StringResource
    get() = when (this) {
        CardDomain.CACTUS_HUG -> Res.string.card_cactus_hug_sharp
        CardDomain.LONG_STARE -> Res.string.card_long_stare_sharp
        CardDomain.TIDY_HAND -> Res.string.card_tidy_hand_sharp
        CardDomain.ODD_PAIR -> Res.string.card_odd_pair_sharp
        else -> doesText
    }
