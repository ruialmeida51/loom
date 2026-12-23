package com.eyther.lumbridge.games.quietcolours.data.drawing

import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import com.eyther.lumbridge.games.quietcolours.domain.PieceMapMaker
import com.eyther.lumbridge.games.quietcolours.domain.datasource.PieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceMapDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Draws every piece in a colour of its own, then reads which colour ended up on top. */
class DrawnPieceMapDataSource(
    // Each one needs room for a full picture while it is worked out, so only a few at once.
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default.limitedParallelism(4),
) : PieceMapDataSource {

    private val mutex = Mutex()

    // Several screens show the same few pictures, and one takes a moment to work out.
    private val kept = linkedMapOf<String, PieceMapDomain>()

    override suspend fun getPieceMap(picture: PictureDomain): PieceMapDomain =
        mutex.withLock { kept[picture.id] }
            // Outside the lock, so a gallery is worked out side by side.
            ?: withContext(dispatcher) { draw(picture) }.also { keep(id = picture.id, map = it) }

    private suspend fun keep(id: String, map: PieceMapDomain) =
        mutex.withLock {
            kept[id] = map
            if (kept.size > KEPT_MAPS) kept.remove(kept.keys.first())
        }

    private fun draw(picture: PictureDomain): PieceMapDomain {
        val width = PictureDomain.WIDTH * POINTS_PER_UNIT
        val height = PictureDomain.HEIGHT * POINTS_PER_UNIT
        val image = ImageBitmap(width = width, height = height)
        val canvas = Canvas(image)
        val paint = Paint().apply { isAntiAlias = false }
        canvas.scale(POINTS_PER_UNIT.toFloat(), POINTS_PER_UNIT.toFloat())
        picture.pieces.forEachIndexed { index, piece ->
            paint.color = Color(OPAQUE or (index + 1))
            canvas.drawPath(piece.toPath(), paint)
        }
        val owners = IntArray(width * height)
        image.readPixels(owners)
        for (point in owners.indices) owners[point] = owners[point] and COLOUR_BITS

        return PieceMapMaker(
            owners = owners,
            width = width,
            pointsPerUnit = POINTS_PER_UNIT,
            pieceCount = picture.pieces.size,
        )
            .make()
    }

    private companion object {
        const val POINTS_PER_UNIT = 2
        // Every drawn picture, a page of patterns and the one being coloured.
        const val KEPT_MAPS = 20
        const val OPAQUE = 0xFF shl 24
        const val COLOUR_BITS = 0xFFFFFF
    }
}
