package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.OnBoard
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMap
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.board
import com.eyther.lumbridge.games.nestguard.presentation.board.BoardLook
import com.eyther.lumbridge.games.nestguard.presentation.board.BoardView
import com.eyther.lumbridge.games.nestguard.presentation.board.NestScene
import com.eyther.lumbridge.games.nestguard.presentation.text.labelText
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGlance
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestNote
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotGlance
import org.jetbrains.compose.resources.stringResource

private val StatusHeight = 56.dp
private const val EDGE = 96f
private const val SPOT_TARGET = 48

/** The room with everything that floats over it. */
@Composable
internal fun BattlePage(
    glance: NestGlance,
    battle: NestBattle,
    choice: SpotChoice?,
    armed: PowerDomain?,
    note: NestNote?,
    speed: Int,
    paused: Boolean,
    finished: Boolean,
    sprites: SpriteSheet,
    actions: BattleActions,
) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val sideways = maxWidth > maxHeight
    val margins = if (sideways) {
        sidewaysMargins(width = maxWidth, height = maxHeight)
    } else {
        uprightMargins()
    }
    var pressed by remember { mutableStateOf<HelperDomain?>(null) }
    val scene = rememberNestScene(
        battle = battle,
        view = remember(sideways) { BoardView(sideways) },
        sprites = sprites,
        look = look(
            battle = battle,
            choice = choice,
            pressed = pressed,
            armed = armed,
            note = note,
        ),
        // Two pictures to choose from cover the room.
        held = paused || choice is SpotChoice.PickWay,
        finished = finished,
        actions = actions,
    )
    var boardAt by remember { mutableStateOf(Rect.Zero) }
    val boardLabel = stringResource(Res.string.board)
    GameBoard(
        modifier = Modifier
            .fillMaxSize()
            .testTag("nest_board")
            .onGloballyPositioned { boardAt = it.boundsInRoot() }
            .semantics { contentDescription = boardLabel },
        scene = scene,
        playArea = scene.view.playArea,
        margins = margins,
        touch = scene,
    )
    SpotLabels(
        spots = glance.spots,
        view = scene.view,
        margins = margins,
        onSpotTapped = { spot ->
            actions.onSpotTapped(spot)
            scene.showChange()
        },
    )
    val powers: @Composable () -> Unit = {
        Powers(
            glance = glance,
            armed = armed,
            sprites = sprites,
            scene = scene,
            boardAt = { boardAt },
            actions = actions,
        )
    }
    if (sideways) {
        SidewaysControls(
            glance = glance,
            note = note,
            speed = speed,
            paused = paused,
            sprites = sprites,
            actions = actions,
            powers = powers,
        )
    } else {
        UprightControls(
            glance = glance,
            note = note,
            speed = speed,
            paused = paused,
            sprites = sprites,
            actions = actions,
            powers = powers,
        )
    }
    if (choice != null) {
        SpotChoices(
            choice = choice,
            view = scene.view,
            margins = margins,
            sprites = sprites,
            actions = actions,
            onPressed = { helper -> pressed = helper },
        )
    }
}

@Composable
private fun uprightMargins(): BoardMargins {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    return BoardMargins(
        above = insets.calculateTopPadding() + StatusHeight,
        below = insets.calculateBottomPadding() + DockHeight + OverDockHeight,
    )
}

// The board is made smaller until there is room for the controls at both sides.
@Composable
private fun sidewaysMargins(width: Dp, height: Dp): BoardMargins {
    val direction = LocalLayoutDirection.current
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val sides = insets.calculateLeftPadding(direction) + insets.calculateRightPadding(direction)
    val board = (width - sides - RailWidth * 2) * (NestMap.WIDTH / NestMap.HEIGHT)
    val above = insets.calculateTopPadding()
    val below = insets.calculateBottomPadding()
    val spare = ((height - above - below - board) / 2).coerceAtLeast(0.dp)
    return BoardMargins(above = above + spare, below = below + spare)
}

private fun look(
    battle: NestBattle,
    choice: SpotChoice?,
    pressed: HelperDomain?,
    armed: PowerDomain?,
    note: NestNote?,
): BoardLook {
    val offered = when (choice) {
        is SpotChoice.Build -> choice.offers.map { it.helper }
        is SpotChoice.Improve, is SpotChoice.PickWay, null -> emptyList()
    }
    return BoardLook(
        chosen = choice?.spot,
        reaches = offered.associateWith(battle::reach),
        pressed = pressed,
        armed = armed,
        calling = note is NestNote.Build,
    )
}

@Composable
private fun rememberNestScene(
    battle: NestBattle,
    view: BoardView,
    sprites: SpriteSheet,
    look: BoardLook,
    held: Boolean,
    finished: Boolean,
    actions: BattleActions,
): NestScene {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val currentLook by rememberUpdatedState(look)
    val currentHeld by rememberUpdatedState(held)
    val currentFinished by rememberUpdatedState(finished)
    val currentActions by rememberUpdatedState(actions)
    return remember(battle, view, sprites, letters, sounds) {
        NestScene(
            battle = battle,
            view = view,
            sprites = sprites,
            letters = letters,
            sounds = sounds,
            look = { currentLook },
            held = { currentHeld },
            finished = { currentFinished },
            onPlayed = { seconds -> currentActions.onPlayed(seconds) },
            onTapped = { at -> currentActions.onBoardTapped(at) },
        )
    }
}

// Fingers go to the board itself. These say what is there, and let a screen reader tap it.
@Composable
private fun SpotLabels(
    spots: List<SpotGlance>,
    view: BoardView,
    margins: BoardMargins,
    onSpotTapped: (spot: Int) -> Unit,
) {
    spots.forEachIndexed { index, spot ->
        val label = spot.labelText(index + 1)
        OnBoard(at = view.place(spot.at), playArea = view.playArea, margins = margins) {
            Box(
                Modifier
                    .size(SPOT_TARGET.dp)
                    .testTag("nest_spot_${index + 1}")
                    .semantics {
                        contentDescription = label
                        role = Role.Button
                        onClick { onSpotTapped(index); true }
                    },
            )
        }
    }
}

@Composable
private fun SpotChoices(
    choice: SpotChoice,
    view: BoardView,
    margins: BoardMargins,
    sprites: SpriteSheet,
    actions: BattleActions,
    onPressed: (helper: HelperDomain?) -> Unit,
) {
    if (choice is SpotChoice.PickWay) {
        WayPage(
            choice = choice,
            sprites = sprites,
            onWay = actions.onWay,
            onSell = actions.onSell,
            onClose = { actions.onSpotTapped(choice.spot) },
        )
        return
    }
    val at = view.place(choice.at)
    val facing = facing(at = at, room = view.room)
    OnBoard(at = at, playArea = view.playArea, margins = margins) {
        when (choice) {
            is SpotChoice.Build -> BuildMenu(
                offers = choice.offers,
                facing = facing,
                sprites = sprites,
                onBuild = actions.onBuild,
                onPressed = onPressed,
            )
            is SpotChoice.Improve -> ImproveMenu(
                choice = choice,
                facing = facing,
                sprites = sprites,
                onLevelUp = actions.onLevelUp,
                onSell = actions.onSell,
            )
            is SpotChoice.PickWay -> Unit
        }
    }
}

// Away from whatever edge is close, so that every choice is on the screen.
private fun facing(at: Offset, room: Rect): Float? = when {
    at.x < room.left + EDGE -> 0f
    at.x > room.right - EDGE -> 180f
    at.y < room.top + EDGE -> 90f
    at.y > room.bottom - EDGE -> 270f
    else -> null
}
