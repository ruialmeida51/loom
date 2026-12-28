package com.eyther.lumbridge.games.sockmatch.presentation

import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.GameSounds
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.presentation.board.hear
import kotlin.test.Test
import kotlin.test.assertEquals

class SockSoundsTest {
    private val heard = mutableListOf<Pair<GameSoundDomain, Int>>()
    private val sounds = GameSounds { sound, step, _ -> heard += sound to step }

    @Test
    fun anEmptyLineIsNotTheEndOfTheWash() {
        sounds.hear(fold = fold(emptied = true), neatInARow = 1, finished = false)
        sounds.hear(fold = fold(emptied = true), neatInARow = 1, finished = true)

        assertEquals(listOf(GameSoundDomain.CHIME to 0, GameSoundDomain.WIN to 0), heard)
    }

    @Test
    fun neatSetsClimbAndStartAgain() {
        for (count in 1..6) sounds.hear(fold = fold(), neatInARow = count, finished = false)

        assertEquals(listOf(0, 1, 2, 3, 4, 0), heard.map { it.second })
    }

    @Test
    fun anUntidySetIsOnlyPutDown() {
        sounds.hear(fold = fold(neat = false), neatInARow = 0, finished = false)

        assertEquals(listOf(GameSoundDomain.PUT_DOWN to 0), heard)
    }

    private fun fold(emptied: Boolean = false, neat: Boolean = true) = SockNewsDomain.Folded(
        socks = emptyList(),
        points = 10,
        gold = false,
        neat = neat,
        emptied = emptied,
    )
}
