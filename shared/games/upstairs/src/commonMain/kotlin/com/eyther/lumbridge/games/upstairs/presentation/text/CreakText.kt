package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.creak_bosses
import com.eyther.lumbridge.games.upstairs.generated.resources.creak_fluff
import com.eyther.lumbridge.games.upstairs.generated.resources.creak_hits
import com.eyther.lumbridge.games.upstairs.generated.resources.creak_life
import com.eyther.lumbridge.games.upstairs.generated.resources.creak_tea
import com.eyther.lumbridge.games.upstairs.generated.resources.creaks_none
import org.jetbrains.compose.resources.stringResource

/** The harder settings that are on, or that none is. */
@Composable
internal fun creaksText(creaks: Int): String {
    if (creaks == 0) return stringResource(Res.string.creaks_none)
    return listOf(
        stringResource(Res.string.creak_life),
        stringResource(Res.string.creak_hits),
        stringResource(Res.string.creak_tea),
        stringResource(Res.string.creak_fluff),
        stringResource(Res.string.creak_bosses),
    ).take(creaks).joinToString(", ")
}
