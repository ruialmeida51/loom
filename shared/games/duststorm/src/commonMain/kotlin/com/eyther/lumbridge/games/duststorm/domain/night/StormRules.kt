package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import kotlin.math.pow

private const val FIRST_LIFE = 100
private const val WALK = 118f
private const val PICK_UP = 58f

/**
 * What the hero, the things in the bag, the upgrades and the bad ideas come to.
 *
 * @param still the hero stands where they are.
 */
class StormRules(
    private val upgrades: Map<StormUpgradeDomain, Int>,
    private val night: StormNightDomain,
    private val still: Boolean = false,
) {
    val mostLife: Float
        get() {
            val all = FIRST_LIFE + upgrade(StormUpgradeDomain.VEST) * 10f +
                night.item(StormItemDomain.HONEY) * 20 +
                when (night.hero) {
                    StormHeroDomain.BRAM -> 30
                    StormHeroDomain.NUMBER_SIX -> -25
                    else -> 0
                }
            return all * factor(StormIdeaDomain.THIN_SKIN, 0.5f)
        }
    val reach: Float
        get() = (1 + night.item(StormItemDomain.FAIRY_LIGHTS) * 0.15f) *
            (if (night.hero == StormHeroDomain.PIP) 1.2f else 1f) *
            factor(StormIdeaDomain.WIDE_LOAD, 1.3f)
    val wait: Float
        get() = 0.88f.pow(night.item(StormItemDomain.SPRING)) *
            (1 - upgrade(StormUpgradeDomain.HASTE) * 0.04f) *
            factor(StormIdeaDomain.BIG_HANDS, 1.18f) *
            if (still) factor(StormIdeaDomain.DEEP_BREATH, 0.5f) else 1f

    // How much longer things stay where they are put.
    val stays: Float
        get() = (1 + night.item(StormItemDomain.BATTERY) * 0.2f) *
            factor(StormIdeaDomain.SLOW_COOKING, 2f)
    val flight: Float get() = 1 + night.item(StormItemDomain.RUBBER_BAND) * 0.2f
    val extra: Int
        get() = night.item(StormItemDomain.MITTENS) + upgrade(StormUpgradeDomain.ONE_MORE) +
            if (StormIdeaDomain.BIG_HANDS in night.ideas) 1 else 0
    val luck: Float
        get() = 0.05f + night.item(StormItemDomain.LUCKY_BUTTON) * 0.12f +
            upgrade(StormUpgradeDomain.LUCK) * 0.04f +
            if (StormIdeaDomain.FULL_MOON in night.ideas) 0.15f else 0f
    val luckyTimes: Int get() = if (StormIdeaDomain.FULL_MOON in night.ideas) 3 else 2
    val harm: Float
        get() = (1 + upgrade(StormUpgradeDomain.ARMS) * 0.06f) *
            (1 + night.item(StormItemDomain.SPOON) * 0.2f) *
            (1 + night.polish * 0.1f) *
            (if (night.hero == StormHeroDomain.DUKE) 1 + night.level * 0.01f else 1f) *
            factor(StormIdeaDomain.THIN_SKIN, 1.6f) *
            if (still) 1f else factor(StormIdeaDomain.RESTLESS, 1.35f)

    // How much of every hit is not felt.
    val thickness: Float
        get() = night.item(StormItemDomain.CARDIGAN) * 2f + upgrade(StormUpgradeDomain.SKIN)
    val walk: Float
        get() = WALK * (1 + night.item(StormItemDomain.SLIPPERS) * 0.12f) *
            (1 + upgrade(StormUpgradeDomain.FEET) * 0.04f) *
            if (night.hero == StormHeroDomain.NUMBER_SIX) 1.2f else 1f
    val healing: Float get() = night.item(StormItemDomain.HONEY) * 0.7f
    val pickUp: Float
        get() = PICK_UP * (1 + night.item(StormItemDomain.POCKETS) * 0.4f) *
            (1 + upgrade(StormUpgradeDomain.REACH) * 0.15f)
    val crumbWorth: Float
        get() = (1 + upgrade(StormUpgradeDomain.EYES) * 0.06f) *
            (1 + night.item(StormItemDomain.POCKETS) * 0.1f) *
            (1 + night.item(StormItemDomain.COFFEE) * 0.12f) *
            (1 + calls * 0.1f)
    val buttonWorth: Float
        get() = night.room.pay * (if (night.wild) WILD_PAY else 1f) *
            (1 + upgrade(StormUpgradeDomain.GREED) * 0.1f) *
            (1 + night.item(StormItemDomain.PIGGY_BANK) * 0.2f) *
            (if (night.hero == StormHeroDomain.LANDLORD) 1.3f else 1f) *
            factor(StormIdeaDomain.EARLY_BIRD, 2f)

    // More of them come when the bell rings.
    val crowd: Float get() = 1 + calls * 0.12f

    // Dolores slows whatever is out there.
    val foePace: Float
        get() = (if (night.hero == StormHeroDomain.WICK) 0.88f else 1f) *
            (if (night.wild) 1.25f else 1f) * (1 + calls * 0.03f)
    private val calls: Int
        get() = night.item(StormItemDomain.DOORBELL) + upgrade(StormUpgradeDomain.DOOR)

    private fun upgrade(upgrade: StormUpgradeDomain): Int = upgrades[upgrade] ?: 0

    private fun factor(idea: StormIdeaDomain, factor: Float): Float =
        if (idea in night.ideas) factor else 1f

    companion object {
        const val WILD_PAY = 1.5f
    }
}
