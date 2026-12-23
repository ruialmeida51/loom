package com.eyther.lumbridge.features.wishlists.testutil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain

private const val FIRST_LOAD = 300L

/** Runs [block] on a ViewModel somebody is looking at, once it has loaded. */
@OptIn(ExperimentalCoroutinesApi::class)
internal suspend fun <T : ViewModel> TestScope.withViewModel(
    create: () -> T,
    state: (viewModel: T) -> Flow<*>,
    block: suspend TestScope.(viewModel: T) -> Unit,
) {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    val store = ViewModelStore()
    try {
        val viewModel = create()
        store.put("tested", viewModel)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            state(viewModel).collect()
        }
        runCurrent()
        advanceTimeBy(FIRST_LOAD)
        runCurrent()
        block(viewModel)
    } finally {
        store.clear()
        Dispatchers.resetMain()
    }
}
