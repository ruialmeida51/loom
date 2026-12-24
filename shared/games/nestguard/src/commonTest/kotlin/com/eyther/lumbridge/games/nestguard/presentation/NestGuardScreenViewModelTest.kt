package com.eyther.lumbridge.games.nestguard.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.nestguard.domain.battle.BoardSpot
import com.eyther.lumbridge.games.nestguard.domain.datasource.NestSaveDataSource
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PowerDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.domain.usecase.GetNestSaveUseCase
import com.eyther.lumbridge.games.nestguard.domain.usecase.SaveNestUseCase
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.NestGuardScreenViewModel
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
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
class NestGuardScreenViewModelTest {
    private var saved = NestProgressDomain(told = StorySceneDomain.entries.toSet())
    private val bests = mutableListOf<Int>()

    @Test
    fun theStoryIsToldOnceBeforeTheFirstLevel() {
        saved = NestProgressDomain()
        playing { viewModel ->
            viewModel.onPlay(FirstLevel)
            assertEquals(StorySceneDomain.OPENING, viewModel.state.value.scene)
            repeat(3) { viewModel.onStoryTapped(lines = 3) }
            assertNull(viewModel.state.value.scene)

            viewModel.onLeft()
            viewModel.onPlay(FirstLevel)
            assertNull(viewModel.state.value.scene)
        }
    }

    @Test
    fun twoTapsBuildSomebodyAlsoWhilePaused() = playing { viewModel ->
        viewModel.onPlay(FirstLevel)
        viewModel.onPaused(true)
        val battle = assertNotNull(viewModel.battle.value)

        viewModel.onBoardTapped(battle.map.spots[2])
        val choice = assertIs<SpotChoice.Build>(viewModel.state.value.choice)
        assertEquals(listOf(HelperDomain.MOSS, HelperDomain.PIP), choice.offers.map { it.helper })
        viewModel.onBuild(HelperDomain.PIP)

        assertNull(viewModel.state.value.choice)
        assertEquals(HelperDomain.PIP, battle.helperOn(2)?.helper)
        viewModel.advance(5f)
        assertEquals(0f, battle.time)
    }

    @Test
    fun aRoundThatIsLeftCarriesOnLater() = playing { viewModel ->
        viewModel.onPlay(FirstLevel)
        build(viewModel)
        viewModel.onNextWave()
        play(viewModel) { viewModel.battle.value?.wavesCome == 3 }
        viewModel.onLeft()
        runCurrent()
        assertFalse(viewModel.state.value.playing)
        val run = assertNotNull(saved.run)

        viewModel.onCarryOn()

        val battle = assertNotNull(viewModel.battle.value)
        assertEquals(run.wavesCome, battle.wavesCome)
        assertEquals(run.built, battle.helpers.map { it.built })
    }

    @Test
    fun winningKeepsTheStarsAndOpensTheNextLevel() = playing { viewModel ->
        viewModel.onPlay(FirstLevel)
        build(viewModel)
        viewModel.onNextWave()
        play(viewModel) { viewModel.state.value.result != null }
        runCurrent()

        assertTrue(assertNotNull(viewModel.state.value.result).won)
        assertEquals(LevelDomain.BEHIND_THE_FRIDGE, saved.furthest)
        assertNull(saved.run)
        assertTrue(bests.isEmpty(), "Only the stairs count for the score")

        viewModel.onNext()
        assertEquals(
            PlaceDomain.Level(LevelDomain.BEHIND_THE_FRIDGE),
            viewModel.battle.value?.place,
        )
    }

    @Test
    fun aWinCountsAlsoWhenLeftBeforeItIsShown() = playing { viewModel ->
        viewModel.onPlay(FirstLevel)
        build(viewModel)
        viewModel.onNextWave()
        play(viewModel) { viewModel.battle.value?.over != null }
        assertNull(viewModel.state.value.result)
        viewModel.onLeft()
        runCurrent()

        assertEquals(LevelDomain.BEHIND_THE_FRIDGE, saved.furthest)
        assertNull(saved.run)
    }

    @Test
    fun theStairsReportTheMostWavesHeld() {
        saved = saved.copy(stars = LevelDomain.entries.associateWith { 1 }, bestWaves = 1)
        playing { viewModel ->
            viewModel.onPlay(PlaceDomain.Stairs)
            build(viewModel)
            viewModel.onNextWave()
            play(viewModel) { viewModel.state.value.result != null }
            runCurrent()

            val held = assertNotNull(viewModel.state.value.result).wavesHeld
            assertTrue(held > 1 && viewModel.state.value.newBest)
            assertEquals(held, saved.bestWaves)
            assertEquals(held, bests.last())
        }
    }

    @Test
    fun aPowerIsAimedWithTwoTaps() {
        saved = saved.copy(stars = LevelDomain.entries.associateWith { 1 })
        playing { viewModel ->
            viewModel.onPlay(FirstLevel)
            val battle = assertNotNull(viewModel.battle.value)
            viewModel.onPowerTapped(PowerDomain.HONEY)
            assertEquals(PowerDomain.HONEY, viewModel.state.value.armed)

            viewModel.onBoardTapped(BoardSpot(x = 200f, y = 300f))

            assertNull(viewModel.state.value.armed)
            assertEquals(0f, battle.charged(PowerDomain.HONEY))
            val puddle = battle.puddles.single()
            assertEquals(battle.map.onPath(puddle.at), puddle.at)
        }
    }

    private fun build(viewModel: NestGuardScreenViewModel) {
        for (spot in 0..1) {
            viewModel.onSpotTapped(spot)
            viewModel.onBuild(HelperDomain.MOSS)
        }
    }

    private fun play(viewModel: NestGuardScreenViewModel, until: () -> Boolean) {
        var frames = 0
        while (!until()) {
            assertTrue(frames++ < MOST_FRAMES, "It never ends")
            viewModel.advance(0.1f)
            val free = viewModel.battle.value?.map?.spots.orEmpty().indices
                .firstOrNull { viewModel.battle.value?.helperOn(it) == null }
            if (frames % 40 == 0 && free != null) {
                viewModel.onSpotTapped(free)
                viewModel.onBuild(HelperDomain.MOSS)
                viewModel.onBoardTapped(BoardSpot(x = -500f, y = -500f))
            }
        }
    }

    private fun playing(test: TestScope.(viewModel: NestGuardScreenViewModel) -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val saves = object : NestSaveDataSource {
                override suspend fun getSave(): NestProgressDomain = saved

                override suspend fun save(progress: NestProgressDomain) {
                    saved = progress
                }
            }
            val keepBest = KeepBestUseCase(
                ownBestsDataSource = object : OwnBestsDataSource {
                    override fun stream(): Flow<Map<GameDomain, Int>> = emptyFlow()

                    override fun streamUnsent(): Flow<Map<GameDomain, Int>> = emptyFlow()

                    override suspend fun markSent(bests: Map<GameDomain, Int>) = Unit

                    override suspend fun keep(game: GameDomain, best: Int) {
                        assertEquals(GameDomain.NEST_GUARD, game)
                        bests += best
                    }
                },
            )
            val viewModel = NestGuardScreenViewModel(
                getNestSaveUseCase = GetNestSaveUseCase(saves),
                saveNestUseCase = SaveNestUseCase(
                    nestSaveDataSource = saves,
                    keepBestUseCase = keepBest,
                ),
                logManager = LogManager(),
            )
            store.put("nest", viewModel)
            runCurrent()
            test(viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private companion object {
        const val MOST_FRAMES = 40_000
        val FirstLevel = PlaceDomain.Level(LevelDomain.UNDER_THE_TABLE)
    }
}
