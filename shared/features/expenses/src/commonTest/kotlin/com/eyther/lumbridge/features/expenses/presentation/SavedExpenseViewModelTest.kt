package com.eyther.lumbridge.features.expenses.presentation

import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.SavedExpenseViewModel
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SavedExpenseViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val model = SavedExpenseViewModel(logManager = LogManager())

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun saysWhatWasSavedForAWhile() = runTest(dispatcher) {
        model.onExpenseSaved(amount = "€4.20", ticked = 0)
        assertIs<TextResource.Resource>(model.state.value.feedback)
        advanceTimeBy(2_000)

        model.onExpenseSaved(amount = "€23.47", ticked = 2)
        advanceTimeBy(2_000)
        // The first one's time does not take the second away.
        assertIs<TextResource.Plural>(assertNotNull(model.state.value.feedback))
        advanceUntilIdle()
        assertNull(model.state.value.feedback)
    }

    @Test
    fun saysNothingAboutWhatWasSavedBeforeTheAppClosed() = runTest(dispatcher) {
        model.onExpenseSaved(amount = null, ticked = 0)
        assertNull(model.state.value.feedback)
    }
}
