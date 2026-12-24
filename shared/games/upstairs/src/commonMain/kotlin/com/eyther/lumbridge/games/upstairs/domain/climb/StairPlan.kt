package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.BendDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GuardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RuleDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber

/** The lowest floor is 0. */
fun floorOf(stair: Int): Int = (stair - 1) / StairsTuning.STAIRS_PER_FLOOR

/** What waits on stair [number] of the climb with this [seed], where [rules] may count or not. */
fun stairAt(seed: Int, number: Int, rules: Boolean = true): StairDomain {
    val step = (number - 1) % StairsTuning.STAIRS_PER_FLOOR
    val big = step == StairsTuning.STAIRS_PER_FLOOR - 1
    val rule = if (big) ruleOf(seed = seed, floor = floorOf(number)) else null
    val part = if (rule != null && rules) StairsTuning.targetPart(rule) else WHOLE
    val target = floorTarget(floorOf(number)) * StairsTuning.StepParts[step] / WHOLE
    return StairDomain(
        number = number,
        guard = GuardDomain.entries[(number - 1) % GuardDomain.entries.size],
        rule = rule,
        target = target * part / WHOLE,
        pay = StairsTuning.StairPay[step],
    )
}

val ClimbDomain.here: StairDomain get() = stairOf(number = stair)

// The one after this.
val ClimbDomain.ahead: StairDomain get() = stairOf(number = stair + 1)

private fun ClimbDomain.stairOf(number: Int): StairDomain =
    stairAt(seed = seed, number = number, rules = !hasNoRules)

// Whether a charm keeps every rule away, and with it what the rule asks for.
val ClimbDomain.hasNoRules: Boolean get() = bends(BendDomain.NO_RULES)

// Null on an ordinary stair, and when a charm keeps rules away.
val ClimbDomain.rule: RuleDomain? get() = if (hasNoRules) null else here.rule

/** Null for a big stair, which nobody gets past. */
fun ClimbDomain.shortcut(ahead: StairDomain): ShortcutDomain? = if (ahead.isBig) {
    null
} else {
    dice(seed = seed, chance = Chance.SHORTCUT, stair = ahead.number).pick(ShortcutDomain.entries)
}

// Every rule comes once before any comes again.
private fun ruleOf(seed: Int, floor: Int): RuleDomain {
    val house = floor / StairsTuning.FLOORS
    val last = floor % StairsTuning.FLOORS == StairsTuning.FLOORS - 1
    val rules = RuleDomain.entries.filter { it.last == last }
    val before = if (last) house else floor - house
    val dice = dice(
        seed = seed,
        chance = Chance.RULES,
        stair = before / rules.size,
        turn = if (last) 1 else 0,
    )
    return dice.shuffle(rules)[before % rules.size]
}

private fun floorTarget(floor: Int): WholeNumber {
    val targets = StairsTuning.FloorTargets
    var target = wholeNumber(targets[floor.coerceAtMost(targets.lastIndex)])
    for (above in 0..floor - targets.size) target *= StairsTuning.ATTIC_FACTOR + above
    return target
}
