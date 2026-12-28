package com.eyther.lumbridge.games.duststorm.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.presentation.board.GameBoard
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sound.GameTune
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameMusic
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormNight
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.board
import com.eyther.lumbridge.games.duststorm.generated.resources.how_to_fire
import com.eyther.lumbridge.games.duststorm.generated.resources.how_to_grow
import com.eyther.lumbridge.games.duststorm.generated.resources.how_to_walk
import com.eyther.lumbridge.games.duststorm.presentation.board.StormLesson
import com.eyther.lumbridge.games.duststorm.presentation.board.StormScene
import com.eyther.lumbridge.games.duststorm.presentation.board.hear
import com.eyther.lumbridge.games.duststorm.presentation.components.BossBar
import com.eyther.lumbridge.games.duststorm.presentation.components.ChestPage
import com.eyther.lumbridge.games.duststorm.presentation.components.DawnPage
import com.eyther.lumbridge.games.duststorm.presentation.components.IdeaPage
import com.eyther.lumbridge.games.duststorm.presentation.components.LevelPage
import com.eyther.lumbridge.games.duststorm.presentation.components.NightActions
import com.eyther.lumbridge.games.duststorm.presentation.components.OverPage
import com.eyther.lumbridge.games.duststorm.presentation.components.PausePage
import com.eyther.lumbridge.games.duststorm.presentation.components.StormStatus
import com.eyther.lumbridge.games.duststorm.presentation.components.rememberStormSprites
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormState
import org.jetbrains.compose.resources.stringResource

@Composable
fun NightScreen(
    viewModel: StormHostViewModelContract,
    onHidden: () -> Unit,
    onLeave: () -> Unit,
    onShop: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val currentHidden by rememberUpdatedState(onHidden)
    LaunchedEffect(viewModel) { viewModel.onNightOpened() }
    // However somebody leaves, the night is kept.
    DisposableEffect(viewModel) { onDispose { currentHidden() } }
    NightInnerScreen(
        state = state,
        sprites = rememberStormSprites(),
        actions = NightActions(
            onPlayed = viewModel::advance,
            onPaused = viewModel::onPaused,
            onWalksAlone = viewModel::onWalksAlone,
            onIdea = viewModel::onIdea,
            onPick = viewModel::onPick,
            onSwap = viewModel::onSwapPicks,
            onRefuse = viewModel::onRefuse,
            onSkip = viewModel::onSkipPicks,
            onChestClosed = viewModel::onChestClosed,
            onNoDawn = viewModel::onNoDawn,
            onBed = viewModel::onBed,
            onAgain = viewModel::onNewNight,
            onShop = onShop,
            onLeave = onLeave,
        ),
    )
}

// Every room plays it at a speed of its own.
private val StormRoomDomain.pace: Float
    get() = when (this) {
        StormRoomDomain.LIVING_ROOM -> 1f
        StormRoomDomain.KITCHEN -> 1.06f
        StormRoomDomain.ATTIC -> 0.89f
        StormRoomDomain.GARDEN -> 0.94f
    }

// The hero is in the middle, with this much of the room above and below for certain.
private val NightArea = PlayArea(top = -330f, bottom = 330f)

@Composable
private fun NightInnerScreen(state: StormState, sprites: PixelSheet?, actions: NightActions) {
    val night = state.night
    val tonight = state.tonight
    val save = state.save
    if (night == null || tonight == null || save == null || sprites == null) return
    GameTune(music = GameMusicDomain.URBANIA, pace = night.progress.room.pace)
    val walking = state.page == StormPage.Walking && !state.paused
    val scene = rememberStormScene(
        night = night,
        save = save,
        sprites = sprites,
        onPlayed = actions.onPlayed,
    )
    val sounds = LocalGameSounds.current
    LaunchedEffect(state.page) { sounds.hear(state.page) }
    LaunchedEffect(state.news) { state.news?.let(sounds::hear) }
    val boardLabel = stringResource(Res.string.board)
    Box(Modifier.fillMaxSize()) {
        GameBoard(
            modifier = Modifier
                .fillMaxSize()
                .testTag("storm_board")
                .semantics { contentDescription = boardLabel },
            scene = scene,
            playArea = NightArea,
            running = walking,
            touch = scene.finger,
        )
        if (walking) {
            StormStatus(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                state = state,
                tonight = tonight,
                sprites = sprites,
                onPause = { actions.onPaused(true) },
            )
            state.boss?.let { boss ->
                BossBar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(LoomSpacing.content),
                    boss = boss,
                )
            }
        } else {
            NightPages(
                state = state,
                tonight = tonight,
                save = save,
                sprites = sprites,
                actions = actions,
            )
        }
    }
}

@Composable
private fun NightPages(
    state: StormState,
    tonight: StormNightDomain,
    save: StormSaveDomain,
    sprites: PixelSheet,
    actions: NightActions,
) {
    if (state.paused) {
        PausePage(
            tonight = tonight,
            walksAlone = save.walksAlone,
            sprites = sprites,
            onWalksAlone = actions.onWalksAlone,
            onResume = { actions.onPaused(false) },
            onLeave = actions.onLeave,
        )
        return
    }
    when (val page = state.page) {
        is StormPage.Walking -> Unit
        is StormPage.Idea -> IdeaPage(
            ideas = page.ideas,
            sprites = sprites,
            onIdea = actions.onIdea,
        )
        is StormPage.Level -> LevelPage(
            picks = page.picks,
            tonight = tonight,
            sprites = sprites,
            onPick = actions.onPick,
            onSwap = actions.onSwap,
            onRefuse = actions.onRefuse,
            onSkip = actions.onSkip,
        )
        is StormPage.Chest -> ChestPage(
            things = page.things,
            tonight = tonight,
            sprites = sprites,
            onClosed = actions.onChestClosed,
        )
        is StormPage.Dawn -> DawnPage(
            tonight = tonight,
            sprites = sprites,
            onNoDawn = actions.onNoDawn,
            onBed = actions.onBed,
        )
        is StormPage.Over -> state.end?.let { end ->
            OverPage(
                tonight = tonight,
                end = end,
                sprites = sprites,
                onAgain = actions.onAgain,
                onShop = actions.onShop,
                onLeave = actions.onLeave,
            )
        }
    }
}

@Composable
private fun rememberStormScene(
    night: StormNight,
    save: StormSaveDomain,
    sprites: PixelSheet,
    onPlayed: (seconds: Float, way: StormWay?) -> Unit,
): StormScene {
    val letters = rememberBoardLetters()
    val sounds = LocalGameSounds.current
    val music = LocalGameMusic.current
    val currentPlayed by rememberUpdatedState(onPlayed)
    val lessons = mapOf(
        StormLesson.WALK to stringResource(Res.string.how_to_walk),
        StormLesson.FIRES to stringResource(Res.string.how_to_fire),
        StormLesson.CRUMBS to stringResource(Res.string.how_to_grow),
    )
    return remember(night, sprites, letters, save.bright) {
        StormScene(
            night = night,
            bright = save.bright,
            firstLesson = firstLesson(save = save, night = night),
            lessons = lessons,
            letters = letters,
            sounds = sounds,
            music = music,
            onPlayed = { seconds, way -> currentPlayed(seconds, way) },
            sprites = sprites,
        )
    }
}

// A first night that was left goes on with what it has not explained yet.
private fun firstLesson(save: StormSaveDomain, night: StormNight): StormLesson? = when {
    save.walksAlone || save.cleared > 0 || night.progress.level > 1 -> null
    night.progress.cleared > 0 -> StormLesson.CRUMBS
    else -> StormLesson.WALK
}
