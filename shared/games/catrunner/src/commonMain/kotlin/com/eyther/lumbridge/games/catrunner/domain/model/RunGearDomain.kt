package com.eyther.lumbridge.games.catrunner.domain.model

import com.eyther.lumbridge.games.catrunner.domain.PowerTuning

/** What a run is set off with: the [levels] bought so far, and the [perks] of who runs. */
data class RunGearDomain(
    val levels: Map<UpgradeDomain, Int> = emptyMap(),
    val perks: PerksDomain = PerksDomain(),
) {
    // In metres.
    val headStart: Int
        get() = (levels[UpgradeDomain.HEAD_START] ?: 0) * PowerTuning.HEAD_START_METRES

    fun lasts(power: PowerDomain): Float {
        val upgrade = UpgradeDomain.entries.first { it.power == power }
        val levels = levels[upgrade] ?: 0
        return PowerTuning.lasts(power = power, level = levels) + (perks.longer[power] ?: 0f)
    }
}
