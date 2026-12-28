package com.eyther.lumbridge.games.sockmatch.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockNewsDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.WashDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.board
import com.eyther.lumbridge.games.sockmatch.generated.resources.hint_short
import com.eyther.lumbridge.games.sockmatch.generated.resources.hint_tap
import com.eyther.lumbridge.games.sockmatch.generated.resources.multiplier
import com.eyther.lumbridge.games.sockmatch.generated.resources.shout_clear
import com.eyther.lumbridge.games.sockmatch.generated.resources.shout_neat
import com.eyther.lumbridge.games.sockmatch.generated.resources.streak
import com.eyther.lumbridge.games.sockmatch.generated.resources.take_for_me
import com.eyther.lumbridge.games.sockmatch.presentation.board.SockScene
import com.eyther.lumbridge.games.sockmatch.presentation.board.SockShouts
import org.jetbrains.compose.resources.stringResource

private val BoardArea = PlayArea(top = 60f, bottom = 772f)

/** The board with the words it writes. Taps on it go to the rules. */
@Composable
internal fun WashBoard(
    wash: WashDomain,
    deal: Int,
    things: Set<LaunderetteThingDomain>,
    sprites: PixelSheet,
    margins: BoardMargins,
    takeNews: () -> List<SockNewsDomain>,
    onSock: (id: Int) -> Unit,
    onCat: () -> Unit,
) {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val currentWash by rememberUpdatedState(wash)
    val shouts by rememberUpdatedState(
        SockShouts(
            neat = stringResource(Res.string.shout_neat),
            clear = stringResource(Res.string.shout_clear),
            hint = if (wash.limited) {
                stringResource(Res.string.hint_short, wash.pegs)
            } else {
                stringResource(Res.string.hint_tap)
            },
            streak = stringResource(Res.string.streak, wash.streak),
            multiplier = stringResource(Res.string.multiplier, wash.multiplier),
        ),
    )
    // A new pile has its own socks, which must not glide from where others lay.
    val scene = remember(sprites, letters, deal) {
        SockScene(
            sprites = sprites,
            letters = letters,
            sounds = sounds,
            wash = { currentWash },
            shouts = { shouts },
            takeNews = takeNews,
            onSock = onSock,
            onCat = onCat,
            things = things,
        )
    }
    val label = stringResource(Res.string.board)
    val takeLabel = stringResource(Res.string.take_for_me)
    GameBoard(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sock_board")
            .semantics {
                contentDescription = label
                customActions = listOf(
                    CustomAccessibilityAction(takeLabel) { scene.takeBestSock() },
                )
            },
        scene = scene,
        playArea = BoardArea,
        margins = margins,
        touch = scene,
    )
}
