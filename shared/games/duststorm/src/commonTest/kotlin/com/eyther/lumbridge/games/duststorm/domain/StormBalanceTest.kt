package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.duststorm.domain.model.StormBossDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import kotlin.test.Test
import kotlin.test.assertTrue

private const val NIGHTS = 4

// The weakest of them sees the dawn one night in three, so four could all be bad luck.
private const val NIGHTS_OF_A_HERO = 9

class StormBalanceTest {
    private val everything = StormSaveDomain(
        longest = 700f,
        cleared = 5_000,
        chests = 9,
        level = 40,
        boxes = 99,
        lasted = StormRoomDomain.entries.associateWith { 700f },
        beaten = StormBossDomain.entries.toSet(),
        dawned = StormRoomDomain.entries.toSet(),
        evolved = StormWeaponDomain.entries.toSet(),
    )

    @Test
    fun theFirstNightIsShortAndTheUpgradesReachTheDawn() {
        val first = nights("first, Moss", StormSaveDomain())
        val some = nights(
            name = "some upgrades, Moss",
            save = everything.copy(
                upgrades = mapOf(
                    StormUpgradeDomain.ARMS to 3,
                    StormUpgradeDomain.VEST to 3,
                    StormUpgradeDomain.FEET to 2,
                    StormUpgradeDomain.NOT_YET to 1,
                ),
            ),
        )
        val all = nights(
            name = "all upgrades, Moss",
            save = everything.copy(
                upgrades = StormUpgradeDomain.entries.associateWith { it.most },
            ),
        )

        assertTrue(first.median() in 90f..600f, "The first night lasts ${first.median()} s")
        assertTrue(all.median() >= StormTuning.DAWN, "Everything bought, yet no dawn")
        assertTrue(some.average() > first.average())
    }

    @Test
    fun everyHeroCanSeeTheDawn() {
        val upgrades = StormUpgradeDomain.entries.associateWith { it.most / 2 }
        for (hero in StormHeroDomain.entries) {
            val nights = nights(
                name = "half, $hero",
                save = everything.copy(upgrades = upgrades, hero = hero),
                count = NIGHTS_OF_A_HERO,
            )
            assertTrue(nights.any { it >= StormTuning.DAWN }, "$hero never sees the dawn")
        }
    }

    @Test
    fun everyRoomCanSeeTheDawn() {
        val upgrades = StormUpgradeDomain.entries.associateWith { it.most }
        for (room in StormRoomDomain.entries) {
            val nights = nights("all, $room", everything.copy(upgrades = upgrades, room = room))
            assertTrue(nights.any { it >= StormTuning.DAWN }, "$room never sees the dawn")
        }
    }

    private fun nights(
        name: String,
        save: StormSaveDomain,
        count: Int = NIGHTS,
    ): List<Float> {
        val nights = List(count) { index ->
            StormBot.play(save = save, seed = index * 97 + 1, until = StormTuning.DAWN + 1)
        }
        val lasted = nights.map { it.progress.seconds }.sorted()
        println(
            "storm: $name ${lasted.map { it.toInt() }} level ${nights.map { it.progress.level }}" +
                " cleared ${nights.map { it.progress.cleared }}" +
                " buttons ${nights.map { StormTuning.pay(it.progress) }}",
        )
        return lasted
    }

    private fun List<Float>.median(): Float = this[size / 2]
}
