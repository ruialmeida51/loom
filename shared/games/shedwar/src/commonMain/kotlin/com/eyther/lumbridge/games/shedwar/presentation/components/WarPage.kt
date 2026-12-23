package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.shedwar.domain.battle.ShedBattle
import com.eyther.lumbridge.games.shedwar.domain.model.AgeDomain
import com.eyther.lumbridge.games.shedwar.domain.model.SpecialDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.board
import com.eyther.lumbridge.games.shedwar.generated.resources.first_note
import com.eyther.lumbridge.games.shedwar.presentation.board.GnomeLine
import com.eyther.lumbridge.games.shedwar.presentation.board.ShedScene
import com.eyther.lumbridge.games.shedwar.presentation.board.WarEffects
import com.eyther.lumbridge.games.shedwar.presentation.board.WarWords
import com.eyther.lumbridge.games.shedwar.presentation.text.nameText
import com.eyther.lumbridge.games.shedwar.presentation.text.text
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarGlance
import org.jetbrains.compose.resources.stringResource

internal val MaxWidth = 480.dp
private val GardenArea = PlayArea(top = -26f, bottom = 420f)
private val StatusHeight = 96.dp
private const val PERCENT = 100

/** The garden with everything that floats over it. */
@Composable
internal fun WarPage(
    battle: ShedBattle,
    glance: WarGlance,
    speed: Int,
    running: Boolean,
    sprites: SpriteSheet,
    actions: WarActions,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()
    val scene = rememberShedScene(
        battle = battle,
        sprites = sprites,
        onPlayed = actions.onPlayed,
    )
    val label = stringResource(
        Res.string.board,
        (glance.yourLife * PERCENT).toInt(),
        stringResource(glance.age.nameText),
        (glance.hisLife * PERCENT).toInt(),
        stringResource(glance.hisAge.nameText),
        glance.yours,
        glance.his,
    )
    Box(Modifier.fillMaxSize()) {
        GameBoard(
            modifier = Modifier
                .fillMaxSize()
                .testTag("shed_board")
                .semantics { contentDescription = label },
            scene = scene,
            playArea = GardenArea,
            margins = BoardMargins(
                above = insets.calculateTopPadding() + StatusHeight,
                below = insets.calculateBottomPadding() + WarDockHeight,
            ),
            running = running,
            touch = scene,
        )
        WarStatus(
            modifier = Modifier.align(Alignment.TopCenter),
            glance = glance,
            speed = speed,
            sprites = sprites,
            actions = actions,
        )
        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (glance.yours == 0 && glance.age == AgeDomain.STONE) FirstNote()
            WarDock(glance = glance, sprites = sprites, actions = actions)
        }
    }
}

@Composable
private fun FirstNote() = Surface(
    modifier = Modifier.padding(LoomSpacing.small),
    shape = CircleShape,
    color = LoomColors.snackbar,
    contentColor = LoomColors.onSnackbar,
) {
    Text(
        modifier = Modifier.padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        text = stringResource(Res.string.first_note),
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun rememberShedScene(
    battle: ShedBattle,
    sprites: SpriteSheet,
    onPlayed: (seconds: Float) -> Unit,
): ShedScene {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val current by rememberUpdatedState(onPlayed)
    val words = WarWords(
        lines = GnomeLine.entries.associateWith { stringResource(it.text) },
        ages = AgeDomain.entries.associateWith { stringResource(it.nameText) },
        specials = SpecialDomain.entries.associateWith { stringResource(it.nameText) },
    )
    return remember(battle, sprites, letters) {
        ShedScene(
            battle = battle,
            sprites = sprites,
            effects = WarEffects(
                battle = battle,
                words = words,
                letters = letters,
                sounds = sounds,
            ),
            onPlayed = { seconds -> current(seconds) },
        )
    }
}
