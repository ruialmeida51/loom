package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormLootDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val LOOT_LASTS = 60f
private const val LOOT_REACH = 30f
private const val BOX_REACH = 28f
private const val BOX_WIDE = 15f
private const val BOX_LOST = 620f
private const val FRESH = 0.3f
private const val PULLED = 0.4f
private const val TURN = 2 * PI.toFloat()

/** What lies on the floor: crumbs, loot, boxes to break, and what belongs to the room. */
internal class StormFloor(
    private val field: StormField,
    private val dice: Dice,
    private val onDust: () -> Unit,
    private val onChest: (chest: StormLoot) -> Unit,
) {
    private var boxIn = 2f
    var lying = lyingIn(field.night)
        private set

    fun gather(seconds: Float) {
        gatherCrumbs(seconds)
        gatherLoot(seconds)
        gatherLying()
        breakBoxes()
        boxIn -= seconds
        if (boxIn <= 0) putBox()
    }

    fun pullEverything() {
        for (crumb in field.crumbs) crumb.pulled = maxOf(crumb.pulled, PULLED)
    }

    /** What stays behind of somebody. */
    fun leave(foe: StormFoe) {
        val worth = when {
            foe.boss != null -> 30
            foe.crowned -> StormTuning.crumbs(foe.kind) * 8
            else -> StormTuning.crumbs(foe.kind)
        }
        dropCrumb(
            x = foe.x,
            y = foe.y,
            worth = worth * StormTuning.crumbWorth(field.night.seconds),
        )
        if (dice.chance(StormTuning.BUTTON_CHANCE)) {
            field.loot += StormLoot(loot = StormLootDomain.BUTTON, x = foe.x + 8, y = foe.y)
        }
        if (foe.crowned || foe.boss != null) {
            field.loot += StormLoot(
                loot = StormLootDomain.CHEST,
                x = foe.x,
                y = foe.y,
                things = if (foe.boss == null) null else 5,
            )
        }
    }

    fun dropCrumb(x: Float, y: Float, worth: Int) {
        if (field.crumbs.size < StormTuning.MOST_CRUMBS) {
            field.crumbs += StormCrumb(x = x, y = y, worth = worth)
        } else {
            dice.pick(field.crumbs).worth += worth
        }
    }

    fun dropGift(x: Float, y: Float) = drop(gift = StormTuning.gift(dice.roll()), x = x, y = y)

    private fun drop(gift: StormLootDomain, x: Float, y: Float) {
        field.loot += StormLoot(loot = gift, x = x, y = y)
    }

    // Just out of sight, and more often than not on the way.
    private fun putBox() {
        boxIn = StormTuning.BOX_SECONDS
        field.boxes.removeAll { field.distance(it.x, it.y) > BOX_LOST }
        if (field.boxes.size >= StormTuning.MOST_BOXES) return
        val angle = if (field.way == StormWay.Still) {
            dice.roll() * TURN
        } else {
            field.facing + (dice.roll() - 0.5f) * 2.6f
        }
        field.boxes += StormBox(
            x = field.x + cos(angle) * dice.between(from = 230f, to = 330f),
            y = field.y + sin(angle) * dice.between(from = 260f, to = 430f),
            look = (dice.roll() * StormTuning.BOX_LOOKS).toInt(),
        )
    }

    private fun breakBoxes() {
        val broken = field.boxes.filter { box ->
            field.distance(box.x, box.y) < BOX_REACH ||
                field.shots.any { shot ->
                    hypot(shot.x - box.x, shot.y - box.y) < shot.radius + BOX_WIDE
                } ||
                field.puffs.any { puff ->
                    val near = hypot(puff.x - box.x, puff.y - box.y) < puff.reach
                    puff.part < FRESH && near && puff.weapon != StormWeaponDomain.TORCH
                }
        }
        for (box in broken) {
            field.boxes -= box
            field.effects += StormEffect.Broke(x = box.x, y = box.y)
            field.night = field.night.copy(boxes = field.night.boxes + 1)
            drop(gift = StormTuning.inBox(dice.roll()), x = box.x, y = box.y)
        }
    }

    private fun gatherCrumbs(seconds: Float) {
        val rules = field.rules
        var gained = 0
        for (crumb in field.crumbs) {
            val across = field.x - crumb.x
            val down = field.y - crumb.y
            val distance = hypot(across, down)
            if (crumb.pulled == 0f && distance >= rules.pickUp) continue
            crumb.pulled += seconds
            val step = (190 + crumb.pulled * 700) * seconds
            if (distance < step + 12) {
                gained += crumb.worth
                crumb.taken = true
            } else {
                crumb.x += across / distance * step
                crumb.y += down / distance * step
            }
        }
        if (gained == 0) return
        field.crumbs.removeAll { it.taken }
        field.night = field.night.copy(
            crumbs = field.night.crumbs + gained * rules.crumbWorth,
        )
    }

    private fun gatherLoot(seconds: Float) {
        val reached = mutableListOf<StormLoot>()
        for (loot in field.loot) {
            loot.age += seconds
            if (field.distance(loot.x, loot.y) < LOOT_REACH) reached += loot
        }
        field.loot.removeAll { loot ->
            loot in reached || (loot.loot != StormLootDomain.CHEST && loot.age > LOOT_LASTS)
        }
        reached.forEach(::take)
    }

    // It fits even in a full bag, which is why it is worth the walk.
    private fun gatherLying() {
        val found = lying.firstOrNull { field.distance(it.x, it.y) < LOOT_REACH } ?: return
        lying = lying - found
        field.night = field.night.copy(taken = field.night.taken + found.item)
        if (field.night.item(found.item) < found.item.most) {
            field.taking(StormPickDomain.Item(found.item))
            field.news += StormNews.Lying(found.item)
        } else {
            getButtons(count = StormTuning.PURSE_BUTTONS, x = found.x, y = found.y)
        }
    }

    private fun take(loot: StormLoot) {
        when (loot.loot) {
            StormLootDomain.BUTTON -> getButtons(count = 1, x = loot.x, y = loot.y)
            StormLootDomain.PURSE ->
                getButtons(count = StormTuning.PURSE_BUTTONS, x = loot.x, y = loot.y)
            StormLootDomain.BISCUIT -> {
                field.heal(StormTuning.BISCUIT_LIFE.toFloat())
                field.effects += StormEffect.Healed(StormTuning.BISCUIT_LIFE)
            }
            StormLootDomain.MAGNET -> {
                pullEverything()
                field.news += StormNews.Magnet
            }
            StormLootDomain.DUSTER -> {
                onDust()
                field.news += StormNews.Duster
            }
            StormLootDomain.CLOCK -> {
                field.stoppedFor = StormTuning.CLOCK_SECONDS
                field.news += StormNews.Clock
            }
            StormLootDomain.CHILLI -> {
                field.fireFor = StormTuning.CHILLI_SECONDS
                field.news += StormNews.Chilli
            }
            StormLootDomain.CHEST -> onChest(loot)
        }
    }

    // What is left over after the whole buttons is a chance of one more.
    private fun getButtons(count: Int, x: Float, y: Float) {
        val worth = count * field.rules.buttonWorth
        val whole = worth.toInt()
        val got = whole + if (dice.chance(worth - whole)) 1 else 0
        field.night = field.night.copy(buttons = field.night.buttons + got)
        if (StormIdeaDomain.EARLY_BIRD in field.night.ideas) field.heal(got.toFloat())
        field.effects += StormEffect.FoundButtons(x = x, y = y, count = got)
    }
}
