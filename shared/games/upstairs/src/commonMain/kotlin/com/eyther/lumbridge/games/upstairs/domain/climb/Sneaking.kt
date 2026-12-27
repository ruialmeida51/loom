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
    val times = timesFound(found)
    var past = copy(
        stair = stair + 1,
        climbed = climbed + 1,
        sneaks = sneaks + 1,
        waiting = if (times == 1) waiting else waiting - setOf(ShortcutDomain.TWICE),
    )
    repeat(times) { past = past.withShortcut(found) }
    return past
}

// How many parcels sneaking past the stair ahead opens.
internal val ClimbDomain.parcelsOnTheWay: Int
    get() {
        val found = shortcut(here)
        return if (found?.parcel == null) 0 else timesFound(found)
    }

private fun ClimbDomain.timesFound(found: ShortcutDomain): Int =
    if (found == ShortcutDomain.TWICE) 1 else 1 + waiting.count { it == ShortcutDomain.TWICE }

private fun ClimbDomain.withShortcut(found: ShortcutDomain): ClimbDomain {
    val parcel = found.parcel
    if (parcel != null) {
        return opened(ParcelDomain(kind = parcel, size = ParcelSizeDomain.LARGE))
    }
    if (found.waits) return copy(waiting = waiting + found)
    return when (found) {
        ShortcutDomain.BUTTONS -> copy(buttons = buttons + StairsTuning.SHORTCUT_BUTTONS)
        ShortcutDomain.QUICK_FEET ->
            copy(buttons = buttons + sneaks * StairsTuning.SHORTCUT_PER_SNEAK)
        ShortcutDomain.CHARM -> {
            val dice = Dice(luck)
            withAnyCharm(dice).copy(luck = dice.seed)
        }
        ShortcutDomain.PRACTICE -> better(kind = favourite, levels = StairsTuning.SHORTCUT_LEVELS)
        ShortcutDomain.TREATS -> withTreats(treatPlaces)
        ShortcutDomain.OTHER_RULE -> copy(rulesPassed = rulesPassed + 1)
        // Opened or put aside before it got here.
        ShortcutDomain.CARD_PARCEL,
        ShortcutDomain.TREAT_PARCEL,
        ShortcutDomain.LESSON_PARCEL,
        ShortcutDomain.CHARM_PARCEL,
        ShortcutDomain.GHOST_PARCEL,
        ShortcutDomain.FREE_TABLE,
        ShortcutDomain.FREE_LOOK,
        ShortcutDomain.FINISHED_CHARM,
        ShortcutDomain.MORE_ALTERATIONS,
        ShortcutDomain.BIG_PAY,
        ShortcutDomain.MORE_CARDS,
        ShortcutDomain.TWICE -> this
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
