package com.eyther.lumbridge.games.upstairs.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.games.common.domain.datasource.OwnBestsDataSource
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.common.domain.usecase.KeepBestUseCase
import com.eyther.lumbridge.games.upstairs.data.fixtures.GameSaveFixture
import com.eyther.lumbridge.games.upstairs.data.local.LocalStairsSaveDataSource
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TroubleDomain
import com.eyther.lumbridge.games.upstairs.domain.usecase.GetStairsSaveUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.SaveStairsUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartClimbUseCase
import com.eyther.lumbridge.games.upstairs.domain.usecase.StartDailyClimbUseCase
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.StairsHostViewModel
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class StairsHostViewModelTest {
    private val saves = GameSaveFixture()
    private val dataSource = LocalStairsSaveDataSource(gameSaveDataSource = saves)

    @Test
    fun aHandIsShownBeforeItIsPlayedAndCountedOneStepAtATime() = climbing { viewModel ->
        val state = { viewModel.state.value }
        assertTrue(state().suggested.isNotEmpty(), "A first hand is helped along")

        state().suggested.forEach(viewModel::onCardPicked)
        assertEquals(state().suggested, state().picked)
        assertNotNull(state().glance)

        viewModel.onPlayed()
        assertEquals(0, state().counting?.landed)
        viewModel.advance(1f)
        assertEquals(1, state().counting?.landed)
        viewModel.onCountingSkipped()
        assertEquals(true, state().counting?.isTotalled)
        viewModel.onCountingSkipped()
        assertNull(state().counting)
        assertEquals(4, state().climb?.hands)
        assertTrue(state().suggested.isEmpty())
    }

    @Test
    fun everyMomentOfAHandIsSeenInOrder() = climbing { viewModel ->
        viewModel.state.value.suggested.forEach(viewModel::onCardPicked)
        viewModel.onPlayed()

        val seen = generateSequence {
            viewModel.state.value.counting?.also { viewModel.advance(9f) }
        }
            .toList()
        assertEquals(CountingBeat.entries, seen.map { it.beat }.distinct())
        assertEquals(seen.first().counted.cards.size, seen.last().landed)
        assertEquals(seen.first().counted.steps.size, seen.last().shown)
        assertEquals(4, viewModel.state.value.climb?.hands)
    }

    @Test
    fun noMoreThanFiveCardsArePicked() = climbing { viewModel ->
        val hand = checkNotNull(viewModel.state.value.climb).hand

        hand.forEach(viewModel::onCardPicked)
        assertEquals(hand.take(5).toSet(), viewModel.state.value.picked)
        viewModel.onCardPicked(hand.first())
        assertEquals(hand.drop(1).take(4).toSet(), viewModel.state.value.picked)
    }

    // Whoever leaves while a hand is counted finds it played.
    @Test
    fun aPlayedHandIsKeptBeforeItIsCounted() = climbing { viewModel ->
        viewModel.onCardPicked(checkNotNull(viewModel.state.value.climb).hand.first())
        viewModel.onPlayed()
        advanceUntilIdle()

        assertEquals(4, dataSource.getSave()?.climb?.hands)
    }

    @Test
    fun aHandIsNotTakenBackByLeavingWhileItIsCounted() = climbing { viewModel ->
        viewModel.onCardPicked(checkNotNull(viewModel.state.value.climb).hand.first())
        viewModel.onPlayed()
        viewModel.onLeft()
        viewModel.onCarriedOn()
        advanceUntilIdle()

        assertNull(viewModel.state.value.counting)
        assertEquals(4, viewModel.state.value.climb?.hands)
        assertEquals(4, dataSource.getSave()?.climb?.hands)
    }

    @Test
    fun nothingElseHappensWhileAHandIsCounted() = climbing { viewModel ->
        viewModel.onCardPicked(checkNotNull(viewModel.state.value.climb).hand.first())
        viewModel.onPlayed()
        val before = viewModel.state.value

        viewModel.onPlayed()
        viewModel.onSwapped()
        viewModel.onCardPicked(checkNotNull(before.climb).hand.last())

        assertEquals(before, viewModel.state.value)
    }

    @Test
    fun onlyAFoundHeroCanBePicked() = climbing { viewModel ->
        viewModel.onHeroPicked(HeroDomain.BRAM)

        assertEquals(HeroDomain.MOSS, viewModel.state.value.record.hero)
    }

    @Test
    fun aTroubleNobodyHasEarnedIsNotPicked() = climbing { viewModel ->
        viewModel.onTroublePicked(TroubleDomain.entries.last())

        assertEquals(TroubleDomain.entries.first(), viewModel.state.value.record.trouble)
    }

    @Test
    fun outsideTheShopNothingIsBoughtOrKept() = climbing { viewModel ->
        val before = viewModel.state.value.climb

        val parcel = ParcelDomain(kind = ParcelKindDomain.CARDS, size = ParcelSizeDomain.SMALL)
        viewModel.onParcelBought(parcel)
        viewModel.onAlterationBought(AlterationDomain.entries.first())
        viewModel.onItemKept(ParcelItemDomain.Treat(TreatDomain.YEAST))
        viewModel.onParcelLeft()
        viewModel.onComplained()

        assertEquals(before, viewModel.state.value.climb)
    }

    private fun climbing(
        play: suspend TestScope.(viewModel: StairsHostViewModel) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = StairsHostViewModel(
                getStairsSaveUseCase = GetStairsSaveUseCase(dataSource),
                saveStairsUseCase = SaveStairsUseCase(
                    stairsSaveDataSource = dataSource,
                    keepBestUseCase = KeepBestUseCase(NoBests),
                ),
                startClimbUseCase = StartClimbUseCase(),
                startDailyClimbUseCase = StartDailyClimbUseCase(),
                logManager = LogManager(),
            )
                .also { store.put("stairs", it) }
            advanceUntilIdle()
            viewModel.onClimbStarted()
            viewModel.onStarted()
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
