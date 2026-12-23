package com.eyther.lumbridge.games.catrunner.presentation.board

/** @param windows which of its twelve are lit. */
internal data class TownHouse(
    val height: Float,
    val width: Float,
    val top: TownTop,
    val windows: List<Boolean>,
)
