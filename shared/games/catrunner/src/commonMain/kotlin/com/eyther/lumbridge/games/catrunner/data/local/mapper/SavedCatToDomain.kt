package com.eyther.lumbridge.games.catrunner.data.local.mapper

import com.eyther.lumbridge.games.catrunner.data.local.model.SavedCat
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.LevelBestDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain

// A name this version does not know is left out.
internal fun SavedCat.toDomain(): CatProgressDomain {
    val fresh = CatProgressDomain()
    return CatProgressDomain(
        fish = fish,
        open = open.coerceAtLeast(1),
        level = level.coerceIn(1, open.coerceAtLeast(1)),
        bests = bests.mapValues { (_, best) ->
            LevelBestDomain(fish = best.fish, secrets = best.secrets)
        },
        disguises = disguises.mapNotNull(::disguise).toSet(),
        worn = worn?.let(::disguise),
        upgrades = UpgradeDomain.entries.filter { it.name in upgrades }
            .associateWith { upgrades.getValue(it.name).coerceIn(0, it.prices.size) },
        runners = fresh.runners + runners.mapNotNull(::runner),
        runner = runner?.let(::runner) ?: fresh.runner,
    )
}

private fun runner(name: String) = RunnerDomain.entries.firstOrNull { it.name == name }

private fun disguise(name: String) = DisguiseDomain.entries.firstOrNull { it.name == name }
