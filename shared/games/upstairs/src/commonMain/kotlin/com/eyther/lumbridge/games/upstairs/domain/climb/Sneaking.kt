package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain

/** Goes past the stair ahead without climbing it, and picks up what lies there. */
internal fun ClimbDomain.sneakedPast(): ClimbDomain {
    val found = shortcut(here) ?: return this
    val times = if (found == ShortcutDomain.TWICE) {
        1
    } else {
        1 + waiting.count { it == ShortcutDomain.TWICE }
    }
    var past = copy(
        stair = stair + 1,
        climbed = climbed + 1,
        sneaks = sneaks + 1,
        waiting = if (times == 1) waiting else waiting - setOf(ShortcutDomain.TWICE),
    )
    repeat(times) { past = past.with(found) }
    return past
}

private fun ClimbDomain.with(found: ShortcutDomain): ClimbDomain {
    val parcel = found.parcel
    return when {
        parcel != null -> opened(ParcelDomain(kind = parcel, size = ParcelSizeDomain.LARGE))
        found.waits -> copy(waiting = waiting + found)
        else -> when (found) {
            ShortcutDomain.BUTTONS -> copy(buttons = buttons + StairsTuning.SHORTCUT_BUTTONS)
            ShortcutDomain.CHARM -> {
                val dice = Dice(luck)
                withAnyCharm(dice).copy(luck = dice.seed)
            }
            ShortcutDomain.PRACTICE ->
                better(kind = favourite, levels = StairsTuning.SHORTCUT_LEVELS)
            ShortcutDomain.TREATS -> withTreats(treatPlaces)
            ShortcutDomain.OTHER_RULE -> copy(rulesPassed = rulesPassed + 1)
            else -> copy(buttons = buttons + sneaks * StairsTuning.SHORTCUT_PER_SNEAK)
        }
    }
}

/** Whether there is a place for what lies on the way of [shortcut]. */
fun ClimbDomain.hasRoom(shortcut: ShortcutDomain): Boolean = when (shortcut) {
    ShortcutDomain.CHARM -> charms.size < places
    ShortcutDomain.TREATS -> treats.size < treatPlaces
    else -> true
}

// The kind of hand that was played most, which is a pair before anything was.
val ClimbDomain.favourite: HandKindDomain
    get() = played.maxByOrNull { it.value }?.key ?: HandKindDomain.PAIR
