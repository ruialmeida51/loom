package com.eyther.lumbridge.games.shedwar.presentation.board

private const val FOLLOWS = 1.6f
private const val RESTS = 3f

// Your shed, on a phone.
private const val FIRST_LOOK = 87f

/** Looks at where the fighting is. A finger can look elsewhere for a moment. */
internal class WarCamera {
    private var restFor = 0f

    // What is in the middle of the board.
    var at = FIRST_LOOK
        private set

    fun follow(target: Float, seconds: Float) {
        restFor -= seconds
        if (restFor > 0) return
        at += (target - at) * (seconds * FOLLOWS).coerceAtMost(1f)
    }

    fun drag(by: Float) {
        at -= by
        restFor = RESTS
    }

    /** Never looks past the sheds. A wide screen has room for all of it and stays in the middle. */
    fun keepWithin(width: Float) {
        val from = width / 2 - Garden.BEYOND
        val to = Garden.WIDTH + Garden.BEYOND - width / 2
        at = if (from >= to) Garden.WIDTH / 2 else at.coerceIn(from, to)
    }
}
