package com.eyther.lumbridge.games.upstairs.domain.model

import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber

/**
 * What is remembered from one climb to the next.
 *
 * @param best the most stairs behind anybody in one climb.
 * @param goals how much of each was done, over every climb.
 * @param hints those that were done and need no more showing.
 * @param trouble how much of it the next climb is to have.
 * @param tops with how much trouble each hero got to the top.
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
    val trouble: TroubleDomain = TroubleDomain.NONE,
    val tops: Map<HeroDomain, TroubleDomain> = emptyMap(),
    val bySuit: Boolean = false,
    val quick: Boolean = false,
) {
    // Charms that are not for sale yet.
    val locked: Set<CharmDomain>
        get() = UnlockDomain.entries.filter { it !in unlocked }.mapNotNull { it.charm }.toSet()

    fun has(hero: HeroDomain): Boolean =
        UnlockDomain.entries.none { it.hero == hero && it !in unlocked }

    // As much as was asked for, as far as this hero has opened it.
    val troubleNow: TroubleDomain get() = minOf(trouble, mostTrouble(hero))

    /** The most trouble [hero] can ask for: one step more than they got to the top with. */
    fun mostTrouble(hero: HeroDomain): TroubleDomain {
        val top = tops[hero] ?: return TroubleDomain.NONE
        return TroubleDomain.entries.getOrElse(top.ordinal + 1) { top }
    }

    fun done(goal: GoalDomain): Int = goals[goal] ?: 0
}
