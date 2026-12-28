package com.eyther.lumbridge.games.duststorm.presentation

import com.eyther.lumbridge.games.duststorm.presentation.board.StormGuide
import com.eyther.lumbridge.games.duststorm.presentation.board.StormLesson
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StormGuideTest {
    private val guide = StormGuide(first = StormLesson.WALK)

    @Test
    fun eachLessonWaitsUntilItIsDone() {
        guide.onFrame(seconds = 10f, walks = false, cleared = 0, level = 1)
        assertEquals(StormLesson.WALK, guide.lesson)

        guide.onFrame(seconds = 1f, walks = true, cleared = 1, level = 1)
        assertEquals(StormLesson.FIRES, guide.lesson)

        guide.onFrame(seconds = 1f, walks = true, cleared = 1, level = 1)
        assertEquals(StormLesson.FIRES, guide.lesson, "There is time to read it")

        guide.onFrame(seconds = 3f, walks = true, cleared = 1, level = 1)
        assertEquals(StormLesson.CRUMBS, guide.lesson)

        guide.onFrame(seconds = 1f, walks = true, cleared = 5, level = 2)
        assertNull(guide.lesson)
    }
}
