package com.eyther.lumbridge.app.testutil

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.savedstate.SavedState
import androidx.savedstate.read
import androidx.savedstate.savedState
import java.io.Serializable

/**
 * Closes an app in the background and opens it again. As on Android, only the saved state survives:
 * everything remembered and every ViewModel starts again.
 */
internal class AppRestart {
    private var registry by mutableStateOf(newRegistry(saved = null))
    private var owner by mutableStateOf(NewOwner())
    private var running by mutableStateOf(true)
    private var kept: Map<String, List<Any?>>? = null

    @Composable
    fun App(content: @Composable () -> Unit) {
        if (running)
            CompositionLocalProvider(
                LocalSaveableStateRegistry provides registry,
                LocalViewModelStoreOwner provides owner,
                content = content,
            )
    }

    /** The phone keeps its state now, while what is under way goes on until [restart]. */
    @OptIn(ExperimentalTestApi::class)
    fun background(test: ComposeUiTest) {
        test.runOnIdle { kept = registry.performSave().mapValues { (_, values) -> values.map(::written) } }
    }

    /** A copy of its own, as what the phone wrote down doesn't change with the app. */
    private fun written(value: Any?): Any? =
        when (value) {
            is MutableState<*> -> mutableStateOf(written(value.value))
            is List<*> -> value.map(::written)
            is Map<*, *> -> value.mapValues { (_, item) -> written(item) }
            else -> value
        }

    /** Turns [old] into [new] in what the phone keeps, for a place only an older version saved. */
    @OptIn(ExperimentalTestApi::class)
    fun rewriteSaved(test: ComposeUiTest, old: String, new: String) {
        background(test = test)
        kept = kept?.mapValues { (_, values) -> values.map { rewritten(it, old = old, new = new) } }
    }

    private fun rewritten(value: Any?, old: String, new: String): Any? =
        when (value) {
            is String -> value.replace(oldValue = old, newValue = new)
            is MutableState<*> -> mutableStateOf(rewritten(value.value, old = old, new = new))
            is List<*> -> value.map { rewritten(it, old = old, new = new) }
            is Map<*, *> ->
                value.entries.associate { (key, item) ->
                    rewritten(key, old = old, new = new) to rewritten(item, old = old, new = new)
                }
            is SavedState ->
                savedState(
                    initialState = value
                        .read { toMap() }
                        .mapValues { (_, item) -> rewritten(item, old = old, new = new) },
                )
            else -> value
        }

    @OptIn(ExperimentalTestApi::class)
    fun restart(test: ComposeUiTest, whileClosed: () -> Unit = {}) {
        test.runOnIdle {
            val saved = kept ?: registry.performSave()
            kept = null
            running = false
            registry = newRegistry(saved = saved)
        }
        test.waitForIdle()
        test.runOnIdle {
            owner.viewModelStore.clear()
            owner = NewOwner()
            whileClosed()
            running = true
        }
    }

    private fun newRegistry(saved: Map<String, List<Any?>>?): SaveableStateRegistry =
        SaveableStateRegistry(restoredValues = saved, canBeSaved = ::fitsAndroid)

    /** What Android can write down; a real phone refuses the rest with an exception. */
    private fun fitsAndroid(value: Any?): Boolean =
        when (value) {
            is MutableState<*> -> fitsAndroid(value.value)
            is List<*> -> value.all(::fitsAndroid)
            is Map<*, *> -> value.all { (key, item) -> fitsAndroid(key) && fitsAndroid(item) }
            null,
            is String,
            is Number,
            is Boolean,
            is Enum<*>,
            is IntArray,
            is FloatArray,
            is SavedState,
            -> true
            // A list row without a key of its own is Parcelable there.
            else -> value is Serializable || value::class.simpleName == "DefaultLazyKey"
        }

    private class NewOwner : ViewModelStoreOwner {
        override val viewModelStore: ViewModelStore = ViewModelStore()
    }
}
