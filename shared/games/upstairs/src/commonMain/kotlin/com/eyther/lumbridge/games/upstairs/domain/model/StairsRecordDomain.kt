package com.eyther.lumbridge.games.upstairs.domain.model

/**
 * What is remembered from one climb to the next.
 *
 * @param beaten how many things were beaten, over every climb.
 * @param highestFloor the lowest one is 1.
 * @param creaks how many of the harder settings are on.
 */
data class StairsRecordDomain(
    val hero: HeroDomain = HeroDomain.MOSS,
    val unlocked: Set<UnlockDomain> = emptySet(),
    val best: Int = 0,
    val beaten: Int = 0,
    val bosses: Int = 0,
    val highestMultiplier: Int = 1,
    val hardestHit: Int = 0,
    val keepsakesFound: Int = 0,
    val highestFloor: Int = 1,
    val wins: Int = 0,
    val creaks: Int = 0,
    val daily: DailyClimbDomain? = null,
) {
    fun has(hero: HeroDomain): Boolean =
        UnlockDomain.entries.none { it.hero == hero && it !in unlocked }

    fun has(keepsake: KeepsakeDomain): Boolean =
        UnlockDomain.entries.none { it.keepsake == keepsake && it !in unlocked }
}
