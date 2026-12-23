package com.eyther.lumbridge.games.duststorm.domain.night

import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormItemDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import kotlin.math.pow

private const val FIRST_LIFE = 100
private const val BRAM_LIFE = 30
private const val WALK = 118f
private const val PICK_UP = 58f

/** What the things in the bag and the upgrades come to. */
class StormRules(
    private val upgrades: Map<StormUpgradeDomain, Int>,
    private val night: StormNightDomain,
) {
    val mostLife: Float
        get() = FIRST_LIFE + upgrade(StormUpgradeDomain.VEST) * 10f +
            night.item(StormItemDomain.HONEY) * 20 +
            if (night.hero == StormHeroDomain.BRAM) BRAM_LIFE else 0

    val reach: Float
        get() = (1 + night.item(StormItemDomain.FAIRY_LIGHTS) * 0.15f) *
            if (night.hero == StormHeroDomain.PIP) 1.2f else 1f

    val wait: Float get() = 0.88f.pow(night.item(StormItemDomain.SPRING))
    val extra: Int get() = night.item(StormItemDomain.MITTENS)
    val luck: Float get() = 0.05f + night.item(StormItemDomain.LUCKY_BUTTON) * 0.12f

    val harm: Float
        get() = (1 + upgrade(StormUpgradeDomain.ARMS) * 0.06f) *
            (1 + night.item(StormItemDomain.SPOON) * 0.2f) *
            (1 + night.polish * 0.1f)

    val walk: Float
        get() = WALK * (1 + night.item(StormItemDomain.SLIPPERS) * 0.12f) *
            (1 + upgrade(StormUpgradeDomain.FEET) * 0.04f)

    val healing: Float get() = night.item(StormItemDomain.HONEY) * 0.7f

    val pickUp: Float
        get() = PICK_UP * (1 + night.item(StormItemDomain.POCKETS) * 0.4f) *
            (1 + upgrade(StormUpgradeDomain.REACH) * 0.15f)

    val crumbWorth: Float
        get() = (1 + upgrade(StormUpgradeDomain.EYES) * 0.06f) *
            (1 + night.item(StormItemDomain.POCKETS) * 0.1f)

    // Wick slows whatever is out there.
    val foePace: Float get() = if (night.hero == StormHeroDomain.WICK) 0.88f else 1f

    private fun upgrade(upgrade: StormUpgradeDomain): Int = upgrades[upgrade] ?: 0
}
