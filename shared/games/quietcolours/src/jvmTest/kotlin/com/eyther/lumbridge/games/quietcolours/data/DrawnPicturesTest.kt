package com.eyther.lumbridge.games.quietcolours.data

import com.eyther.lumbridge.games.quietcolours.data.drawing.DrawnPieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.data.resources.ResourcePictureDataSource
import com.eyther.lumbridge.games.quietcolours.domain.model.GalleryDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class DrawnPicturesTest {

    @Test
    fun everyNumberInEveryPictureHasSomethingToColour() = runBlocking {
        val maps = DrawnPieceMapDataSource()
        for (picture in ResourcePictureDataSource().getPictures()) {
            val pieces = maps.getPieceMap(picture = picture).colourable
            val numbers = pieces.map { picture.pieces[it].colour }.toSet()

            assertEquals((1..picture.palette.size).toSet(), numbers, picture.id)
            val wanted = when {
                picture.palette.size > BIG_COLOURS -> HARDEST_PIECES
                picture.palette.size > MOST_COLOURS -> BIG_PIECES
                else -> PIECES
            }
            assertTrue(pieces.size in wanted, "${picture.id} has ${pieces.size} pieces")
        }
    }

    private companion object {
        // Fewer is over before it begins. The big ones are for people who want to look hard.
        const val MOST_COLOURS = 26
        const val BIG_COLOURS = 48
        val PIECES = 100..300
        val BIG_PIECES = GalleryDomain.BIG_FROM..1_000
        val HARDEST_PIECES = GalleryDomain.HARDEST_FROM..1_500
    }
}
