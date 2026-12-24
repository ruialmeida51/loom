package com.eyther.lumbridge.app

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composer
import androidx.compose.runtime.CompositionTracer
import androidx.compose.runtime.InternalComposeTracingApi
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.feed.presentation.components.ArticleCard
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityKindDomain
import com.eyther.lumbridge.features.notes.presentation.components.HouseActivityRow
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

/**
 * Data that loads again makes new objects for what stayed the same. Rows that show dates only see
 * that nothing changed thanks to `config/compose-stability.conf`.
 */
@OptIn(ExperimentalTestApi::class, InternalComposeTracingApi::class)
class RecompositionUiTest {

    @Test
    fun onlyTheChangedLineOfHouseNewsIsComposedAgain() = assertComposedAgain(
        name = "HouseActivityRow",
        before = { listOf(activity("Milk"), activity("Bread"), activity("Eggs")) },
        after = { listOf(activity("Milk"), activity("Tea"), activity("Eggs")) },
        expected = 1,
    ) { item ->
        HouseActivityRow(item = item)
    }

    @Test
    fun theSameHouseNewsIsNotComposedAgain() = assertComposedAgain(
        name = "HouseActivityRow",
        before = { listOf(activity("Milk"), activity("Bread")) },
        after = { listOf(activity("Milk"), activity("Bread")) },
        expected = 0,
    ) { item ->
        HouseActivityRow(item = item)
    }

    @Test
    fun theSameStoriesAreNotComposedAgain() = assertComposedAgain(
        name = "ArticleCard",
        before = { listOf(article("One"), article("Two")) },
        after = { listOf(article("One"), article("Two")) },
        expected = 0,
    ) { article ->
        ArticleCard(article = article, onOpen = {})
    }

    private fun <T> assertComposedAgain(
        name: String,
        before: () -> List<T>,
        after: () -> List<T>,
        expected: Int,
        row: @Composable (item: T) -> Unit,
    ) = runComposeUiTest {
        val items = mutableStateOf(value = before(), policy = referentialEqualityPolicy())
        setContent {
            LoomTheme(mode = ThemeMode.LIGHT) {
                Column {
                    for (item in items.value) row(item)
                }
            }
        }
        waitForIdle()
        val composed = AtomicInteger()
        Composer.setTracer(tracer(name = name, composed = composed))
        try {
            items.value = after()
            waitForIdle()
        } finally {
            Composer.setTracer(null)
        }

        assertEquals(expected = expected, actual = composed.get())
    }

    private fun tracer(name: String, composed: AtomicInteger) = object : CompositionTracer {
        override fun traceEventStart(key: Int, dirty1: Int, dirty2: Int, info: String) {
            if (".$name (" in info) composed.incrementAndGet()
        }

        override fun traceEventEnd() = Unit

        override fun isTraceInProgress(): Boolean = true
    }

    private fun activity(subject: String) = HouseActivityUi(
        activity = HouseActivityDomain(
            kind = HouseActivityKindDomain.SHOPPING,
            actorId = "maya",
            targetId = null,
            subject = subject,
            amount = null,
            count = 1,
            happenedAt = Instant.fromEpochSeconds(1_700_000_000),
        ),
        actor = null,
        target = null,
        actorIsUser = false,
        targetIsUser = false,
        happenedOn = LocalDate(year = 2026, month = 12, day = 23),
        today = LocalDate(year = 2026, month = 12, day = 24),
        time = "10:00",
    )

    private fun article(title: String) = ArticlePreviewUi(
        id = title,
        title = title,
        url = "https://example.com/$title",
        source = "Example",
        publishedOn = LocalDate(year = 2026, month = 12, day = 23),
        today = LocalDate(year = 2026, month = 12, day = 24),
    )
}
