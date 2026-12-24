package com.eyther.lumbridge.games.quietcolours.data.resources

import com.eyther.lumbridge.games.quietcolours.domain.datasource.PictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PieceDomain
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Reads the drawn pictures. Each line of a file is one piece: colour, x, y and its outline. */
class ResourcePictureDataSource(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : PictureDataSource {

    private val mutex = Mutex()

    // The Games page, the gallery and each picture all ask, and the files never change.
    private var kept: List<PictureDomain>? = null

    override suspend fun getPictures(): List<PictureDomain> =
        mutex.withLock { kept ?: readPictures().also { kept = it } }

    private suspend fun readPictures(): List<PictureDomain> = withContext(dispatcher) {
        DrawnPictures.map { drawn ->
            val file = Res.readBytes("files/pictures/${drawn.id}.txt").decodeToString()

            PictureDomain(
                id = drawn.id,
                title = drawn.title,
                palette = drawn.palette,
                pieces = file.lines().filter(String::isNotBlank).map(::readPiece),
            )
        }
    }

    private fun readPiece(line: String): PieceDomain {
        val (colour, offsetX, offsetY, outline) = line.split(" ", limit = 4)

        return PieceDomain(
            colour = colour.toInt(),
            outline = outline,
            offsetX = offsetX.toFloat(),
            offsetY = offsetY.toFloat(),
        )
    }
}
