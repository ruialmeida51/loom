package com.eyther.lumbridge.games.buttonbox.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.buttonbox.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.buttonbox.data.local.LocalBoxSaveDataSource
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.findMoves
import com.eyther.lumbridge.games.buttonbox.domain.usecase.GetBoxSaveUseCase
import com.eyther.lumbridge.games.buttonbox.domain.usecase.SaveBoxUseCase
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.ButtonBoxHostViewModel
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ButtonBoxHostViewModelTest {
    private val dataSource = LocalBoxSaveDataSource(gameSaveDataSource = GameSaveFixture())

    @Test
    fun aPageBuiltAgainStillShowsHowTheDrawerWent() = drawerFinished { viewModel ->
        val done = assertNotNull(viewModel.state.value.done)

        viewModel.onBoardOpened(bottomless = false)
        advanceUntilIdle()

        assertEquals(done, viewModel.state.value.done)
        assertEquals(1, viewModel.state.value.round?.drawer?.number)
        viewModel.onNextDrawer()
        assertNull(viewModel.state.value.done)
        assertEquals(2, viewModel.state.value.round?.drawer?.number)
    }

    @Test
    fun theNextDrawerOpensFromTheBox() = drawerFinished { viewModel ->
        viewModel.onBoxShown()
        viewModel.onBoardOpened(bottomless = false)
        advanceUntilIdle()

        assertNull(viewModel.state.value.done)
        assertEquals(2, viewModel.state.value.round?.drawer?.number)
    }

    @Test
    fun theShopGetsAThingBackOnlyTheFirstTime() = drawerFinished { viewModel ->
        assertEquals(ShopPieceDomain.WINDOW, viewModel.state.value.done?.restored)
        assertEquals(listOf(ShopPieceDomain.WINDOW), viewModel.state.value.save?.shop)

        viewModel.onSameDrawer()
        finish(viewModel)

        assertNull(assertNotNull(viewModel.state.value.done).restored)
    }

    private fun drawerFinished(
        play: suspend TestScope.(viewModel: ButtonBoxHostViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = ButtonBoxHostViewModel(
                getBoxSaveUseCase = GetBoxSaveUseCase(dataSource),
                saveBoxUseCase = SaveBoxUseCase(
                    boxSaveDataSource = dataSource,
                    keepBestUseCase = KeepBestUseCase(NoBests),
                ),
                logManager = LogManager(),
            )
                .also { store.put("box", it) }
            viewModel.onBoardOpened(bottomless = false)
            advanceUntilIdle()
            finish(viewModel)
            play(viewModel)
        } finally {
            store.clear()
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }

    private fun finish(viewModel: ButtonBoxHostViewModel) {
        while (viewModel.state.value.done == null) {
            val round = checkNotNull(viewModel.state.value.round)
            val steps = viewModel.play(round.board.findMoves().first())
            viewModel.show(round = steps.last().round, resting = true)
        }
    }

    private object NoBests : OwnBestsDataSource {
        override fun stream(): Flow<Map<GameDomain, Int>> = emptyFlow()

        override fun streamUnsent(): Flow<Map<GameDomain, Int>> = emptyFlow()

        override suspend fun keep(game: GameDomain, best: Int) = Unit

        override suspend fun markSent(bests: Map<GameDomain, Int>) = Unit
    }
}
