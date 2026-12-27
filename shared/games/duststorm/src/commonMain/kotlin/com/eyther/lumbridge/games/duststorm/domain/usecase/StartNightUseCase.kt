package com.eyther.lumbridge.games.duststorm.domain.usecase

import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormRules

/** A new night, with what the upgrades give at the start. */
class StartNightUseCase {
    operator fun invoke(save: StormSaveDomain): StormNightDomain {
        val night = StormNightDomain(
            hero = save.hero,
            life = 0f,
            room = save.room,
            wild = save.wild && save.hasDawned(save.room),
            swaps = StormTuning.FIRST_SWAPS + save.upgrade(StormUpgradeDomain.SWAPS),
            refusals = StormTuning.FIRST_REFUSALS + save.upgrade(StormUpgradeDomain.NEVER),
            again = save.upgrade(StormUpgradeDomain.NOT_YET),
            owed = save.upgrade(StormUpgradeDomain.HEAD_START),
        )
        return night.copy(life = StormRules(upgrades = save.upgrades, night = night).mostLife)
    }
}
