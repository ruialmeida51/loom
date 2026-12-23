package com.eyther.lumbridge.games.quietcolours.domain

import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PatternsTest {
    private val getPattern = GetPatternUseCase()

    @Test
    fun aNumberAlwaysMakesTheSamePicture() {
        assertEquals(getPattern(12), getPattern(12))
        assertTrue(getPattern(12) != getPattern(13))
    }

    @Test
    fun everyPatternHasEnoughToColourAndOnlyColoursItOwns() {
        (1..400).map(getPattern::invoke).forEach { picture ->
            val colours = picture.pieces.map { it.colour }

            assertTrue(picture.pieces.size in 60..1500, "${picture.id}: ${picture.pieces.size}")
            assertTrue(colours.all { it in 1..picture.palette.size }, picture.id)
            assertTrue(colours.distinct().size >= 5, "${picture.id}: ${colours.distinct()}")
        }
    }

    @Test
    fun aPageOfSixShowsEveryKind() {
        val pages = (0..20).map { page -> (1..6).map { getPattern(page * 6 + it) } }

        assertTrue(pages.all { page -> page.map(PictureDomain::title).distinct().size >= 4 })
    }
}
