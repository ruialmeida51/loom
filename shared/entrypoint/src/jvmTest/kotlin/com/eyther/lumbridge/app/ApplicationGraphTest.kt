package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.features.authentication.domain.datasource.AuthenticationDataSource
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertSame
import kotlin.test.assertTrue
import org.koin.compose.koinInject
import org.koin.core.context.stopKoin

/** Android recreates the activity for a new theme or language, while its ViewModels live on. */
@OptIn(ExperimentalTestApi::class)
class ApplicationGraphTest {
    @AfterTest
    fun closeGraph() {
        stopKoin()
    }

    @Test
    fun aRecreatedActivitySharesTheGraphItsViewModelsKept() = runSkikoComposeUiTest {
        val activity = object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
        val seen = mutableListOf<Shared>()
        var kept: Shared? = null
        var running by mutableStateOf(true)
        setContent {
            if (running)
                CompositionLocalProvider(LocalViewModelStoreOwner provides activity) {
                    ApplicationGraph {
                        val shared = Shared(
                            access = koinInject(),
                            authentication = koinInject(),
                        )
                        kept = viewModel { KeptViewModel(shared) }.shared
                        seen += shared
                    }
                }
        }
        waitForIdle()
        repeat(2) {
            running = false
            waitForIdle()
            running = true
            waitForIdle()
        }
        assertTrue(seen.size >= 3)
        for (shared in seen) {
            assertSame(kept?.access, shared.access)
            assertSame(kept?.authentication, shared.authentication)
        }
        activity.viewModelStore.clear()
    }

    private class Shared(
        val access: SupabaseAccess,
        val authentication: AuthenticationDataSource,
    )

    private class KeptViewModel(val shared: Shared) : ViewModel()
}
