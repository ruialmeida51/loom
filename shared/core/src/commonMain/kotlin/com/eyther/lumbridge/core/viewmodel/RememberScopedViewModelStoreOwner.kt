package com.eyther.lumbridge.core.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * A ViewModel store that lives as long as the surrounding one (such as a navigation entry) but
 * starts empty whenever [scope] changes. A Host uses it so that everything built from one
 * dependency graph is dropped together when that graph is replaced, while leaving and returning
 * to the same graph keeps its screens.
 */
@Composable
fun rememberScopedViewModelStoreOwner(scope: Any): ViewModelStoreOwner {
    val holder = viewModel { ScopedViewModelStores() }
    val store = holder.storeFor(scope = scope)
    return remember(store) {
        object : ViewModelStoreOwner {
            override val viewModelStore: ViewModelStore = store
        }
    }
}

private class ScopedViewModelStores : ViewModel() {
    private var scope: Any? = null
    private var store = ViewModelStore()

    fun storeFor(scope: Any): ViewModelStore {
        if (scope !== this.scope) {
            store.clear()
            store = ViewModelStore()
            this.scope = scope
        }
        return store
    }

    override fun onCleared() {
        store.clear()
    }
}
