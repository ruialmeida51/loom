package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins

private val HudHeight = 52.dp
private val ControlsHeight = 72.dp
private val WidestHud = 480.dp

/**
 * A board on the whole screen with everything that floats over it.
 *
 * @param board is given how much of its ends the rest covers.
 * @param note is said just above [controls], such as a [GameNote].
 */
@Composable
fun GameTable(
    board: @Composable (margins: BoardMargins) -> Unit,
    hud: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    note: @Composable () -> Unit = {},
    controls: @Composable RowScope.() -> Unit,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    Box(modifier.fillMaxSize()) {
        board(
            BoardMargins(
                above = insets.calculateTopPadding() + HudHeight,
                below = insets.calculateBottomPadding() + ControlsHeight,
            ),
        )
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = WidestHud)
                .padding(horizontal = 10.dp, vertical = LoomSpacing.small),
        ) {
            hud()
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .heightIn(min = ControlsHeight),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            note()
            Row(
                modifier = Modifier.padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = controls,
            )
        }
    }
}
