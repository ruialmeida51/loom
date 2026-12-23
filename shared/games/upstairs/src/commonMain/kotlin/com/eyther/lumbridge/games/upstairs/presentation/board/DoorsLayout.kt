package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.ui.geometry.Offset

private const val FIRST_ROW = 690f
private const val ROW_HEIGHT = 124f
private const val FIRST_LANE = 78f
private const val LANE_WIDTH = 117f
private const val STAGGER = 10f

internal val BossDoor = Offset(x = 195f, y = 162f)

/** Where each door stands on the wall. The rows lean a little left and right. */
internal fun doorPlace(row: Int, lane: Int): Offset = Offset(
    x = FIRST_LANE + lane * LANE_WIDTH + if (row % 2 == 0) -STAGGER else STAGGER,
    y = FIRST_ROW - row * ROW_HEIGHT,
)
