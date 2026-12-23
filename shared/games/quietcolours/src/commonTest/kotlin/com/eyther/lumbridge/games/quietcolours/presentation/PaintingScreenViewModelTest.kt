package com.eyther.lumbridge.games.quietcolours.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.quietcolours.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.quietcolours.data.fixtures.TwoSquares
import com.eyther.lumbridge.games.quietcolours.data.local.LocalPaintingProgressDataSource
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetNextPictureUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPaintingUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPatternUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.GetPictureUseCase
import com.eyther.lumbridge.games.quietcolours.domain.usecase.SavePaintingUseCase
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.PaintingScreenViewModel
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.PaintingScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PaintingScreenViewModelTest {
    private val saves = GameSaveFixture()
    private val progress = LocalPaintingProgressDataSource(gameSaveDataSource = saves)

    @Test
    fun theNextColourComesByItselfOnceOneIsDone() = painting { viewModel ->
        assertEquals(1, viewModel.state.value.number)
        assertEquals(1, viewModel.state.value.hiddenPiece, "The smallest is the hardest to find")
        viewModel.onPiecePainted(0)
        advanceTimeBy(1_000)
        assertEquals(1, viewModel.state.value.number, "One piece of it is still empty")
        viewModel.onPiecePainted(1)
        runCurrent()
        assertEquals(1, viewModel.state.value.number)
        advanceTimeBy(1_000)
        assertEquals(2, viewModel.state.value.number)
        assertFalse(viewModel.state.value.finished)
    }

    @Test
    fun theLastPieceFinishesThePictureAndStartingOverEmptiesIt() = painting { viewModel ->
        listOf(2, 0, 1).forEach(viewModel::onPiecePainted)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.finished)
        assertNull(viewModel.state.value.number)
        assertEquals(listOf(2, 0, 1), progress.getProgress(pictureId = "first").painted)

        viewModel.onStartOver()
        assertTrue(viewModel.state.value.confirmingStartOver)
        viewModel.onStartOverConfirmed()
        advanceUntilIdle()
        assertFalse(viewModel.state.value.finished)
        assertEquals(1, viewModel.state.value.number)
        assertEquals(emptyList(), progress.getProgress(pictureId = "first").painted)
    }

    @Test
    fun aPieceIsKeptEvenWhenTheScreenClosesRightAfterIt() = painting(close = true) { viewModel ->
        viewModel.onPiecePainted(0)
        viewModel.onPiecePainted(0)
    }
        .also { assertEquals("0", saves.saved["quiet-colours.painted.first"]) }

    @Test
    fun theNextPictureSkipsFinishedOnesAndThenMakesPatterns() = painting { viewModel ->
        val found = mutableListOf<String>()
        viewModel.onNextPicture(onFound = found::add)
        advanceUntilIdle()
        saves.saved["quiet-colours.painted.second"] = "0,1,2"
        viewModel.onNextPicture(onFound = found::add)
        advanceUntilIdle()
        assertEquals(listOf("second", GetPatternUseCase.idOf(1)), found)
    }

    private fun painting(
        close: Boolean = false,
        play: suspend TestScope.(viewModel: PaintingScreenViewModelContract) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val getPainting = GetPaintingUseCase(
                getPictureUseCase = GetPictureUseCase(
                    pictureDataSource = TwoSquares,
                    getPatternUseCase = GetPatternUseCase(),
                ),
                pieceMapDataSource = TwoSquares,
                paintingProgressDataSource = progress,
            )
            val viewModel = PaintingScreenViewModel(
                params = PaintingScreenViewModelContract.Params(pictureId = "first"),
                getPaintingUseCase = getPainting,
                savePaintingUseCase = SavePaintingUseCase(paintingProgressDataSource = progress),
                getNextPictureUseCase = GetNextPictureUseCase(
                    pictureDataSource = TwoSquares,
                    getPaintingUseCase = getPainting,
                ),
                logManager = LogManager(),
            )
                .also { store.put("painting", it) }
            advanceUntilIdle()
            play(viewModel)
            if (close) runCurrent()
        } finally {
            store.clear()
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }
}
