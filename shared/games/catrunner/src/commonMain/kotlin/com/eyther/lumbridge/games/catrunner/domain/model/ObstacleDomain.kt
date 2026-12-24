package com.eyther.lumbridge.games.catrunner.domain.model

private const val HALF_CAT = 15f
private const val CAT_TALL = 34f
private const val STILL_ON_TOP = 5f

/** Something on a roof that has to be jumped, or run under. */
class ObstacleDomain(val kind: ObstacleKindDomain, val x: Float) {
    val end: Float get() = x + kind.width

    var gone: Boolean = false
        internal set

    // The least room there was between it and the cat above it. Null until the cat is there.
    internal var clearance: Float? = null
    internal var passed: Boolean = false

    internal fun isReachedBy(cat: CatDomain): Boolean = cat.x + HALF_CAT > x

    internal fun isBehind(cat: CatDomain): Boolean = cat.x - HALF_CAT >= end

    /** @param floor the height of the roof it is on. */
    internal fun isHitBy(cat: CatDomain, floor: Float): Boolean {
        val lowest = if (kind.under == 0f) floor + 1 else floor - (kind.under - CAT_TALL)
        val overlaps = isReachedBy(cat) && !isBehind(cat)
        return overlaps && cat.y > floor - kind.height + STILL_ON_TOP && cat.y <= lowest
    }
}
