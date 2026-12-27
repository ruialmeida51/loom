package com.eyther.lumbridge.games.catrunner.data.local.mapper

import com.eyther.lumbridge.games.catrunner.data.local.model.SavedCat
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionKindDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain

// A name this version does not know is left out.
internal fun SavedCat.toDomain(): CatProgressDomain {
    val fresh = CatProgressDomain()
    val savedMissions = missions.mapNotNull { mission ->
        MissionKindDomain.entries.firstOrNull { it.name == mission.kind }
            ?.let { kind -> MissionDomain(kind = kind, level = mission.level) }
    }
    val same = savedMissions.size == fresh.missions.size
    return CatProgressDomain(
        fish = fish,
        best = best,
        runs = runs,
        pigeons = pigeons,
        missions = if (same) savedMissions else fresh.missions,
        nextMission = MissionKindDomain.entries.firstOrNull { same && it.name == nextMission }
            ?: fresh.nextMission,
        missionsDone = missionsDone,
        disguises = disguises.mapNotNull(::disguise).toSet(),
        worn = worn?.let(::disguise),
        upgrades = UpgradeDomain.entries.filter { it.name in upgrades }
            .associateWith { upgrades.getValue(it.name).coerceIn(0, it.prices.size) },
        runners = fresh.runners + runners.mapNotNull(::runner),
        runner = runner?.let(::runner) ?: fresh.runner,
        place = PlaceDomain.entries.firstOrNull { it.name == place && best >= it.opensAt }
            ?: fresh.place,
        loot = LootDomain.entries.filter { it.name in loot }
            .associateWith { loot.getValue(it.name) },
    )
}

private fun runner(name: String) = RunnerDomain.entries.firstOrNull { it.name == name }

private fun disguise(name: String) = DisguiseDomain.entries.firstOrNull { it.name == name }
