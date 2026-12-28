package com.eyther.lumbridge.games.catrunner.domain

import com.eyther.lumbridge.games.catrunner.domain.level.LevelBuilder
import com.eyther.lumbridge.games.catrunner.domain.level.LevelPart
import com.eyther.lumbridge.games.catrunner.domain.level.tall
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val STEPS_MOST = 2_000

class EscapeRunTest {
    private val step = tall(
        """
                ########
        ########
        """,
    )

    @Test
    fun aSwipeWhileClimbingDoesNotSpoilTheNextJump() {
        val run = EscapeRun(LevelBuilder(number = 1).build(listOf(LevelPart.Roofs(step))))
        run.onPress()
        run.onRelease()
        run.stepUntil { cat.climbs != null }

        run.onSwipeDown()
        run.onRelease()
        run.stepUntil { cat.onFeet }
        assertFalse(run.cat.slams)

        run.onPress()
        repeat(times = 5) { run.step() }
        assertTrue(run.cat.rising > 0, "It jumps")
    }

    private fun EscapeRun.stepUntil(isThere: EscapeRun.() -> Boolean) {
        repeat(STEPS_MOST) {
            if (isThere()) return
            step()
        }
        error("It never gets there")
    }
}
