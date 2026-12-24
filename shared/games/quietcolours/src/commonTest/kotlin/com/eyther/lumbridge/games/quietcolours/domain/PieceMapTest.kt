package com.eyther.lumbridge.games.quietcolours.domain

import com.eyther.lumbridge.games.quietcolours.domain.model.PieceMapDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PieceMapTest {

    @Test
    fun everyPointKeepsItsOwner() {
        // A gap, one piece running on to the next row, and one that is a single point.
        val owners = shortArrayOf(
            0, 1, 1, 2,
            2, 2, 3, 2,
            0, 0, 1, 1,
        )
        val map = PieceMapDomain(
            owners = owners,
            width = WIDTH,
            pointsPerUnit = 1,
            spots = emptyList(),
        )

        owners.forEachIndexed { point, owner ->
            val piece = map.pieceAt(x = (point % WIDTH).toFloat(), y = (point / WIDTH).toFloat())
            assertEquals(if (owner.toInt() == 0) null else owner - 1, piece, "point $point")
        }
        assertNull(map.pieceAt(x = WIDTH.toFloat(), y = 0f))
        assertNull(map.pieceAt(x = 0f, y = 3f))
    }

    private companion object {
        const val WIDTH = 4
    }
}
