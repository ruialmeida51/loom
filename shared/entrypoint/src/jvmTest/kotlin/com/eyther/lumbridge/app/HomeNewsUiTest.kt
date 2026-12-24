package com.eyther.lumbridge.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.demo.data.DemoPictures
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.domain.todayIso
import com.eyther.lumbridge.core.presentation.components.picture.LocalPictureLoader
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

/** The news on Home, and where a bill told about there leads. */
@OptIn(ExperimentalTestApi::class)
class HomeNewsUiTest {
    private val store = DemoHouseholdStore(DemoHouseholdStore.households.first())

    @Test
    fun severalStoriesSitSideBySideAndTheNextOnePeeks() =
        runSkikoComposeUiTest(size = Size(320f, 640f), density = Density(1f, 1.3f)) {
            openNews()
            val cards = cards()
            assertEquals(3, cards.size)
            assertEquals(1, cards.map { it.size.height }.distinct().size)
            val screen = onNodeWithTag("home_content").fetchSemanticsNode().boundsInRoot
            assertEquals(screen.right, cards[1].boundsInRoot.right)
            assertTrue(cards[1].boundsInRoot.width >= 24f)
            capture("home-news-narrow")

            onNodeWithText("Rents steady across the city this autumn").performScrollTo()
            val last = cards().last()
            assertEquals(last.size.width.toFloat(), last.boundsInRoot.width)
            capture("home-news-narrow-end")
        }

    @Test
    fun theAddButtonLeavesTheLastCardFree() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            openNews()
            repeat(3) { onNodeWithTag("home_content").performTouchInput { swipeUp() } }
            waitForIdle()
            val add = onNodeWithTag("home_add_task").fetchSemanticsNode().boundsInRoot
            assertTrue(cards().all { it.boundsInRoot.bottom <= add.top })
            capture("home-news")
        }

    @Test
    fun oneStoryTakesTheWholeWidth() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            store.articles.update { it.take(1) }
            openNews()
            val card = cards().single().boundsInRoot
            val screen = onNodeWithTag("home_content").fetchSemanticsNode().boundsInRoot
            assertEquals(card.left - screen.left, screen.right - card.right)
            assertTrue(card.width > screen.width * 0.85f)
            capture("home-news-one")
        }

    @Test
    fun aDueBillOpensTheRegularBills() =
        runSkikoComposeUiTest(size = Size(824f, 1720f), density = Density(2f)) {
            val today = LocalDate.parse(todayIso(store.context.timeZone))
            store.recurring.update { bills -> bills.map { it.copy(nextOn = today) } }
            startHome()
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_next_bill"))
            capture("home-bill")
            onNodeWithTag("home_next_bill").performClick()
            awaitLoadedDestination("expenses_content")
            onNodeWithTag("money_bills").assertIsSelected()
            onNodeWithTag("expenses_content")
                .performScrollToNode(hasTestTag("recurring_bill_Internet"))
            capture("home-bill-opened")
        }

    private fun SkikoComposeUiTest.openNews() {
        startHome()
        onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_feed_preview"))
        waitForIdle()
    }

    private fun SkikoComposeUiTest.cards() =
        onAllNodes(
            SemanticsMatcher("is a story") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)
                    .orEmpty()
                    .startsWith("article_card_")
            },
        ).fetchSemanticsNodes()

    private fun SkikoComposeUiTest.startHome() {
        setContent {
            CompositionLocalProvider(LocalPictureLoader provides DemoPictures) {
                LoomTheme(ThemeMode.LIGHT) {
                    DemoPortalHost(
                        stores = mapOf(store.context.id to store),
                        selectedId = store.context.id,
                        onSelect = {},
                        onSignOut = {},
                    )
                }
            }
        }
        awaitLoadedDestination("home_content")
    }
}
