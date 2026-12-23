package com.eyther.lumbridge.games.shedwar.presentation.board

import androidx.compose.ui.geometry.Offset
import com.eyther.lumbridge.games.shedwar.domain.model.SideDomain

/** Where everything stands. Both sheds and what is between them, in board units. */
internal object Garden {
    const val GROUND = 330f
    const val WIDTH = 560f
    const val SHED_SCALE = 1.25f

    // What there is to see behind each shed.
    const val BEYOND = 108f

    // From a door to the middle of its shed.
    const val DOOR = 30f
    const val SHED_Y = GROUND + 4 - 42 * SHED_SCALE

    fun shed(side: SideDomain): Offset = Offset(
        x = if (side == SideDomain.YOU) -DOOR else WIDTH + DOOR,
        y = SHED_Y,
    )

    /** A turret on the shelf that goes up from the roof. */
    fun turret(side: SideDomain, place: Int): Offset =
        shed(side) + Offset(x = 0f, y = -82f - place * 34)
}
