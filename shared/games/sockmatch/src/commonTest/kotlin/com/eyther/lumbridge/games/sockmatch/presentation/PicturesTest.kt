package com.eyther.lumbridge.games.sockmatch.presentation

import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.RareSockDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.presentation.board.GOLD
import com.eyther.lumbridge.games.sockmatch.presentation.board.INSIDE_OUT
import com.eyther.lumbridge.games.sockmatch.presentation.board.SHY
import com.eyther.lumbridge.games.sockmatch.presentation.board.SHY_EYES
import com.eyther.lumbridge.games.sockmatch.presentation.board.SOCK_SPRITES
import com.eyther.lumbridge.games.sockmatch.presentation.board.TIE
import com.eyther.lumbridge.games.sockmatch.presentation.board.ice
import com.eyther.lumbridge.games.sockmatch.presentation.board.roll
import com.eyther.lumbridge.games.sockmatch.presentation.board.sprite
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

/** Every sock and thing is on the sheet. A name that is not stops the game. */
class PicturesTest {

    @Test
    fun everythingHasItsPicture() = runTest {
        assertEquals(emptySet(), names().toSet() - drawn())
    }

    private suspend fun drawn(): Set<String> =
        Res.readBytes("$SOCK_SPRITES.txt").decodeToString().lines()
            .map { it.substringBefore(' ') }
            .toSet()

    private fun names(): List<String> = buildList {
        val socks = SockKindDomain.entries.map { it.sprite } + INSIDE_OUT
        addAll(socks)
        addAll(socks.map { "$it$GOLD" })
        addAll(SockKindDomain.entries.map { it.roll })
        addAll(RareSockDomain.entries.map { it.sprite })
        addAll(List(SockTuning.ICE_FOLDS) { index -> ice(index + 1) })
        addAll(listOf(SHY, SHY_EYES, TIE))
        addAll(LaunderetteThingDomain.entries.map { it.sprite })
    }
}
