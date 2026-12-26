package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.toolbar.Toolbar

/**
 * The frame of a page around a game. Play itself takes the whole screen instead.
 *
 * @param showsSoundControl shows the switch for all that can be heard, on the pages with music.
 */
@Composable
fun GameScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    showsSoundControl: Boolean = true,
    content: @Composable (padding: PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            Toolbar(
                text = title,
                showBackButton = true,
                onBack = onBack,
                actions = {
                    actions()
                    if (showsSoundControl) SoundAction()
                },
            )
        },
        content = content,
    )
}
