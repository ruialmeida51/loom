package com.eyther.lumbridge.games.catrunner.domain.model

/** Something on a roof that has to be jumped. */
class ObstacleDomain(val kind: ObstacleKindDomain, val x: Float) {
    var gone: Boolean = false
        internal set

    // The least room there was between it and the cat above it. Null until the cat is there.
    internal var clearance: Float? = null
    internal var passed: Boolean = false
}
