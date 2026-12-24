package com.eyther.lumbridge.app

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.countCompositions
import com.eyther.lumbridge.core.presentation.components.calendar.CalendarActions
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.feed.presentation.components.ArticleCard
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityKindDomain
import com.eyther.lumbridge.features.notes.presentation.components.HouseActivityRow
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate

private const val ITEM = "Oat milk"

/**
 * Only what changed may compose again. Data that loads again makes new objects for what stayed the
 * same; rows that show dates only see that nothing changed thanks to
 * `config/compose-stability.conf`.
 */
@OptIn(ExperimentalTestApi::class)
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

    @Test
    fun aLetterInTheAddLineLeavesTheItemsAlone() = onShopping {
        onNodeWithTag("shopping_inline_input").performTextInput("Mil")

        val lines = countCompositions(name = "cardSegment") {
            onNodeWithTag("shopping_inline_input").performTextInput("k")
        }

        // Every line of the card paints its own piece. The add line may do so twice, for the
        // letter and for the state that carries it.
        assertTrue(lines in 1..2, "$lines lines were composed")
    }

    @Test
    fun aLetterInAnItemsNameLeavesTheOtherItemsAlone() = onShopping {
        onNodeWithTag("edit_$ITEM").performClick()
        onNodeWithTag("edit_input_$ITEM").performTextInput("a")

        val rows = countCompositions(name = "ShoppingItemRow") {
            onNodeWithTag("edit_input_$ITEM").performTextInput("b")
        }

        assertEquals(expected = 1, actual = rows)
    }

    @Test
    fun tickingAnItemComposesOnlyItsOwnRow() = onShopping {
        val rows = countCompositions(name = "ShoppingItemRow") {
            onNodeWithTag("check_$ITEM").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodes(hasTestTag("check_$ITEM") and isOn() and isEnabled())
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
        }

        // Once while it is saved and once in the basket; the two can fall in one frame.
        assertTrue(rows in 1..2, "$rows rows were composed")
    }

    @Test
    fun theArrowOfTheCalendarTurnsWithoutComposing() = runComposeUiTest {
        val expanded = mutableStateOf(false)
        setContent {
            LoomTheme(mode = ThemeMode.LIGHT) {
                CalendarActions(
                    expanded = expanded.value,
                    showsReturnToToday = false,
                    onReturnToToday = {},
                    onToggle = {},
                )
            }
        }

        val composed = countCompositions(name = "PillRowAction") { expanded.value = true }

        assertEquals(expected = 1, actual = composed)
    }

    private fun onShopping(check: SkikoComposeUiTest.() -> Unit) =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            ThemePreferences.set("LIGHT")
            setContent { LoomDemoApp() }
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination("shopping_content")
            check()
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
        val composed = countCompositions(name = name) { items.value = after() }

        assertEquals(expected = expected, actual = composed)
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
