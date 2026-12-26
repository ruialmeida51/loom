package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Shopping lists and Money accounts in the order somebody likes on this phone. */
@OptIn(ExperimentalTestApi::class)
class OwnOrderUiTest {
    @Test
    fun aHeldListPillIsDraggedAndTheRowsInYourListsAgree() =
        runSkikoComposeUiTest(size = PHONE) {
            openShoppingWithLists("Ikea", "Pharmacy")
            assertEquals(listOf("Groceries", "Ikea", "Pharmacy"), listPills())

            val step = widthOf("list_chip_Ikea") * 0.8f
            onNodeWithTag("list_chip_Groceries").performTouchInput {
                hold()
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = step / DRAG_STEPS, y = 0f)) }
            }
            capture("shopping-list-dragging")
            onNodeWithTag("list_chip_Groceries").performTouchInput { up() }
            waitForIdle()
            assertEquals(listOf("Ikea", "Groceries", "Pharmacy"), listPills())
            // The list that was open is still open: a drag is not a tap.
            onNodeWithTag("list_chip_Pharmacy").assertIsSelected()
            onNodeWithTag("list_chip_Groceries").performClick().assertIsSelected()

            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Your lists").performClick()
            onNodeWithText("The order is only for this phone").assertExists()
            assertEquals(listOf("Ikea", "Groceries", "Pharmacy"), tagged("list_actions_", down))
            val row = heightOf("list_Ikea")
            onNodeWithTag("reorder_list_Pharmacy").performTouchInput {
                down(center)
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = 0f, y = -row * 2 / DRAG_STEPS)) }
            }
            capture("shopping-lists-dragging")
            onNodeWithTag("reorder_list_Pharmacy").performTouchInput { up() }
            waitForIdle()
            assertEquals(listOf("Pharmacy", "Ikea", "Groceries"), tagged("list_actions_", down))
            assertEquals(listOf("Pharmacy", "Ikea", "Groceries"), listPills())
        }

    @Test
    fun aPillHeldAtTheEdgeScrollsTheRowAndASwipeOnlyScrolls() =
        runSkikoComposeUiTest(size = Size(320f, 760f)) {
            openShoppingWithLists("Ikea", "Birthday party")
            // A quick swipe over the pills scrolls them and moves none.
            onNodeWithTag("list_chip_Birthday party").performTouchInput {
                down(center)
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = 20f, y = 0f), delayMillis = 5) }
                up()
            }
            waitForIdle()
            assertEquals(listOf("Birthday party", "Groceries", "Ikea"), listPills())

            val start = leftOf("list_chip_Birthday party")
            onNodeWithTag("list_chip_Groceries").performTouchInput {
                hold()
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = 120f / DRAG_STEPS, y = 0f)) }
            }
            waitUntil(timeoutMillis = 5_000) {
                listPills() == listOf("Birthday party", "Ikea", "Groceries")
            }
            onNodeWithTag("list_chip_Groceries").performTouchInput { up() }
            waitForIdle()
            assertEquals(listOf("Birthday party", "Ikea", "Groceries"), listPills())
            assertTrue(leftOf("list_chip_Birthday party") < start)
        }

    @Test
    fun aPillHeldStillAtAnEdgeTravelsToTheEndOfTheRowAndBack() =
        runSkikoComposeUiTest(size = Size(320f, 760f)) {
            openShoppingWithLists(*MANY_LISTS)
            val first = MANY_LISTS.first()
            val others = MANY_LISTS.drop(1) + "Groceries"

            onNodeWithTag("list_chip_$first").performScrollTo().performTouchInput {
                hold()
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = 260f / DRAG_STEPS, y = 0f)) }
            }
            waitUntil(timeoutMillis = 10_000) { listPills() == others + first }
            // The finger has not moved off the pill, so the same one goes all the way back.
            onNodeWithTag("list_chip_$first").performTouchInput {
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = -290f / DRAG_STEPS, y = 0f)) }
            }
            waitUntil(timeoutMillis = 10_000) { listPills() == listOf(first) + others }
            onNodeWithTag("list_chip_$first").performTouchInput { up() }
            waitForIdle()
            assertEquals(listOf(first) + others, listPills())
        }

    @Test
    fun aRowHeldStillAtTheEdgeOfALongSheetTravelsToItsEnd() =
        runSkikoComposeUiTest(size = Size(320f, 560f)) {
            openShoppingWithLists(*MANY_LISTS)
            val first = MANY_LISTS.first()
            val others = MANY_LISTS.drop(1) + "Groceries"
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Your lists").performClick()
            waitForIdle()

            onNodeWithTag("reorder_list_$first").performTouchInput {
                down(center)
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = 0f, y = 420f / DRAG_STEPS)) }
            }
            waitUntil(timeoutMillis = 10_000) {
                tagged("list_actions_", down) == others + first
            }
            onNodeWithTag("reorder_list_$first").performTouchInput { up() }
            waitForIdle()
            assertEquals(others + first, tagged("list_actions_", down))
        }

    @Test
    fun aHeldAccountPillIsDraggedAndCanBeMovedWithoutDragging() =
        runSkikoComposeUiTest(size = PHONE) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination("expenses_content")
            // The account in view has a tag of its own.
            assertEquals(listOf("expense_accounts", TRIP), accountPills())

            val step = widthOf(TRIP) * 0.8f
            onNodeWithTag("expense_accounts").performTouchInput {
                hold()
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = step / DRAG_STEPS, y = 0f)) }
            }
            capture("money-account-dragging")
            onNodeWithTag("expense_accounts").performTouchInput { up() }
            waitForIdle()
            assertEquals(listOf(TRIP, "expense_accounts"), accountPills())
            onNodeWithTag("expense_accounts").assertIsSelected()

            act(tag = "expense_accounts", label = "Move earlier")
            assertEquals(listOf("expense_accounts", TRIP), accountPills())

            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            onNodeWithText("The order is only for this phone").assertExists()
            val row = heightOf("reorder_account_Everyday")
            onNodeWithTag("reorder_account_Everyday").performTouchInput {
                down(center)
                repeat(times = DRAG_STEPS) { moveBy(Offset(x = 0f, y = row * 1.5f / DRAG_STEPS)) }
            }
            capture("money-accounts-dragging")
            onNodeWithTag("reorder_account_Everyday").performTouchInput { up() }
            waitForIdle()
            assertEquals(listOf(TRIP, "expense_accounts"), accountPills())
        }

    private fun SkikoComposeUiTest.openShoppingWithLists(vararg names: String) {
        startApp()
        onNodeWithTag("navigation_shopping").performClick()
        awaitLoadedDestination("shopping_content")
        names.forEach { name ->
            onNodeWithTag("shopping_new_list").performScrollTo().performClick()
            onNodeWithText("Name").performTextInput(name)
            onNodeWithTag("save_shopping_list").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("list_chip_$name").fetchSemanticsNodes().isNotEmpty()
            }
            waitForIdle()
        }
    }

    private fun SkikoComposeUiTest.startApp() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
    }

    private fun TouchInjectionScope.hold() {
        down(center)
        advanceEventTime(viewConfiguration.longPressTimeoutMillis + 100)
        move()
    }

    private fun SkikoComposeUiTest.act(tag: String, label: String) {
        onNodeWithTag(tag)
            .fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
            .single { it.label == label }
            .let { action -> runOnIdle { action.action() } }
        waitForIdle()
    }

    private fun SkikoComposeUiTest.listPills(): List<String> = tagged("list_chip_", across)

    private fun SkikoComposeUiTest.accountPills(): List<String> =
        listOf(TRIP, "expense_accounts").sortedBy { tag -> leftOf(tag) }

    private fun SkikoComposeUiTest.leftOf(tag: String): Float =
        onNodeWithTag(tag).fetchSemanticsNode().positionInRoot.x

    private fun SkikoComposeUiTest.widthOf(tag: String): Float =
        onNodeWithTag(tag).fetchSemanticsNode().size.width.toFloat()

    private fun SkikoComposeUiTest.heightOf(tag: String): Float =
        onNodeWithTag(tag).fetchSemanticsNode().size.height.toFloat()

    private val across: (position: Offset) -> Float = { it.x }
    private val down: (position: Offset) -> Float = { it.y }

    /** What follows [prefix] in the tags on screen, in the order they are seen. */
    private fun SkikoComposeUiTest.tagged(
        prefix: String,
        along: (position: Offset) -> Float,
    ): List<String> =
        onAllNodes(
            SemanticsMatcher("has a tag starting with $prefix") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true
            },
        )
            .fetchSemanticsNodes()
            .sortedBy { along(it.positionInRoot) }
            .map { it.config[SemanticsProperties.TestTag].removePrefix(prefix) }

    private companion object {
        val PHONE = Size(440f, 900f)
        // Before Groceries in the alphabet, so the household's own list starts out last.
        val MANY_LISTS = arrayOf("Attic", "Baby", "Camping", "Dog", "Easter", "Farm", "Garden")
        const val DRAG_STEPS = 20
        const val TRIP = "account_chip_Porto weekend"
    }
}
