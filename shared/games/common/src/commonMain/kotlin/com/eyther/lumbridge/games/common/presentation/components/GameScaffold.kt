package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.core.presentation.components.toolbar.Toolbar

/** The frame of a page around a game. Play itself takes the whole screen instead. */
@Composable
fun GameScaffold(
    title: String,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (padding: PaddingValues) -> Unit,
) {
    Scaffold(
        topBar = {
            Toolbar(
                text = title,
                showBackButton = true,
                onBack = onBack,
                actions = actions,
            )
        },
        content = content,
    )
}
