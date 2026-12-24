package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.GameNote
import com.eyther.lumbridge.games.common.presentation.components.SoundControl
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.presentation.text.text
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNote

private val WidestDock = 480.dp
internal val DockHeight = 82.dp
internal val OverDockHeight = 52.dp
internal val RailWidth = 120.dp

@Composable
internal fun BoxScope.UprightControls(
    glance: NestGlance,
    note: NestNote?,
    speed: Int,
    paused: Boolean,
    sprites: SpriteSheet,
    actions: BattleActions,
    powers: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .widthIn(max = WidestDock)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            LeaveControl(actions.onLeave)
            ButtonsPill(modifier = Modifier.weight(1.3f), glance = glance, sprites = sprites)
            LivesPill(
                modifier = Modifier.weight(1f),
                lives = glance.lives,
                sprites = sprites,
            )
            WavePill(modifier = Modifier.weight(1.4f), glance = glance)
            SoundControl()
        }
        if (note != null) GameNote(note.text())
    }
    Column(
        modifier = Modifier.align(Alignment.BottomCenter),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = WidestDock)
                .fillMaxWidth()
                .height(OverDockHeight)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PauseControl(paused = paused, onPaused = actions.onPaused)
            SpeedControl(speed = speed, onSpeed = actions.onSpeed)
            Spacer(Modifier.weight(1f))
            if (glance.next.isNotEmpty()) ComingNext(groups = glance.next, sprites = sprites)
        }
        Dock(glance = glance, onNextWave = actions.onNextWave, powers = powers)
    }
}

@Composable
private fun Dock(glance: NestGlance, onNextWave: () -> Unit, powers: @Composable () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(DockHeight),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.widthIn(max = WidestDock).padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                powers()
                NextWave(
                    modifier = Modifier.weight(1f),
                    glance = glance,
                    onNextWave = onNextWave,
                )
            }
        }
    }
}

@Composable
internal fun BoxScope.SidewaysControls(
    glance: NestGlance,
    note: NestNote?,
    speed: Int,
    paused: Boolean,
    sprites: SpriteSheet,
    actions: BattleActions,
    powers: @Composable () -> Unit,
) {
    Rail(Modifier.align(Alignment.CenterStart)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LeaveControl(actions.onLeave)
            PauseControl(paused = paused, onPaused = actions.onPaused)
        }
        ButtonsPill(modifier = Modifier.fillMaxWidth(), glance = glance, sprites = sprites)
        LivesPill(
            modifier = Modifier.fillMaxWidth(),
            lives = glance.lives,
            sprites = sprites,
        )
        WavePill(modifier = Modifier.fillMaxWidth(), glance = glance)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SpeedControl(speed = speed, onSpeed = actions.onSpeed)
            SoundControl()
        }
    }
    Rail(Modifier.align(Alignment.CenterEnd)) {
        powers()
        FloatingSurface {
            NextWave(
                modifier = Modifier.padding(LoomSpacing.extraSmall),
                glance = glance,
                onNextWave = actions.onNextWave,
            )
        }
    }
    Column(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (note != null) GameNote(note.text())
    }
    if (glance.next.isNotEmpty()) {
        ComingNext(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            groups = glance.next,
            sprites = sprites,
        )
    }
}

@Composable
private fun Rail(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .width(RailWidth)
            .padding(LoomSpacing.extraSmall),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
