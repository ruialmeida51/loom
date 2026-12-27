package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.run.RoofRun
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.board
import com.eyther.lumbridge.games.catrunner.presentation.board.RunPictures
import com.eyther.lumbridge.games.catrunner.presentation.board.RunScene
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberPlaceSheet
import com.eyther.lumbridge.games.catrunner.presentation.text.runShouts
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.stringResource

private val BoardArea = PlayArea(top = 62f, bottom = 772f)

/** The roofs, and a cat on them. */
@Composable
internal fun RunBoard(
    run: RoofRun,
    sheet: PixelSheet,
    margins: BoardMargins,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    best: Int,
    paused: Boolean,
    onAdvance: (seconds: Float) -> List<RunNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
) {
    val placeSheet = rememberPlaceSheet(run.place) ?: return
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val currentPaused by rememberUpdatedState(paused)
    val shouts by rememberUpdatedState(runShouts())
    val scene = remember(run, sheet, placeSheet, letters) {
        RunScene(
            run = run,
            pictures = RunPictures(things = sheet, place = placeSheet),
            letters = letters,
            sounds = sounds,
            runner = runner,
            worn = worn,
            best = best,
            paused = { currentPaused },
            shouts = { shouts },
            onAdvance = onAdvance,
            onPress = onPress,
            onRelease = onRelease,
        )
    }
    val label = stringResource(Res.string.board)
    GameBoard(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cat_board")
            .semantics { contentDescription = label },
        scene = scene,
        playArea = BoardArea,
        margins = margins,
        touch = scene,
    )
}
