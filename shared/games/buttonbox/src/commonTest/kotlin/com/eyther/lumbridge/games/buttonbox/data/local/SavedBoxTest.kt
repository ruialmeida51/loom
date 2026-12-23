package com.eyther.lumbridge.games.buttonbox.data.local

import com.eyther.lumbridge.games.buttonbox.data.local.mapper.toDomain
import com.eyther.lumbridge.games.buttonbox.data.local.mapper.toSaved
import com.eyther.lumbridge.games.buttonbox.domain.BoxBot
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.map

class SavedBoxTest {
    @Test
    fun aDrawerIsCarriedOnExactlyAsItWasLeft() {
        val round = BoxBot.play(BoxDrawers.open(number = 29, luck = 4), careful = false, swaps = 6)
        val save = BoxSaveDomain(drawer = 29, spools = mapOf(1 to 3), round = round)
        val again = checkNotNull(save.toSaved().toDomain().round)

        val kinds = round.board.shape.cells.map(round.board::kind)
        assertEquals(kinds, again.board.shape.cells.map(again.board::kind))
        assertEquals(round.board.patches, again.board.patches)
        assertEquals(round.left, again.left)
        assertEquals(round.swaps, again.swaps)
        assertEquals(again, save.copy(round = again).toSaved().toDomain().round)
    }

    @Test
    fun aDrawerThatNoLongerFitsOpensAfresh() {
        val round = BoxDrawers.open(number = 8, luck = 1)
        val saved = BoxSaveDomain(drawer = 8, round = round).toSaved()
        val broken = saved.copy(round = saved.round?.copy(left = emptyList()))

        assertNull(broken.toDomain().round)
        assertEquals(8, broken.toDomain().drawer)
    }

    @Test
    fun finishingKeepsTheBestSpoolsAndOpensTheNextDrawer() {
        val finished = BoxBot.play(BoxDrawers.open(number = 2, luck = 1), careful = true)
        val save = BoxSaveDomain(drawer = 2, spools = mapOf(2 to 3), round = finished)
        val after = save.after(finished)

        assertEquals(3, after.drawer)
        assertEquals(3, after.spools[2])
        assertNull(after.round)
    }
}
