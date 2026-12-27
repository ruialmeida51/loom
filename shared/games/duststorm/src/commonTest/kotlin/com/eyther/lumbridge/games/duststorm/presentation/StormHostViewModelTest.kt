package com.eyther.lumbridge.games.duststorm.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.duststorm.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.duststorm.data.local.LocalStormSaveDataSource
import com.eyther.lumbridge.games.duststorm.domain.model.StormIdeaDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormRoomDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.domain.night.StormPage
import com.eyther.lumbridge.games.duststorm.domain.night.StormWay
import com.eyther.lumbridge.games.duststorm.domain.usecase.GetStormSaveUseCase
import com.eyther.lumbridge.games.duststorm.domain.usecase.SaveStormUseCase
import com.eyther.lumbridge.games.duststorm.domain.usecase.StartNightUseCase
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.StormHostViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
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
class StormHostViewModelTest {
    private val dataSource = LocalStormSaveDataSource(gameSaveDataSource = GameSaveFixture())

    @Test
    fun aPageBuiltAgainLeavesThePausedNightAlone() = atNight { viewModel ->
        viewModel.advance(seconds = 0.1f, way = StormWay.Still)
        viewModel.onPaused(true)
        val before = viewModel.state.value

        viewModel.onNightHidden(leaving = false)
        viewModel.onNightOpened()
        advanceUntilIdle()

        assertSame(before.night, viewModel.state.value.night)
        assertTrue(viewModel.state.value.paused)
    }

    @Test
    fun aPageBuiltAgainStillShowsHowTheNightWent() = atNight { viewModel ->
        viewModel.onBed()
        val end = assertNotNull(viewModel.state.value.end)

        viewModel.onNightHidden(leaving = false)
        viewModel.onNightOpened()
        advanceUntilIdle()

        assertEquals(StormPage.Over, viewModel.state.value.page)
        assertEquals(end, viewModel.state.value.end)
    }

    @Test
    fun aNightThatWasLeftIsKeptAndCarriedOn() = atNight { viewModel ->
        viewModel.advance(seconds = 0.1f, way = StormWay.Still)

        viewModel.onNightHidden(leaving = true)
        advanceUntilIdle()
        assertNull(viewModel.state.value.night)
        assertEquals(0.1f, dataSource.getSave()?.night?.seconds)

        viewModel.onNightOpened()
        advanceUntilIdle()
        assertEquals(0.1f, viewModel.state.value.tonight?.seconds)
    }

    @Test
    fun aNightThatIsOverIsNotOpenedAgain() = atNight { viewModel ->
        viewModel.advance(seconds = 0.1f, way = StormWay.Still)
        viewModel.onBed()

        viewModel.onNightHidden(leaving = true)
        viewModel.onNightOpened()
        advanceUntilIdle()

        assertNull(viewModel.state.value.end)
        assertEquals(0f, viewModel.state.value.tonight?.seconds)
    }

    @Test
    fun aLockedRoomIsNotEntered() = atNight { viewModel ->
        viewModel.onRoom(StormRoomDomain.GARDEN)

        assertEquals(StormRoomDomain.LIVING_ROOM, viewModel.state.value.save?.room)
    }

    @Test
    fun anIdeaOrARefusalWithoutItsPageChangesNothing() = atNight { viewModel ->
        viewModel.advance(seconds = 0.1f, way = StormWay.Still)
        viewModel.onIdea(StormIdeaDomain.PETTY)
        viewModel.onRefuse(StormPickDomain.Weapon(StormWeaponDomain.TOAST))

        val tonight = assertNotNull(viewModel.state.value.tonight)
        assertEquals(emptySet(), tonight.ideas)
        assertEquals(emptySet(), tonight.refused)
        assertEquals(1, tonight.refusals)
    }

    private fun atNight(play: suspend TestScope.(viewModel: StormHostViewModel) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = StormHostViewModel(
                getStormSaveUseCase = GetStormSaveUseCase(dataSource),
                saveStormUseCase = SaveStormUseCase(
                    stormSaveDataSource = dataSource,
                    keepBestUseCase = KeepBestUseCase(NoBests),
                ),
                startNightUseCase = StartNightUseCase(),
                logManager = LogManager(),
            )
                .also { store.put("storm", it) }
            viewModel.onNightOpened()
            advanceUntilIdle()
            play(viewModel)
        } finally {
            store.clear()
            advanceUntilIdle()
            Dispatchers.resetMain()
        }
    }

    private object NoBests : OwnBestsDataSource {
        override fun stream(): Flow<Map<GameDomain, Int>> = emptyFlow()

        override fun streamUnsent(): Flow<Map<GameDomain, Int>> = emptyFlow()

        override suspend fun keep(game: GameDomain, best: Int) = Unit

        override suspend fun markSent(bests: Map<GameDomain, Int>) = Unit
    }
}
