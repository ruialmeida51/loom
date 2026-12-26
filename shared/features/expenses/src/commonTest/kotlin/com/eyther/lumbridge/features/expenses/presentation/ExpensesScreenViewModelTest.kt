package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.presentation.model.MoneySectionUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpensesScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

class ExpensesScreenViewModelTest {

    @Test
    fun theChosenListOutlivesTheApp() {
        val phone = SavedStateHandle()
        val viewModel = viewModel(savedStateHandle = phone)
        assertEquals(MoneySectionUi.EXPENSES, viewModel.state.value.section)
        viewModel.onSectionSelected(MoneySectionUi.BILLS)

        val saved = SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )
        assertEquals(
            MoneySectionUi.BILLS,
            viewModel(savedStateHandle = saved).state.value.section,
        )
    }

    private fun viewModel(savedStateHandle: SavedStateHandle): ExpensesScreenViewModel =
        ExpensesScreenViewModel(logManager = LogManager(), savedStateHandle = savedStateHandle)
}
