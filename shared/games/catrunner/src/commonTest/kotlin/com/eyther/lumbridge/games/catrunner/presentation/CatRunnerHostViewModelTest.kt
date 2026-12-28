package com.eyther.lumbridge.games.catrunner.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.catrunner.domain.FeelTuning
import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.RunPhaseDomain
import com.eyther.lumbridge.games.catrunner.domain.usecase.GetCatSaveUseCase
import com.eyther.lumbridge.games.catrunner.domain.usecase.SaveCatUseCase
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.CatRunnerHostViewModel
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

private const val MOST_STEPS = 10_000

@OptIn(ExperimentalCoroutinesApi::class)
class CatRunnerHostViewModelTest {
    private var saved: CatProgressDomain? = null

    @Test
    fun aLevelThatIsLeftIsPlayedAgain() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.onPress()
        repeat(times = 30) { viewModel.advance(0.05f) }
        viewModel.onLeft()
        runCurrent()

        assertEquals(1, assertNotNull(saved).open)
    }

    @Test
    fun goingHomeWithoutARunSavesNothing() = playing { viewModel ->
        viewModel.onLeft()
        runCurrent()

        assertNull(saved)
    }

    @Test
    fun nothingMovesUntilTheFirstPress() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.advance(5f)
        assertEquals(RunPhaseDomain.READY, viewModel.state.value.run?.phase)

        viewModel.onPress()
        viewModel.advance(1f)
        assertEquals(RunPhaseDomain.RUNNING, viewModel.state.value.run?.phase)
    }

    @Test
    fun aTapGoesOnAfterThePhoneWasAway() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.onPaused()
        assertFalse(viewModel.state.value.paused)

        viewModel.onPress()
        viewModel.advance(1f)
        viewModel.onPaused()
        assertTrue(viewModel.state.value.paused)
        viewModel.onPress()
        assertFalse(viewModel.state.value.paused)
    }

    @Test
    fun theResultsShowOnceEverythingIsCounted() = playing { viewModel ->
        viewModel.onStarted()
        viewModel.onPress()
        val run = assertNotNull(viewModel.state.value.run)
        val end = run.level.lastAwning
        repeat(MOST_STEPS) {
            if (run.isOver) return@repeat
            if (run.phase == RunPhaseDomain.RUNNING && run.cat.x < end.x) {
                run.cat.x = end.x + 10
                run.cat.height = end.height + 10
                run.cat.onFeet = false
                run.cat.climbs = null
            }
            assertNull(viewModel.state.value.outcome)
            viewModel.advance(FeelTuning.STEP)
        }

        assertNotNull(viewModel.state.value.outcome)
    }

    @Test
    fun onlyAnOpenLevelIsPicked() {
        saved = CatProgressDomain(open = 2)
        playing { viewModel ->
            viewModel.onLevel(3)
            assertEquals(1, viewModel.state.value.progress.level)
            viewModel.onLevel(2)
            assertEquals(2, viewModel.state.value.progress.level)
        }
    }

    private fun playing(test: TestScope.(viewModel: CatRunnerHostViewModel) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val saves = object : CatSaveDataSource {
                override suspend fun getSave(): CatProgressDomain? = saved

                override suspend fun save(progress: CatProgressDomain) {
                    saved = progress
                }
            }
            val viewModel = CatRunnerHostViewModel(
                getCatSaveUseCase = GetCatSaveUseCase(saves),
                saveCatUseCase = SaveCatUseCase(
                    catSaveDataSource = saves,
                    keepBestUseCase = KeepBestUseCase(ownBestsDataSource = NoBests),
                ),
                logManager = LogManager(),
            )
            store.put("cat", viewModel)
            runCurrent()
            test(viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private object NoBests : OwnBestsDataSource {
        override fun stream(): Flow<Map<GameDomain, Int>> = emptyFlow()

        override fun streamUnsent(): Flow<Map<GameDomain, Int>> = emptyFlow()

        override suspend fun markSent(bests: Map<GameDomain, Int>) = Unit

        override suspend fun keep(game: GameDomain, best: Int) = Unit
    }
}
