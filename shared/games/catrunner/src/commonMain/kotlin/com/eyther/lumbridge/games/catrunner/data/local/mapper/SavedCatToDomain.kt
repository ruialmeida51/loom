package com.eyther.lumbridge.games.catrunner.data.local.mapper

import androidx.compose.runtime.getValue
import com.eyther.lumbridge.games.catrunner.data.local.model.SavedCat
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionDomain
import com.eyther.lumbridge.games.catrunner.domain.model.MissionKindDomain
import kotlinx.coroutines.flow.firstOrNull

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
        loot = LootDomain.entries.filter { it.name in loot }
            .associateWith { loot.getValue(it.name) },
    )
}

private fun disguise(name: String) = DisguiseDomain.entries.firstOrNull { it.name == name }
