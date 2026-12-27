package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.model.StormArmDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormCompanyDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormKindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormArms
import com.eyther.lumbridge.games.duststorm.domain.night.StormCrowd
import com.eyther.lumbridge.games.duststorm.domain.night.StormField
import com.eyther.lumbridge.games.duststorm.domain.night.StormFloor
import com.eyther.lumbridge.games.duststorm.domain.night.StormFoe
import com.eyther.lumbridge.games.duststorm.domain.night.StormLoot

/** The parts of a night on their own, so that a test can look at one of them at a time. */
internal class TestNight(night: StormNightDomain, upgrades: Map<StormUpgradeDomain, Int>) {
    val field = StormField(upgrades = upgrades, night = night)
    val crowd = StormCrowd(field = field, dice = Dice(seed = 5))
    val hits = mutableListOf<StormFoe>()
    val arms = StormArms(field = field, dice = Dice(seed = 5)) { foe, harm, _, _ ->
        hits += foe
        foe.life -= harm
    }
    val chests = mutableListOf<StormLoot>()
    val floor = StormFloor(
        field = field,
        dice = Dice(seed = 5),
        onDust = { field.foes.clear() },
        onChest = { chests += it },
    )

    fun foe(x: Float, y: Float): StormFoe = StormFoe(
        kind = StormKindDomain.SLOW,
        company = StormCompanyDomain.DUST,
        boss = null,
        crowned = false,
        mostLife = 1_000_000f,
        radius = 12f,
        speed = 0f,
        harm = 8f,
        x = x,
        y = y,
    ).also { field.foes += it }

    fun fire(seconds: Float) = repeat((seconds / FRAME).toInt()) {
        field.night = field.night.copy(seconds = field.night.seconds + FRAME)
        field.grid.fill(field.foes)
        arms.fire(FRAME)
        arms.fly(FRAME)
    }

    companion object {
        const val FRAME = 1 / 30f

        fun with(
            weapon: StormWeaponDomain? = null,
            arm: StormArmDomain = StormArmDomain(),
            night: StormNightDomain = StormNightDomain(hero = StormHeroDomain.PIP, life = 100f),
            upgrades: Map<StormUpgradeDomain, Int> = emptyMap(),
        ) = TestNight(
            night = night.copy(weapons = if (weapon == null) emptyMap() else mapOf(weapon to arm)),
            upgrades = upgrades,
        )
    }
}
