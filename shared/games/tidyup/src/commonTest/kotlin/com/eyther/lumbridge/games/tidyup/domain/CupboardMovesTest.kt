package com.eyther.lumbridge.games.tidyup.domain

import com.eyther.lumbridge.games.tidyup.domain.cupboard.CupboardFiller
import com.eyther.lumbridge.games.tidyup.domain.cupboard.after
import com.eyther.lumbridge.games.tidyup.domain.cupboard.moveTo
import com.eyther.lumbridge.games.tidyup.domain.cupboard.shelfOf
import com.eyther.lumbridge.games.tidyup.domain.model.StoodThingDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CupboardMovesTest {
    private val cupboard = CupboardFiller(seed = 3).fill(number = 1)

    @Test
    fun aThingThatBramMovedWhileItWasHeldIsPutDownFromItsNewPlace() {
        val held = cupboard.shelves[0].things.first().id
        val bram = cupboard.after(TidyMoveDomain.Stand(thing = held, shelf = 1, place = 0))
        assertEquals(1, bram.shelfOf(held))

        assertNull(bram.moveTo(thing = held, shelf = 1, place = 0))
        val back = checkNotNull(bram.moveTo(thing = held, shelf = 0, place = 0))
        assertEquals(cupboard.shelves, bram.after(back).shelves)
    }

    @Test
    fun aPlaceBehindItselfIsWhereItEndsUp() {
        val things = cupboard.shelves[0].things
        val move = checkNotNull(cupboard.moveTo(thing = things[0].id, shelf = 0, place = 2))

        val moved = cupboard.after(move).shelves[0].things.map(StoodThingDomain::id)

        assertEquals(2, moved.indexOf(things[0].id))
        assertNull(cupboard.moveTo(thing = things[0].id, shelf = 0, place = 0))
    }

    @Test
    fun aThingThatIsGoneIsPutDownNowhere() {
        assertEquals(-1, cupboard.shelfOf(thing = -1))
        assertNull(cupboard.moveTo(thing = -1, shelf = 0, place = 0))
    }
}
