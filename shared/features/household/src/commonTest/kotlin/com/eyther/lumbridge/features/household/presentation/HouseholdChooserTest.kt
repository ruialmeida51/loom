package com.eyther.lumbridge.features.household.presentation

import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.data.fixtures.FakeHouseholdDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdPeopleUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsUseCase
import com.eyther.lumbridge.features.household.presentation.viewmodel.HouseholdScreenViewModel
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdScreenViewModelContract
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HouseholdChooserTest {
    @Test
    fun openingTheChooserFindsAHomeThatAppearedSince() = withModel { model, source ->
        assertEquals(listOf("Flat"), model.state.value.choices.map { it.household.name })

        source.households = AppResult.Success(listOf(home("Flat"), home("Beach house")))
        model.onChooserOpened()
        settle()

        assertEquals(
            listOf("Flat", "Beach house"),
            model.state.value.choices.map { it.household.name },
        )
    }

    @Test
    fun aFailedReadKeepsTheHomesAndCanBeTriedAgain() = withModel { model, source ->
        source.households = AppResult.Failure(CommonError.Unknown())
        model.onChooserOpened()
        settle()

        assertTrue(model.state.value.showChooser)
        assertNotNull(model.state.value.error)
        assertEquals(1, model.state.value.choices.size)

        source.households = AppResult.Success(listOf(home("Flat")))
        model.onRefresh()
        settle()
        assertNull(model.state.value.error)
    }

    private fun withModel(
        block: TestScope.(
            model: HouseholdScreenViewModelContract,
            source: FakeHouseholdDataSource,
        ) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = FakeHouseholdDataSource()
        source.households = AppResult.Success(listOf(home("Flat")))
        val model = HouseholdScreenViewModel(
            params = HouseholdScreenViewModelContract.Params(userId = "me"),
            getHouseholdsUseCase = GetHouseholdsUseCase(source),
            getHouseholdsStreamUseCase = GetHouseholdsStreamUseCase(source),
            getHouseholdPeopleUseCase = GetHouseholdPeopleUseCase(source),
            logManager = LogManager(),
        )
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect() }
            settle()
            block(model, source)
        } finally {
            model.viewModelScope.cancel()
            Dispatchers.resetMain()
        }
    }

    private fun TestScope.settle() = advanceTimeBy(delayTimeMillis = 1_000)

    private fun home(name: String): HouseholdDomain =
        HouseholdDomain(
            id = name,
            name = name,
            currency = "EUR",
            timeZone = "Europe/Lisbon",
        )
}
