package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class GroupManagementUiTest {
    @Test
    fun theFinalShoppingListCanBeDeletedAndReplacedWithoutShowingAnUnusableInput() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination(tag = "shopping_content")
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Your lists").performClick()
            onNode(hasText("New list") and hasAnyAncestor(hasTestTag("modal_sheet"))).assertIsDisplayed()
            onNodeWithText("Cancel").assertDoesNotExist()
            onNodeWithText("Done").assertDoesNotExist()
            onNodeWithTag("list_Groceries").assertIsSelected()
            waitForIdle()
            val screenshot = Image.makeFromBitmap(captureToImage().asSkiaBitmap())
            File(
                    System.getProperty("loom.screenshots.dir", "build/screenshots"),
                    "shopping-lists-light.png",
                )
                .apply { parentFile.mkdirs() }
                .writeBytes(checkNotNull(screenshot.encodeToData(EncodedImageFormat.PNG)).bytes)
            onNodeWithTag("list_Groceries").performClick()
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_list").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Create list").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("shopping_inline_input").assertDoesNotExist()
            onNodeWithText("Create list").performClick()
            onNodeWithText("Name").performTextInput("Weekend groceries")
            onNodeWithTag("save_shopping_list").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Weekend groceries").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("shopping_inline_input").assertIsDisplayed()
        }

    @Test
    fun aNewShoppingListKeepsTheIconChosenForIt() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination(tag = "shopping_content")
            onNodeWithTag("shopping_new_list").performClick()
            onNodeWithText("Name").performTextInput("Holiday")
            onNodeWithTag("list_icon_travel").performClick().assertIsSelected()
            waitForIdle()
            val screenshot = Image.makeFromBitmap(captureToImage().asSkiaBitmap())
            File(
                    System.getProperty("loom.screenshots.dir", "build/screenshots"),
                    "shopping-list-icon-light.png",
                )
                .apply { parentFile.mkdirs() }
                .writeBytes(checkNotNull(screenshot.encodeToData(EncodedImageFormat.PNG)).bytes)
            onNodeWithTag("save_shopping_list").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Holiday").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Edit").performClick()
            onNodeWithTag("list_icon_travel").assertIsSelected()
            onNodeWithTag("list_icon_bag").assertIsNotSelected()
        }

    @Test
    fun archivedTripsHaveTheirOwnSectionAndAreReopenedOrDeletedFromTheirOwnPage() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            onNodeWithText("New trip or event").performClick()
            onNodeWithTag("account_name").performTextInput("Finished holiday")
            onNodeWithTag("save_expense_account").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Finished holiday").fetchSemanticsNodes().isNotEmpty()
            }
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("Archive").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Archived").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("account_chip_Everyday").performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("All accounts").performClick()
            onNode(hasText("Finished holiday") and hasAnyAncestor(hasTestTag("modal_sheet")))
                .assertExists()
            onNode(hasText("Close") and hasAnyAncestor(hasTestTag("modal_sheet")))
                .assertDoesNotExist()
            onNode(hasText("Finished holiday") and hasAnyAncestor(hasTestTag("modal_sheet")))
                .performClick()
            awaitLoadedDestination(tag = "expenses_content")
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("Reopen").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Archived").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithTag("balances_actions").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_account").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("Finished holiday").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithText("Everyday").assertExists()
        }

    @Test
    fun anArchivedListStaysReadableAndIsReopenedFromItsOwnPage() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            startApp()
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination(tag = "shopping_content")
            onNodeWithTag("shopping_new_list").performClick()
            onNodeWithText("Name").performTextInput("Holiday")
            onNodeWithTag("save_shopping_list").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("list_chip_Holiday").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("list_chip_Groceries").performClick()
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Archive").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("shopping_inline_input").fetchSemanticsNodes().isEmpty()
            }
            onNodeWithText("“Groceries” is archived", substring = true).assertExists()
            onNodeWithTag("list_chip_Holiday").performClick()
            onNodeWithTag("shopping_inline_input").assertExists()
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Your lists").performClick()
            onNodeWithTag("list_Groceries").performClick()
            onNodeWithTag("edit_Avocados").assertIsNotEnabled()
            onNodeWithTag("check_Avocados").assertIsNotEnabled()
            onNodeWithTag("shopping_actions").performClick()
            onNodeWithText("Restore").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("list_chip_Groceries").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("list_chip_Groceries").assertIsSelected()
            onNodeWithTag("edit_Avocados").assertIsEnabled()
        }

    private fun ComposeUiTest.startApp() {
        setContent { LoomDemoApp() }
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty() &&
                onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
        }
    }
}
