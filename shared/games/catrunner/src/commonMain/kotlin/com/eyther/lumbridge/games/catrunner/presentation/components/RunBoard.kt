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
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.EscapeNewsDomain
import com.eyther.lumbridge.games.catrunner.domain.run.EscapeRun
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.board
import com.eyther.lumbridge.games.catrunner.presentation.board.RunPictures
import com.eyther.lumbridge.games.catrunner.presentation.board.RunScene
import com.eyther.lumbridge.games.catrunner.presentation.board.rememberPlaceSheet
import com.eyther.lumbridge.games.catrunner.presentation.text.runShouts
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameTuneDomain
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameTune
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameMusic
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.stringResource

private val BoardArea = PlayArea(top = 62f, bottom = 772f)

// Two tunes for five places, so each has a speed of its own.
private val PlaceDomain.tune: GameTuneDomain
    get() = when (this) {
        PlaceDomain.ROOFTOPS -> GameTuneDomain(music = GameMusicDomain.MIDNIGHT)
        PlaceDomain.GARDENS -> GameTuneDomain(music = GameMusicDomain.FREEWAY)
        PlaceDomain.MARKET -> GameTuneDomain(music = GameMusicDomain.FREEWAY, pace = 1.06f)
        PlaceDomain.HARBOUR -> GameTuneDomain(music = GameMusicDomain.MIDNIGHT, pace = 1.06f)
        PlaceDomain.SNOW -> GameTuneDomain(music = GameMusicDomain.MIDNIGHT, pace = 0.94f)
    }

/** The roofs, and a cat on them. */
@Composable
internal fun RunBoard(
    run: EscapeRun,
    sheet: PixelSheet,
    margins: BoardMargins,
    runner: RunnerDomain,
    worn: DisguiseDomain?,
    paused: Boolean,
    onAdvance: (seconds: Float) -> List<EscapeNewsDomain>,
    onPress: () -> Unit,
    onRelease: () -> Unit,
    onSwipeDown: () -> Unit,
) {
    val placeSheet = rememberPlaceSheet(run.level.place) ?: return
    val tune = run.level.place.tune
    GameTune(music = tune.music, pace = tune.pace)
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val music = LocalGameMusic.current
    val currentPaused by rememberUpdatedState(paused)
    val shouts by rememberUpdatedState(runShouts(run.level.number))
    val scene = remember(run, sheet, placeSheet, letters) {
        RunScene(
            run = run,
            pictures = RunPictures(things = sheet, place = placeSheet),
            letters = letters,
            sounds = sounds,
            music = music,
            runner = runner,
            worn = worn,
            paused = { currentPaused },
            shouts = { shouts },
            onAdvance = onAdvance,
            onPress = onPress,
            onRelease = onRelease,
            onSwipeDown = onSwipeDown,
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
