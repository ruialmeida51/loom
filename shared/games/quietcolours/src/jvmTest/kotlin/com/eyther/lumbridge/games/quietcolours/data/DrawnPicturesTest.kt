package com.eyther.lumbridge.games.quietcolours.data

import com.eyther.lumbridge.games.quietcolours.data.drawing.DrawnPieceMapDataSource
import com.eyther.lumbridge.games.quietcolours.data.resources.ResourcePictureDataSource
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
            assertTrue(pieces.size in PIECES, "${picture.id} has ${pieces.size} pieces")
        }
    }

    private companion object {
        // Fewer is over before it begins, and more stops being fun (asked for on 24 December).
        val PIECES = 100..300
    }
}
