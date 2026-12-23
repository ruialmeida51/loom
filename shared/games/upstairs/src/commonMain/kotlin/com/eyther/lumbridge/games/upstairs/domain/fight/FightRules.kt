package com.eyther.lumbridge.games.upstairs.domain.fight

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FoeSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.plan
import kotlin.math.pow
import kotlin.math.roundToInt

/** How strong everything is in this fight, from how high the climb is and what it carries. */
internal class FightRules(private val climb: ClimbDomain) {
    val steam = StairsTuning.STEAM + if (climb.has(KeepsakeDomain.EGG_TIMER)) 1 else 0
    val cardsATurn = if (climb.has(KeepsakeDomain.EGG_TIMER)) {
        StairsTuning.TIMER_CARDS
    } else {
        StairsTuning.CARDS_A_TURN
    }
    val floor = climb.floor
    val hitsHarder = climb.has(KeepsakeDomain.ARCADE_TOKEN) &&
        climb.deck.size <= StairsTuning.FEW_CARDS
    val extraHits = if (climb.has(KeepsakeDomain.RUBBER_BAND)) 1 else 0
    private val atticFloors = (floor - StairsTuning.FLOORS_IN_STORY + 1).coerceAtLeast(0)
    private val fierce = (1 + floor * StairsTuning.HIT_PER_FLOOR + row * StairsTuning.HIT_PER_ROW) *
        StairsTuning.ATTIC_HIT.pow(atticFloors) *
        creak(StairsTuning.CREAK_HARDER_HITS, StairsTuning.CREAK_FACTOR)

    // The door is already on the path once its room is open.
    private val row get() = climb.path.lastIndex.coerceAtLeast(0)

    fun has(keepsake: KeepsakeDomain): Boolean = climb.has(keepsake)

    fun foeHit(damage: Int, foe: FightFoe, exposed: Boolean): Int {
        val weak = if (foe.weak > 0) StairsTuning.WEAK_FOE_HITS else 1f
        val seen = if (exposed) StairsTuning.EXPOSED_YOU_TAKE else 1f
        return ((damage * fierce + foe.anger) * weak * seen).roundToInt()
    }

    fun foeBlock(amount: Int): Int = (amount * fierce).roundToInt()

    fun foeAnger(amount: Int): Int =
        (amount * (1 + floor * StairsTuning.ANGER_PER_FLOOR)).roundToInt()

    fun newFoe(foe: FoeDomain, dice: Dice): FightFoe {
        val boss = foe.size == FoeSizeDomain.BOSS
        val tough = if (boss) {
            StairsTuning.ATTIC_BOSS_LIFE.pow(atticFloors) *
                creak(StairsTuning.CREAK_BOSSES, StairsTuning.CREAK_BOSS_FACTOR)
        } else {
            (1 + floor * StairsTuning.LIFE_PER_FLOOR + row * StairsTuning.LIFE_PER_ROW) *
                StairsTuning.ATTIC_LIFE.pow(atticFloors) *
                creak(StairsTuning.CREAK_MORE_LIFE, StairsTuning.CREAK_FACTOR)
        }
        val spread = dice.between(1 - StairsTuning.LIFE_SPREAD, 1 + StairsTuning.LIFE_SPREAD)
        return FightFoe(
            foe = foe,
            mostLife = (StairsTuning.life(foe) * tough * spread).roundToInt(),
            exposed = if (has(KeepsakeDomain.SERVANTS_BELL)) StairsTuning.BELL_TURNS else 0,
            turn = if (foe.size == FoeSizeDomain.SMALL) dice.below(foe.plan.size) else 0,
        )
    }

    private fun creak(setting: Int, factor: Float) = if (climb.creaks >= setting) factor else 1f
}
