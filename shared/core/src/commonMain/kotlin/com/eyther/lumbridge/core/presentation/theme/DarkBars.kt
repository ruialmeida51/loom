package com.eyther.lumbridge.core.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.staticCompositionLocalOf

// How many dark places are on show, so the bars of the phone turn light with them and back again.
internal val LocalDarkPages = staticCompositionLocalOf<MutableIntState?> { null }

/** Makes the phone's own bars readable over a dark page, for as long as it is on show. */
@Composable
fun DarkBars() {
    val darkPages = LocalDarkPages.current
    DisposableEffect(darkPages) {
        darkPages?.let { it.intValue++ }
        onDispose { darkPages?.let { it.intValue-- } }
    }
}
