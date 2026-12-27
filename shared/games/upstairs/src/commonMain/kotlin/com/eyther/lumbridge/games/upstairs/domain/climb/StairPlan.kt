package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GuardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber

/** The lowest floor is 0. */
fun floorOf(stair: Int): Int = (stair - 1) / StairsTuning.STAIRS_PER_FLOOR

/** What waits on stair [number] of the climb with this [seed]. */
fun stairAt(seed: Int, number: Int, terms: StairTerms = StairTerms()): StairDomain {
    val step = (number - 1) % StairsTuning.STAIRS_PER_FLOOR
    val big = step == StairsTuning.STAIRS_PER_FLOOR - 1
    val rule = if (big) {
        ruleOf(seed = seed, floor = floorOf(number), passed = terms.rulesPassed)
    } else {
        null
    }
    val part = if (rule != null && terms.hasRules) StairsTuning.targetPart(rule) else WHOLE
    val floor = floorTarget(floor = floorOf(number) - terms.floorsDug, trouble = terms.trouble)
    val target = floor * StairsTuning.StepParts[step] / WHOLE
    return StairDomain(
        number = number,
        guard = GuardDomain.entries[(number - 1) % GuardDomain.entries.size],
        rule = rule,
        target = target * (if (terms.isFair) StairsTuning.FAIR_FACTOR else 1) * part / WHOLE,
        pay = if (step == 0 && terms.trouble >= TroubleDomain.STINGY) {
            0
        } else {
            StairsTuning.StairPay[step]
        },
    )
}

val ClimbDomain.here: StairDomain get() = stairOf(number = stair)

/** The three stairs of the floor the climb is on, the lowest first. */
fun ClimbDomain.floor(): List<StairDomain> {
    val first = floorOf(stair) * StairsTuning.STAIRS_PER_FLOOR + 1
    return List(StairsTuning.STAIRS_PER_FLOOR) { step -> stairOf(number = first + step) }
}

// Whether a charm keeps every rule away, and with it what the rule asks for.
val ClimbDomain.hasNoRules: Boolean get() = bends(BendDomain.NO_RULES)

// Null on an ordinary stair, in a parcel, and when a charm keeps rules away.
val ClimbDomain.rule: RuleDomain?
    get() = if (hasNoRules || page is StairsPageDomain.Parcel) null else here.rule

/** Null for a big stair, which nobody gets past. */
fun ClimbDomain.shortcut(ahead: StairDomain): ShortcutDomain? = if (ahead.isBig) {
    null
} else {
    dice(seed = seed, chance = Chance.SHORTCUT, stair = ahead.number).pick(ShortcutDomain.entries)
}

private fun ClimbDomain.stairOf(number: Int): StairDomain = stairAt(
    seed = seed,
    number = number,
    terms = StairTerms(
        hasRules = !hasNoRules,
        rulesPassed = if (floorOf(number) == floorOf(stair)) rulesPassed else 0,
        floorsDug = alterations.count { it in Digging },
        trouble = trouble,
        isFair = StairsTuning.hero(hero).isFair,
    ),
)

// Whoever takes the place of a guard that is passed by is nobody the house would show anyway.
private fun ruleOf(seed: Int, floor: Int, passed: Int): RuleDomain {
    val house = floor / StairsTuning.FLOORS
    val step = floor % StairsTuning.FLOORS
    val last = step == StairsTuning.FLOORS - 1
    val before = if (last) house else floor - house
    if (passed == 0) return plannedRule(seed = seed, before = before, last = last)
    val planned = if (last) {
        listOf(plannedRule(seed = seed, before = before, last = true))
    } else {
        List(StairsTuning.FLOORS - 1) { each ->
            plannedRule(seed = seed, before = before - step + each, last = false)
        }
    }
    val dice = dice(seed = seed, chance = Chance.RULES, stair = house, turn = if (last) 3 else 2)
    val spare = dice.shuffle(RuleDomain.entries.filter { it.last == last && it !in planned })
    return spare[(before + passed) % spare.size]
}

// Every rule comes once before any comes again.
private fun plannedRule(seed: Int, before: Int, last: Boolean): RuleDomain {
    val rules = RuleDomain.entries.filter { it.last == last }
    val dice = dice(
        seed = seed,
        chance = Chance.RULES,
        stair = before / rules.size,
        turn = if (last) 1 else 0,
    )
    return dice.shuffle(rules)[before % rules.size]
}

private fun floorTarget(floor: Int, trouble: TroubleDomain): WholeNumber {
    var target = wholeNumber(StairsTuning.floorTarget(floor = floor, trouble = trouble))
    for (above in 0..floor - StairsTuning.FLOORS) target *= StairsTuning.ATTIC_FACTOR + above
    return target
}

private val Digging = setOf(AlterationDomain.BASEMENT, AlterationDomain.CELLAR)
