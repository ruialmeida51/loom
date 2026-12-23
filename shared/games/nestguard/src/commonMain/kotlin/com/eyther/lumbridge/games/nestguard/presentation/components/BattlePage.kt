package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestBattle
import com.eyther.lumbridge.games.nestguard.domain.battle.NestRules
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.asleep
import com.eyther.lumbridge.games.nestguard.generated.resources.board
import com.eyther.lumbridge.games.nestguard.generated.resources.breath_out
import com.eyther.lumbridge.games.nestguard.generated.resources.pick_helper
import com.eyther.lumbridge.games.nestguard.generated.resources.speed
import com.eyther.lumbridge.games.nestguard.generated.resources.speed_value
import com.eyther.lumbridge.games.nestguard.presentation.board.BreathDrawing
import com.eyther.lumbridge.games.nestguard.presentation.board.NestScene
import com.eyther.lumbridge.games.nestguard.presentation.text.moveText
import com.eyther.lumbridge.games.nestguard.presentation.text.text
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import org.jetbrains.compose.resources.stringResource

private val RoomArea = PlayArea(top = 108f, bottom = 668f)
private val StatusHeight = 106.dp
private val MaxStatusWidth = 480.dp

/** The room itself with everything that floats over it. */
@Composable
internal fun BattlePage(
    state: NestGuardState,
    rules: NestRules,
    battle: NestBattle,
    sprites: SpriteSheet,
    actions: BattleActions,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val scene = rememberNestScene(battle = battle, sprites = sprites, actions = actions)
    val boardLabel = stringResource(Res.string.board)
    Box(Modifier.fillMaxSize()) {
        GameBoard(
            modifier = Modifier
                .fillMaxSize()
                .testTag("nest_board")
                .semantics { contentDescription = boardLabel },
            scene = scene,
            playArea = RoomArea,
            margins = BoardMargins(
                above = insets.calculateTopPadding() + StatusHeight,
                below = insets.calculateBottomPadding() + HeroDockHeight,
            ),
            running = state.away == null,
            touch = scene,
        )
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = MaxStatusWidth)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BattleStatus(
                state = state,
                rules = rules,
                sprites = sprites,
                onLeave = actions.onLeave,
                onGoal = actions.onGoal,
            )
            state.notice?.let { notice -> NoticePill(notice.text()) }
        }
        Column(Modifier.align(Alignment.BottomCenter)) {
            OverTheDock(state = state, sprites = sprites, actions = actions)
            HeroDock(
                state = state,
                rules = rules,
                sprites = sprites,
                onBigMove = actions.onBigMove,
                onLevelUp = actions.onLevelUp,
            )
        }
    }
}

@Composable
private fun OverTheDock(state: NestGuardState, sprites: SpriteSheet, actions: BattleActions) {
    val offer = state.progress.offer
    if (offer.isNotEmpty() && !state.offerLater) {
        HelperOffer(
            modifier = Modifier.padding(LoomSpacing.small),
            helpers = offer,
            climbing = state.progress.climbing,
            sprites = sprites,
            onHelper = actions.onHelper,
            onLater = { actions.onHelperLater(true) },
        )
        return
    }
    val speedLabel = stringResource(Res.string.speed, state.speed)
    Row(Modifier.fillMaxWidth().padding(10.dp)) {
        if (offer.isNotEmpty()) {
            LoomButton(
                modifier = Modifier.testTag("nest_pick_helper"),
                text = stringResource(Res.string.pick_helper),
                onClick = { actions.onHelperLater(false) },
                compact = true,
            )
        }
        Spacer(Modifier.weight(1f))
        FloatingControl(
            modifier = Modifier.testTag("nest_speed"),
            label = speedLabel,
            onClick = actions.onSpeed,
        ) {
            Text(
                text = stringResource(Res.string.speed_value, state.speed),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun NoticePill(text: String) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = LoomColors.snackbar,
        contentColor = LoomColors.onSnackbar,
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun rememberNestScene(
    battle: NestBattle,
    sprites: SpriteSheet,
    actions: BattleActions,
): NestScene {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val current by rememberUpdatedState(actions)
    val moveNames = HeroDomain.entries.associateWith { stringResource(it.moveText) }
    val breatheIn = stringResource(Res.string.asleep)
    val breatheOut = stringResource(Res.string.breath_out)
    return remember(battle, sprites, letters, breatheIn) {
        NestScene(
            battle = battle,
            sprites = sprites,
            breath = BreathDrawing(
                letters = letters,
                breatheIn = breatheIn,
                breatheOut = breatheOut,
            ),
            letters = letters,
            sounds = sounds,
            moveNames = moveNames,
            onPlayed = { seconds -> current.onPlayed(seconds) },
            onHeroMoved = { hero, spot -> current.onHeroMoved(hero, spot) },
        )
    }
}
