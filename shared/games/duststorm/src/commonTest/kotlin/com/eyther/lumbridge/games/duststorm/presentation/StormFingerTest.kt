package com.eyther.lumbridge.games.duststorm.presentation

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import com.eyther.lumbridge.games.duststorm.presentation.board.StormFinger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StormFingerTest {
    private val finger = StormFinger()

    @Test
    fun aShortPullIsAsFastAsALongOne() {
        finger.onDown(Offset(x = 100f, y = 100f))
        assertEquals(StormWay.Still, finger.way)

        finger.onMove(Offset(x = 108f, y = 100f))
        assertEquals(StormWay(x = 1f, y = 0f), finger.way)

        finger.onMove(Offset(x = 300f, y = 100f))
        assertEquals(StormWay(x = 1f, y = 0f), finger.way)

        finger.onUp(Offset(x = 300f, y = 100f))
        assertNull(finger.way)
    }

    @Test
    fun turningBackTakesASmallMove() {
        finger.onDown(Offset.Zero)
        finger.onMove(Offset(x = 300f, y = 0f))
        finger.onMove(Offset(x = 260f, y = 0f))

        assertEquals(StormWay(x = -1f, y = 0f), finger.way)
    }

    @Test
    fun aFingerThatStaysDownGoesOnAfterAPage() {
        finger.onDown(Offset.Zero)
        finger.letGo()

        finger.onMove(Offset(x = 50f, y = 0f))
        assertEquals(StormWay.Still, finger.way)
        finger.onMove(Offset(x = 50f, y = 20f))
        assertEquals(StormWay(x = 0f, y = 1f), finger.way)
    }
}
