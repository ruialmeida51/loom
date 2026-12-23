package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSoftButton
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.OnBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.fight.FightFoe
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.plan
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.board_label
import com.eyther.lumbridge.games.upstairs.generated.resources.end_turn
import com.eyther.lumbridge.games.upstairs.generated.resources.foe_label
import com.eyther.lumbridge.games.upstairs.generated.resources.play_card
import com.eyther.lumbridge.games.upstairs.presentation.text.name
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.text
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.FightGlance
import org.jetbrains.compose.resources.stringResource

private val TableArea = PlayArea(top = 78f, bottom = 838f)
private val StatusHeight = 62.dp
private val EndTurnPlace = Offset(x = 195f, y = 612f)

/** A fight, with the cards in the hand along the bottom. */
@Composable
internal fun FightPage(
    climb: ClimbDomain,
    fight: StairsFight,
    glance: FightGlance,
    sprites: SpriteSheet,
    paused: Boolean,
    onPlayed: (seconds: Float) -> Unit,
    onCard: (index: Int, target: FightFoe?) -> Unit,
    onTurnEnded: () -> Unit,
    onPause: () -> Unit,
    onCards: () -> Unit,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val margins = BoardMargins(
        above = insets.calculateTopPadding() + StatusHeight,
        below = insets.calculateBottomPadding(),
    )
    val scene = rememberFightScene(
        climb = climb,
        fight = fight,
        sprites = sprites,
        onPlayed = onPlayed,
        onCard = onCard,
    )
    Box(Modifier.fillMaxSize()) {
        GameBoard(
            modifier = Modifier
                .fillMaxSize()
                .testTag("stairs_fight")
                .fightSemantics(glance = glance, mostLife = climb.mostLife, onCard = onCard),
            scene = scene,
            playArea = TableArea,
            margins = margins,
            running = !paused,
            touch = scene,
        )
        ClimbStatus(
            modifier = Modifier.align(Alignment.TopCenter),
            climb = climb,
            life = glance.life,
            sprites = sprites,
            onPause = onPause,
            onCards = onCards,
        )
        if (scene.lifted == null) {
            OnBoard(at = EndTurnPlace, playArea = TableArea, margins = margins) {
                EndTurn(nothingLeft = glance.playable.isEmpty(), onTurnEnded = onTurnEnded)
            }
        }
    }
}

/** It stands out once there is nothing left to play. */
@Composable
private fun EndTurn(nothingLeft: Boolean, onTurnEnded: () -> Unit) {
    val text = stringResource(Res.string.end_turn)
    val modifier = Modifier.testTag("stairs_end_turn")
    if (nothingLeft) {
        LoomButton(modifier = modifier, text = text, onClick = onTurnEnded, compact = true)
    } else {
        LoomSoftButton(modifier = modifier, text = text, onClick = onTurnEnded, compact = true)
    }
}

/** Tells the board to a screen reader, which can play every card without seeing it. */
@Composable
private fun Modifier.fightSemantics(
    glance: FightGlance,
    mostLife: Int,
    onCard: (index: Int, target: FightFoe?) -> Unit,
): Modifier {
    val foes = glance.foes.map { foe ->
        stringResource(
            Res.string.foe_label,
            stringResource(foe.foe.nameText),
            foe.life,
            foe.plan.text(),
        )
    }
    val label = stringResource(
        Res.string.board_label,
        glance.life,
        mostLife,
        glance.block,
        glance.steam,
        glance.multiplier,
        foes.joinToString(". "),
    )
    val names = glance.playable.associateWith { index ->
        stringResource(Res.string.play_card, glance.cards[index].name())
    }
    return semantics {
        contentDescription = label
        customActions = names.map { (index, name) ->
            CustomAccessibilityAction(label = name) {
                onCard(index, null)
                true
            }
        }
    }
}
