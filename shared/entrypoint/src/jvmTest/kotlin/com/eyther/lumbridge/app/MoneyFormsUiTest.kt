package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MoneyFormsUiTest {

    @Test
    fun saveNamesTheAmountAndRepeatExplainsItself() =
        runSkikoComposeUiTest(size = Size(440f, 860f)) {
            openExpenseForm()
            onNodeWithTag("save_expense").assertTextEquals("Save")
            onNodeWithTag("expense_amount").performTextInput("48.00")
            onNodeWithTag("save_expense").assertTextEquals("Save €48.00")
            onNodeWithTag("expense_date").performScrollTo().assertTextContains("Today")
            onNodeWithTag("expense_date").performClick()
            onNodeWithText("Yesterday").performClick()
            onNodeWithTag("expense_date").assertTextContains("Yesterday")
            onNodeWithText("Add expense").assertExists()
            onNodeWithTag("expense_recurring")
                .performScrollTo()
                .assertTextContains("Never")
                .performClick()
            onNodeWithText("Every month").performClick()
            onNodeWithTag("expense_recurring")
                .assertTextContains("Every month")
                .assertTextContains("on day", substring = true)
            onNodeWithText("Add bill").assertExists()
            onNodeWithTag("expense_category_food_drink").performScrollTo().performClick().assertIsSelected()
            capture("expense-form-food")
        }

    @Test
    fun aLongAmountStaysOnTheCardOnANarrowPhoneWithLargeText() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.3f)) {
            openExpenseForm()
            onNodeWithTag("expense_amount").performTextInput("1234567.89")
            onNodeWithTag("expense_title").performTextInput("A very long description of a trip")
            val currency = onNodeWithTag("expense_currency").fetchSemanticsNode().boundsInWindow
            assertTrue(currency.right <= 360f, "The currency control must stay on screen")
            capture("expense-form-long")
            onNodeWithTag("split_method_pill").performScrollTo().performClick()
            onNodeWithTag("split_method_percentages").performClick()
            capture("split-percentages-narrow")
        }

    private fun SkikoComposeUiTest.openExpenseForm() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
        onNodeWithTag("navigation_money").performClick()
        awaitLoadedDestination("expenses_content")
        onNodeWithTag("add_expense").performClick()
        waitForIdle()
    }
}
