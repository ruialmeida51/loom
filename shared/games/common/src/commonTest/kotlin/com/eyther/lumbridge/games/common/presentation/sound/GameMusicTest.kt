package com.eyther.lumbridge.games.common.presentation.sound

import com.eyther.lumbridge.games.common.domain.sound.EASY_INTENSITY
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import kotlin.test.Test
import kotlin.test.assertEquals

class GameMusicTest {
    private var tune: GameTuneDomain? = null
    private val intensities = mutableListOf<Float>()
    private val music = GameMusic(onTune = { tune = it }, onIntensity = intensities::add)
    private val run = GameTuneDomain(music = GameMusicDomain.FREEWAY)
    private val fight = GameTuneDomain(music = GameMusicDomain.BATTLE)

    @Test
    fun aPageThatLeavesLateDoesNotTakeTheNextTuneAway() {
        music.take(owner = "run", tune = run)
        music.take(owner = "fight", tune = fight)
        music.leave("run")
        assertEquals(fight, tune)

        music.leave("fight")
        assertEquals(null, tune)
    }

    @Test
    fun aBoardMayAskOnEveryFrame() {
        repeat(60) { music.changeIntensity(1f) }
        music.changeIntensity(0.98f)

        assertEquals(listOf(1f), intensities)
    }

    @Test
    fun theMenusAreEasyAgainAfterwards() {
        music.take(owner = "fight", tune = fight)
        music.changeIntensity(1f)
        music.leave("fight")

        assertEquals(EASY_INTENSITY, intensities.last())
    }
}
