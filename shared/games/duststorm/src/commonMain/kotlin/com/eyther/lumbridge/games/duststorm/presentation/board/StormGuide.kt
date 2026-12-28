package com.eyther.lumbridge.games.duststorm.presentation.board

private const val WALKS_FOR = 0.8f
private const val READS_FOR = 3f

/** What a first night explains, one thing at a time. */
internal enum class StormLesson { WALK, FIRES, CRUMBS }

/**
 * Moves on once somebody has done what it asks, and has had the time to read it.
 *
 * @param first where it starts, or null when there is nothing to explain.
 */
internal class StormGuide(first: StormLesson?) {
    private var walkedFor = 0f
    private var shownFor = 0f
    var lesson: StormLesson? = first
        private set

    fun onFrame(seconds: Float, walks: Boolean, cleared: Int, level: Int) {
        shownFor += seconds
        if (walks) walkedFor += seconds
        when (lesson) {
            StormLesson.WALK -> if (walkedFor > WALKS_FOR) show(StormLesson.FIRES)
            StormLesson.FIRES ->
                if (cleared > 0 && shownFor > READS_FOR) show(StormLesson.CRUMBS)
            StormLesson.CRUMBS -> if (level > 1) show(null)
            null -> Unit
        }
    }

    private fun show(next: StormLesson?) {
        lesson = next
        shownFor = 0f
    }
}
