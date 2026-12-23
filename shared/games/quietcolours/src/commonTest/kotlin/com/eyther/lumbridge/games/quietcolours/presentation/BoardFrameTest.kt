package com.eyther.lumbridge.games.quietcolours.presentation

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceSpotDomain
import com.eyther.lumbridge.games.quietcolours.presentation.board.BoardFrame
import com.eyther.lumbridge.games.quietcolours.presentation.board.Viewport
import com.eyther.lumbridge.games.quietcolours.presentation.board.zoomedTo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BoardFrameTest {
    private val frame = BoardFrame(
        width = 390f,
        height = 844f,
        top = 60f,
        bottom = 76f,
        density = 1f,
    )

    @Test
    fun theWholePictureSitsBetweenTheControls() {
        val view = frame.whole
        val height = PictureDomain.HEIGHT * frame.scale(view.zoom)

        assertTrue(view.y >= frame.top)
        assertTrue(view.y + height <= frame.height - frame.bottom + 0.01f)
        assertEquals(frame.width - view.x, view.x + PictureDomain.WIDTH * frame.scale(1f), 0.01f)
    }

    @Test
    fun lettingGoNeverLeavesAGapOrTooMuchZoom() {
        val far = Viewport(zoom = 40f, x = 9_000f, y = -90_000f)
        val settled = frame.settled(far)

        assertEquals(BoardFrame.MAX_ZOOM, settled.zoom)
        assertEquals(0f, settled.x)
        assertEquals(
            frame.height - frame.bottom,
            settled.y + PictureDomain.HEIGHT * frame.scale(settled.zoom),
            0.5f,
        )
        assertEquals(frame.whole, frame.settled(Viewport(zoom = 0.2f, x = 50f, y = 50f)))
    }

    @Test
    fun aTinyWindowStillHasRoomForThePicture() {
        val tiny = frame.copy(height = 300f, top = 84f, bottom = 238f)

        assertTrue(tiny.scale(1f) > 0f)
        assertEquals(84f, tiny.whole.y, 0.5f)
        assertEquals(tiny.whole, tiny.settled(tiny.whole))
    }

    @Test
    fun aFingerCanStretchPastTheEdgeButOnlyALittle() {
        val pulled = frame.stretched(
            wanted = frame.whole.copy(x = frame.whole.x + 2_000f),
            pivot = Offset.Zero,
        )

        assertTrue(pulled.x > frame.whole.x)
        assertTrue(pulled.x < frame.width)
    }

    @Test
    fun zoomingKeepsWhatIsUnderTheFingersThere() {
        val pivot = Offset(x = 100f, y = 300f)
        val before = frame.whole
        val after = before.zoomedTo(zoom = 3f, pivot = pivot)

        assertEquals(
            (pivot.x - before.x) / frame.scale(before.zoom),
            (pivot.x - after.x) / frame.scale(after.zoom),
            0.01f,
        )
    }

    @Test
    fun aPieceInTheMiddleIsBroughtToTheMiddle() {
        val spot = PieceSpotDomain(x = 180f, y = 320f, radius = 4f)
        val view = frame.showing(spot = spot, zoom = 4f)

        assertEquals(195f, view.x + spot.x * frame.scale(4f), 0.5f)
    }
}
