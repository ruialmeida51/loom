package com.eyther.lumbridge.games.tidyup.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.tidyup.domain.cupboard.after
import com.eyther.lumbridge.games.tidyup.domain.model.CupboardDomain
import com.eyther.lumbridge.games.tidyup.domain.model.IdeaDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyMoveDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyNewsDomain
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.generated.resources.after
import com.eyther.lumbridge.games.tidyup.generated.resources.before
import com.eyther.lumbridge.games.tidyup.generated.resources.board
import com.eyther.lumbridge.games.tidyup.generated.resources.chain
import com.eyther.lumbridge.games.tidyup.generated.resources.shout_1
import com.eyther.lumbridge.games.tidyup.generated.resources.shout_2
import com.eyther.lumbridge.games.tidyup.generated.resources.shout_3
import com.eyther.lumbridge.games.tidyup.generated.resources.shout_4
import com.eyther.lumbridge.games.tidyup.presentation.board.TidyScene
import com.eyther.lumbridge.games.tidyup.presentation.board.TidyShouts
import com.eyther.lumbridge.games.tidyup.presentation.text.nameText
import com.eyther.lumbridge.games.tidyup.presentation.text.plateText
import org.jetbrains.compose.resources.stringResource

private val BoardArea = PlayArea(top = 62f, bottom = 780f)

/**
 * The cupboard with the words it writes.
 *
 * @param onShut the doors have closed.
 */
@Composable
internal fun CupboardBoard(
    cupboard: CupboardDomain,
    comparing: Boolean,
    sprites: SpriteSheet,
    margins: BoardMargins,
    takeNews: () -> List<TidyNewsDomain>,
    onMove: (move: TidyMoveDomain) -> Unit,
    onFind: () -> Unit,
    onShut: () -> Unit,
) {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val currentCupboard by rememberUpdatedState(cupboard)
    val currentComparing by rememberUpdatedState(comparing)
    val shouts by rememberUpdatedState(shouts(cupboard.chain))
    val scene = remember(sprites, letters, cupboard.seed) {
        TidyScene(
            sprites = sprites,
            letters = letters,
            sounds = sounds,
            cupboard = { currentCupboard },
            comparing = { currentComparing },
            shouts = { shouts },
            takeNews = takeNews,
            onMove = onMove,
            onFind = onFind,
            onShut = onShut,
        )
    }
    val label = stringResource(Res.string.board, stringResource(cupboard.room.nameText))
    GameBoard(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tidy_board")
            .semantics { contentDescription = label },
        scene = scene,
        playArea = BoardArea,
        margins = margins,
        touch = scene,
    )
}

@Composable
private fun shouts(chain: Int) = TidyShouts(
    ideas = IdeaDomain.entries.associateWith { idea -> stringResource(idea.plateText) },
    tidy = listOf(
        stringResource(Res.string.shout_1),
        stringResource(Res.string.shout_2),
        stringResource(Res.string.shout_3),
        stringResource(Res.string.shout_4),
    ),
    chain = stringResource(Res.string.chain, chain),
    before = stringResource(Res.string.before),
    after = stringResource(Res.string.after),
)
