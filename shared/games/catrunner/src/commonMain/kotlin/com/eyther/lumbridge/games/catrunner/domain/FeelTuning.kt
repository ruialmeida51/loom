package com.eyther.lumbridge.games.catrunner.domain

/**
 * How the cat moves: what it does in seconds and pixels of the drawings. Going down is much the
 * heaviest, so a landing is where it was aimed.
 */
internal object FeelTuning {
    const val STEP = 1f / 120

    // The pull while a jump is held, after it is let go, and on the way down.
    const val RISING = 1_000f
    const val CUT_SHORT = 2_500f
    const val FALLING = 2_300f
    const val JUMP = 440f
    const val LEAST_HELD = 0.07f
    const val FASTEST_FALL = 640f

    // A press still counts this long after an edge, and this long before a landing.
    const val LATE = 0.09f
    const val EARLY = 0.13f

    // This far below an edge still counts as on it.
    const val FORGIVING_EDGE = 15f
    const val FORGIVING_AWNING = 44f

    const val DASH_UP = 50f
    const val DASH_FASTER = 2.1f
    const val DASH_SECONDS = 0.2f
    const val DASH_PULL = 260f

    const val SLIDE_SECONDS = 0.6f
    const val LONGEST_SLIDE = 1.1f
    const val SLIDE_FASTER = 1.12f
    const val SLIDE_WAITS = 0.4f

    const val SLAM = 760f
    const val SLAM_REACH = 44f
    const val THROUGH_PLANKS = 260f

    // The press that begins a swipe may already have become a jump. It is taken back.
    const val TAKEN_BACK = 0.2f

    const val CLIMBING = 460f
    const val GRABS = 40f
    const val HIGHEST_WALL = 110f

    const val PIGEON = 420f
    const val AWNING = 500f
    const val AWNING_AFTER_SLAM = 640f

    // After a bump the cat is slow for a moment, and nothing else hurts for a little longer.
    const val BUMPED_SECONDS = 0.5f
    const val BUMPED_SPEED = 0.55f
    const val SAFE_SECONDS = 1.3f
    const val SAFE_AFTER_BUBBLE = 0.6f

    // A crate leaves her hand this long before the cat is there, and flies this long.
    const val THROWN_BEFORE = 1.55f
    const val CRATE_FLIES = 0.55f

    const val MAGNET_REACH = 74f

    // How far behind she is. Caught means bumping into something while she is close.
    const val FAR_BEHIND = 150f
    const val BEHIND_IN_CHASE = 74f
    const val CLOSE_BEHIND = 50f

    // How long she takes to wake up, and how quickly she comes closer and lets go again.
    const val WAKES_IN = 0.55f
    const val CATCHES_UP = 3.2f
    const val FALLS_BACK = 0.8f

    // Where the first leap ends: on her stall, this high.
    const val STALL_TOP = 14f
}
