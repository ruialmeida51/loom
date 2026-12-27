package com.eyther.lumbridge.games.catrunner.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.catrunner.domain.datasource.CatSaveDataSource
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PlaceDomain
import com.eyther.lumbridge.games.catrunner.domain.usecase.GetCatSaveUseCase
import com.eyther.lumbridge.games.catrunner.domain.usecase.SaveCatUseCase
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.CatRunnerHostViewModel
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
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

@OptIn(ExperimentalCoroutinesApi::class)
class CatRunnerHostViewModelTest {
    private var saved: CatProgressDomain? = null

    @Test
    fun aRunThatIsLeftCounts() = playing { viewModel ->
        viewModel.onStarted()
        repeat(times = 30) { viewModel.advance(0.05f) }
        viewModel.onLeft()
        runCurrent()

        val progress = assertNotNull(saved)
        assertEquals(1, progress.runs)
        assertTrue(progress.best > 0)
    }

    @Test
    fun goingHomeWithoutARunSavesNothing() = playing { viewModel ->
        viewModel.onLeft()
        runCurrent()

        assertNull(saved)
    }

    @Test
    fun onlyAnOpenPlaceIsPicked() {
        saved = CatProgressDomain(best = 1_000_000)
        playing { viewModel ->
            viewModel.onPlace(PlaceDomain.entries.last())
            runCurrent()
            assertEquals(PlaceDomain.entries.last(), saved?.place)
        }
        saved = CatProgressDomain()
        playing { viewModel ->
            viewModel.onPlace(PlaceDomain.entries.last())
            runCurrent()
            assertEquals(CatProgressDomain().place, saved?.place)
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
