package com.eyther.lumbridge.games.common.presentation.board

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import com.pandulapeter.kubriko.Kubriko
import com.pandulapeter.kubriko.KubrikoViewport
import com.pandulapeter.kubriko.manager.ActorManager
import com.pandulapeter.kubriko.manager.StateManager

/**
 * Plays [scene] on Kubriko, the game engine: it moves the scene on every frame and draws it.
 * Nothing moves while the app is in the background.
 *
 * @param playArea is always whole on the screen, clear of [margins].
 * @param running false holds the scene still, for a page on top of it.
 * @param touch hears fingers in board units.
 */
@Composable
fun GameBoard(
    scene: GameScene,
    playArea: PlayArea,
    modifier: Modifier = Modifier,
    margins: BoardMargins = BoardMargins(),
    running: Boolean = true,
    touch: BoardTouch? = null,
) {
    val currentScene by rememberUpdatedState(scene)
    val currentFrame by rememberUpdatedState { density: Density, screen: Size ->
        density.boardFrame(screen = screen, playArea = playArea, margins = margins)
    }
    val stateManager = remember { StateManager.newInstance(shouldAutoStart = false) }
    val kubriko = remember {
        Kubriko.newInstance(
            stateManager,
            ActorManager.newInstance(
                initialActors = listOf(
                    SceneActor(scene = { currentScene }, frame = { currentFrame(this, size) }),
                ),
            ),
        )
    }
    val focused by stateManager.isFocused.collectAsState()
    LaunchedEffect(running, focused) {
        stateManager.updateIsRunning(running && focused)
    }
    DisposableEffect(kubriko) {
        onDispose { kubriko.dispose() }
    }
    Box(
        modifier
            .clipToBounds()
            .boardTouch(touch = touch, frame = { screen -> currentFrame(this, screen) }),
    ) {
        KubrikoViewport(kubriko = kubriko, windowInsets = WindowInsets())
    }
}
