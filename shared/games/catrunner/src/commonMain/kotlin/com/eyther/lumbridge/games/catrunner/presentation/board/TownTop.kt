package com.eyther.lumbridge.games.catrunner.presentation.board

/** @param stands it is no house at all, and has no windows. */
internal enum class TownTop(val stands: Boolean = false) {
    FLAT,
    POINTED,
    CHIMNEY,
    DOME,
    SNOWED,
    TENT,
    TREE(stands = true),
    FIR(stands = true),
    CRANE(stands = true),
    MAST(stands = true),
}
