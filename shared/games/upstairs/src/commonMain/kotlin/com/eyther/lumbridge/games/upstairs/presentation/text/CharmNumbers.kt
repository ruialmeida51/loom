package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.CharmRules
import com.eyther.lumbridge.games.upstairs.domain.climb.amount
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmEffectDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber
import com.eyther.lumbridge.games.upstairs.domain.rules
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun charmDoes(charm: CharmDomain): String =
    stringResource(charm.words.does, *numbers(charm.rules))

@Composable
internal fun charmTag(charm: CharmDomain): String =
    stringResource(charm.words.tag, *numbers(charm.rules))

/** The numbers in the words of a charm, in the order they come up there. */
@Composable
private fun numbers(rules: CharmRules): Array<String> = when (val effect = rules.effect) {
    is CharmEffectDomain.EachCounted ->
        gains(effect.gain) + listOf(effect.chance.toString()).filter { effect.chance > 1 }
    is CharmEffectDomain.EachHeld -> gains(effect.gain)
    is CharmEffectDomain.LowestHeld -> arrayOf(effect.times.toString())
    is CharmEffectDomain.WholeHand -> when {
        rules.crumbles -> gains(effect.gain.many(rules.starts))
        effect.per == PerDomain.HAND -> gains(effect.gain)
        else -> gains(effect.gain.copy(times = effect.gain.times - WHOLE), nothing = 0)
    }
    is CharmEffectDomain.AnyMultiplier -> arrayOf(effect.most.toString())
    is CharmEffectDomain.CountAgain -> arrayOf(effect.times.toString())
    is CharmEffectDomain.Teaches -> arrayOf(effect.points.toString())
    is CharmEffectDomain.AfterStair -> arrayOf(effect.buttons.toString())
    is CharmEffectDomain.WorthMore -> arrayOf(effect.each.toString())
    is CharmEffectDomain.Bends -> arrayOf(effect.amount.toString())
    is CharmEffectDomain.HeldAgain -> arrayOf(effect.times.toString())
    is CharmEffectDomain.MayPractise -> arrayOf(effect.chance.toString())
    is CharmEffectDomain.BringsTreats -> arrayOf(effect.treats.toString())
    is CharmEffectDomain.TrimsFaces, is CharmEffectDomain.CopiesNext,
    is CharmEffectDomain.CopiesFirst -> emptyArray()
}

// Only what there is some of: points, multiplier, times and buttons.
@Composable
private fun gains(gain: GainDomain, nothing: Int = WHOLE): Array<String> {
    val times = hundredths(wholeNumber(gain.times))
    return buildList {
        if (gain.points != 0) add(gain.points.toString())
        if (gain.multiplier != 0) add(gain.multiplier.toString())
        if (gain.times != nothing) add(times)
        if (gain.buttons != 0) add(gain.buttons.toString())
    }.toTypedArray()
}
