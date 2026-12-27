package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import org.jetbrains.compose.resources.stringResource

/** What a treat does, with how many cards it is used on or whatever else it counts. */
@Composable
internal fun treatDoes(treat: TreatDomain): String {
    val numbers: Array<Any> = when (val effect = treat.effect) {
        is TreatEffectDomain.DoublesButtons -> arrayOf(effect.most)
        is TreatEffectDomain.PaysForCharms -> arrayOf(effect.most)
        is TreatEffectDomain.GivesHands -> arrayOf(effect.hands)
        is TreatEffectDomain.GivesTreats -> arrayOf(effect.treats)
        is TreatEffectDomain.MayFinishCharm -> arrayOf(effect.chance)
        is TreatEffectDomain.Practises -> arrayOf(effect.kinds)
        is TreatEffectDomain.Copies -> arrayOf(effect.times)
        is TreatEffectDomain.Burns -> arrayOf(effect.held, effect.buttons)
        is TreatEffectDomain.DressesUp -> arrayOf(effect.faces)
        else -> arrayOf(effect.cards)
    }
    return stringResource(treat.words.does, *numbers)
}
