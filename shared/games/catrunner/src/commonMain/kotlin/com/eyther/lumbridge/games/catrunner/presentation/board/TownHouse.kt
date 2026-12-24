package com.eyther.lumbridge.games.catrunner.presentation.board

/**
 * @param roll picks its top out of ten, so that the same street stands in every skyline.
 * @param windows which of its twelve are lit.
 */
internal data class TownHouse(
    val height: Float,
    val width: Float,
    val roll: Int,
    val windows: List<Boolean>,
)
