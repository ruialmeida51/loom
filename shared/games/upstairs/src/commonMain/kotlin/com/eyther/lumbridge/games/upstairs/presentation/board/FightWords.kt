package com.eyther.lumbridge.games.upstairs.presentation.board

import com.eyther.lumbridge.games.upstairs.domain.model.FightLineDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.SuitDomain
import com.eyther.lumbridge.games.upstairs.domain.plan

private const val PLACE = "%1\$d"
private const val NAME_PLACE = "%1\$s"

/** What a card says. */
internal data class CardWords(val name: String, val does: String)

/** All the writing of a fight, looked up before it starts because a board cannot. */
internal class FightWords(
    private val words: Map<FightWord, String>,
    private val lines: Map<FightLineDomain, String>,
    private val suits: Map<SuitDomain, String>,
    private val cards: Map<HeldCardDomain, CardWords>,
    private val plans: Map<PlanWord, String>,
) {
    operator fun get(word: FightWord): String = words.getValue(word)

    fun with(word: FightWord, number: Int): String =
        get(word).replace(oldValue = PLACE, newValue = number.toString())

    fun line(line: FightLineDomain): String = lines.getValue(line)

    fun card(card: HeldCardDomain): CardWords = cards.getValue(card)

    fun plan(plan: PlanWord): String = plans.getValue(plan)

    fun againForMore(suit: SuitDomain): String =
        get(FightWord.AGAIN_FOR_MORE)
            .replace(oldValue = NAME_PLACE, newValue = suits.getValue(suit))
}
