package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TrimDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.any_suit
import com.eyther.lumbridge.games.upstairs.generated.resources.card_name
import com.eyther.lumbridge.games.upstairs.generated.resources.card_trimmed
import org.jetbrains.compose.resources.stringResource

/** Seven of Spike, and what was done to it. */
@Composable
internal fun cardName(card: CardDomain): String {
    val name = stringResource(
        Res.string.card_name,
        stringResource(card.rank.words.name),
        stringResource(card.suit.words.name),
    )
    val trim = card.trim ?: return name
    return stringResource(Res.string.card_trimmed, name, stringResource(trim.words.name))
}

@Composable
internal fun trimDoes(trim: TrimDomain): String {
    val gain = StairsTuning.gain(trim)
    return stringResource(trim.words.does, amount(gain))
}

@Composable
private fun amount(gain: GainDomain): String = if (gain.times == WHOLE) {
    (gain.points + gain.multiplier + gain.buttons).toString()
} else {
    hundredths(wholeNumber(gain.times))
}

/** What a guard does. @param ignored the suit it does not see, when that is what it does. */
@Composable
internal fun ruleDoes(rule: RuleDomain, ignored: HeroDomain?): String {
    val suit = ignored?.let { stringResource(it.words.name) }.orEmpty()
    return stringResource(rule.words.does, suit)
}

/** The same for a stair further up, where nobody knows yet which suit it will be. */
@Composable
internal fun ruleAhead(rule: RuleDomain): String =
    stringResource(rule.words.does, stringResource(Res.string.any_suit))
