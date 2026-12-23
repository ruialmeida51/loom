package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.floor_attic
import com.eyther.lumbridge.games.upstairs.generated.resources.floor_corridor
import com.eyther.lumbridge.games.upstairs.generated.resources.floor_higher
import com.eyther.lumbridge.games.upstairs.generated.resources.floor_landing
import org.jetbrains.compose.resources.stringResource

/** The three floors of the story have names. The ones after them only have numbers. */
@Composable
internal fun floorName(floor: Int): String = when (floor) {
    0 -> stringResource(Res.string.floor_landing)
    1 -> stringResource(Res.string.floor_corridor)
    2 -> stringResource(Res.string.floor_attic)
    else -> stringResource(Res.string.floor_higher, floor + 1)
}
