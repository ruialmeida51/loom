package com.eyther.lumbridge.games.duststorm.domain

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormWalker
import com.eyther.lumbridge.games.duststorm.domain.usecase.StartNightUseCase

/** Plays whole nights by itself, so a test can say how hard they are. */
internal object StormBot {
    private const val FRAME = 1 / 30f

    fun play(save: StormSaveDomain, seed: Int, until: Float = StormTuning.DAWN + 60): StormNight {
        val night = StormNight(
            start = StartNightUseCase()(save),
            upgrades = save.upgrades,
            weapons = StormWeaponDomain.entries.filter(save::has),
            hasIdeas = save.has(StormFindDomain.IDEAS),
            dice = Dice(seed = seed),
        )
        while (night.progress.seconds < until) {
            when (val page = night.page) {
                is StormPage.Walking ->
                    night.onFrame(seconds = FRAME, way = StormWalker.way(night))
                is StormPage.Idea -> night.onIdea(page.ideas.first())
                is StormPage.Level -> night.onPick(page.picks.maxBy { worth(night, it) })
                is StormPage.Chest -> night.walkOn()
                is StormPage.Dawn -> night.onNoDawn()
                is StormPage.Over -> return night
            }
        }
        return night
    }

    // Finishes what it started, as most people do.
    private fun worth(night: StormNight, pick: StormPickDomain): Int = when (pick) {
        is StormPickDomain.Weapon -> 5 + (night.progress.weapons[pick.weapon]?.level ?: 1)
        is StormPickDomain.Item ->
            if (night.progress.weapons.keys.any { it.mate == pick.item }) 7 else 4
        is StormPickDomain.Evolve -> 9
        is StormPickDomain.Polish, is StormPickDomain.Biscuit, is StormPickDomain.Buttons -> 0
    }
}
