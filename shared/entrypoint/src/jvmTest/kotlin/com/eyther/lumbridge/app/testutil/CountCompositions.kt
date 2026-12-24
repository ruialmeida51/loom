package com.eyther.lumbridge.app.testutil

import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import java.util.concurrent.atomic.AtomicInteger

/** How often composables called [name] ran, rather than were skipped, until [action] settled. */
@OptIn(ExperimentalTestApi::class, InternalComposeTracingApi::class)
internal fun ComposeUiTest.countCompositions(name: String, action: () -> Unit): Int {
    waitForIdle()
    val composed = AtomicInteger()
    Composer.setTracer(tracer(name = name, composed = composed))
    try {
        action()
        waitForIdle()
    } finally {
        Composer.setTracer(null)
    }

    return composed.get()
}

@OptIn(InternalComposeTracingApi::class)
private fun tracer(name: String, composed: AtomicInteger) = object : CompositionTracer {
    override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) {
        if (".$name (" in info) composed.incrementAndGet()
    }

    override fun traceEventEnd() = Unit

    override fun isTraceInProgress(): Boolean = true
}
