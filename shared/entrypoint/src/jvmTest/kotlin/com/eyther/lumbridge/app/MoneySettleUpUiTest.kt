package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MoneySettleUpUiTest {

    @Test
    fun oneTapRecordsTheWholeRepaymentAndUndoTakesItBack() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openMoney()
            onNodeWithTag("month_spending").assertIsDisplayed()
            capture("money-overview")
            onNodeWithTag("settle_up").performClick()
            onNodeWithTag("settle_Alex").assertTextContains("Alex paid me")
            capture("settle-up")

            onNodeWithTag("settle_Alex").performClick()
            awaitText("Payment saved")
            onNodeWithTag("settle_Alex").assertDoesNotExist()
            capture("settle-up-saved")

            onNodeWithText("Undo").performClick()
            awaitText("Payment deleted")
            onNodeWithTag("settle_Alex").assertIsDisplayed()
        }

    @Test
    fun settlingEverythingSaysSoAndTheOverviewFollows() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openMoney()
            onNodeWithTag("settle_up").performClick()
            val people = onAllNodesWithTag("record_payment").fetchSemanticsNodes().size
            repeat(people) { index ->
                onAllNodesWithText("paid me", substring = true)[0].performClick()
                waitUntil(timeoutMillis = 5_000) {
                    onAllNodesWithTag("record_payment").fetchSemanticsNodes().size ==
                        people - index - 1
                }
            }
            onNodeWithTag("settle_up_done").assertIsDisplayed()
            capture("settle-up-done")
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("own_balance").assertTextEquals("You’re settled up")
            onNodeWithTag("settle_up").assertDoesNotExist()
            assertEquals(1, onAllNodesWithTag("see_balances").fetchSemanticsNodes().size)
        }

    @Test
    fun moneyStaysReadableWithLargeTextOnANarrowPhone() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.3f)) {
            openMoney()
            capture("money-large-text")
            onNodeWithTag("settle_up").performClick()
            capture("settle-up-large-text")
        }

    private fun SkikoComposeUiTest.awaitText(text: String) = waitUntil(timeoutMillis = 5_000) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }

    private fun SkikoComposeUiTest.openMoney() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_money").performClick()
        awaitLoadedDestination("expenses_content")
    }
}
