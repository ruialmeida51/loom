package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * What is remembered from one climb to the next.
 *
 * @param best the most stairs behind anybody in one climb.
 * @param goals how much of each was done, over every climb.
 * @param hints those that were done and need no more showing.
 * @param bySuit the cards in the hand lie by suit instead of by value.
 * @param quick hands are counted faster.
 */
data class StairsRecordDomain(
    val hero: HeroDomain = HeroDomain.MOSS,
    val unlocked: Set<UnlockDomain> = emptySet(),
    val best: Int = 0,
    val bestHand: WholeNumber = WholeNumber.Zero,
    val goals: Map<GoalDomain, Int> = emptyMap(),
    val secrets: Set<HandKindDomain> = emptySet(),
    val hints: Set<StairsHintDomain> = emptySet(),
    val daily: DailyClimbDomain? = null,
    val bySuit: Boolean = false,
    val quick: Boolean = false,
) {
    // Charms that are not for sale yet.
    val locked: Set<CharmDomain>
        get() = UnlockDomain.entries.filter { it !in unlocked }.mapNotNull { it.charm }.toSet()

    fun has(hero: HeroDomain): Boolean =
        UnlockDomain.entries.none { it.hero == hero && it !in unlocked }

    fun done(goal: GoalDomain): Int = goals[goal] ?: 0
}
