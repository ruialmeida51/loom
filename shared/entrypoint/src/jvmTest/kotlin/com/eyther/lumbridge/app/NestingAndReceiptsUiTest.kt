package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.math.abs
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NestingAndReceiptsUiTest {
    @Test
    fun swipesGroupItemsAndParentDeletionPromotesChildrenWhileUndoRestoresThem() =
        runSkikoComposeUiTest(size = Size(390f, 800f), density = Density(1f, 1.2f)) {
            ThemePreferences.set("LIGHT")
            setContent { LoomDemoApp() }
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination("shopping_content")
            onNodeWithTag("edit_Cherry tomatoes").performTouchInput { swipeRight() }
            waitUntil(timeoutMillis = 5_000) { indent("Cherry tomatoes", "Avocados") > 20f }
            capture("shopping-nested-light")
            onNodeWithTag("check_Avocados").performClick()
            onNodeWithText("In the basket").assertExists()
            onNodeWithTag("check_Cherry tomatoes").assertIsOn()
            // Something in the basket opens its sheet right away.
            onNodeWithTag("edit_Avocados").performScrollTo().performClick()
            onNodeWithTag("item_actions").performClick()
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_grocery").performClick()
            waitUntil(timeoutMillis = 5_000) { abs(indentFromComposer("Cherry tomatoes")) < 2f }
            onNodeWithTag("check_Avocados").assertDoesNotExist()
            onNodeWithText("Undo").performClick()
            waitUntil(timeoutMillis = 5_000) { indent("Cherry tomatoes", "Avocados") > 20f }
            onNodeWithTag("edit_Cherry tomatoes").performTouchInput { swipeLeft() }
            waitUntil(timeoutMillis = 5_000) { abs(indent("Cherry tomatoes", "Avocados")) < 2f }
        }

    @Test
    fun receiptOpensInItsOwnViewerAndDeletionNeedsConfirmation() =
        runSkikoComposeUiTest(size = Size(360f, 780f), density = Density(1f, 1.3f)) {
            ThemePreferences.set("DARK")
            setContent { LoomDemoApp() }
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination("expenses_content")
            // Scroll to the end, where the list's bottom padding lifts the last row above the button.
            onNodeWithTag("expenses_content").performTouchInput { swipeUp() }
            onNodeWithText("The weekly shop").performClick()
            awaitLoadedDestination("expense_details_content")
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("receipt_thumbnail").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithTag("receipt_thumbnail").performScrollTo().assertIsDisplayed()
            capture("receipt-preview-dark-narrow")
            onNodeWithTag("receipt_thumbnail").performClick()
            onNodeWithTag("receipt_viewer").assertExists()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("receipt_zoom_reset").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithContentDescription("Zoom in").performClick()
            onNodeWithTag("receipt_zoom_reset").performClick()
            capture("receipt-viewer-dark-narrow")
            onNodeWithContentDescription("Back").performClick()
            awaitLoadedDestination("expense_details_content")
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete receipt").performClick()
            onNodeWithTag("confirm_delete_receipt").assertIsDisplayed()
            onNodeWithText("Cancel").performClick()
            onNodeWithText("Tap to see the photo").assertExists()
            onNodeWithTag("record_menu").performClick()
            onNodeWithText("Delete receipt").performClick()
            onNodeWithTag("confirm_delete_receipt").performClick()
            onNodeWithTag("confirm_delete_receipt").assertDoesNotExist()
            onNodeWithText("Receipt deleted").assertExists()
            onNodeWithTag("success_snackbar").performTouchInput {
                swipe(start = center, end = center + Offset(x = 0f, y = 200f))
            }
            onNodeWithText("Receipt deleted").assertDoesNotExist()
            onNodeWithText("Add receipt").performScrollTo().performClick()
            onNodeWithText("Choose photo").assertIsDisplayed()
        }

    @Test
    fun favouritesAreVisibleAndCanRestoreARemovedItemWithoutOpeningAnItemForm() =
        runSkikoComposeUiTest(size = Size(390f, 800f), density = Density(1f, 1.2f)) {
            ThemePreferences.set("LIGHT")
            setContent { LoomDemoApp() }
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_shopping").performClick()
            awaitLoadedDestination("shopping_content")
            openItemMenu("Avocados")
            onNodeWithText("Add to favourites").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("item_actions").fetchSemanticsNodes().isEmpty()
            }
            openItemMenu("Avocados")
            onNodeWithText("Delete").performClick()
            onNodeWithTag("confirm_delete_grocery").performClick()
            onNodeWithText("Undo").assertExists()
            onNodeWithTag("shopping_favorites").performScrollTo().performClick()
            onNodeWithTag("favorite_Avocados").performClick()
            onNodeWithTag("favorite_Avocados").assertTextContains("Already on the list")
            capture("shopping-favourites-light")
            onNodeWithContentDescription("Remove Avocados from favourites").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("favorite_Avocados").fetchSemanticsNodes().isEmpty()
            }
        }

    private fun SkikoComposeUiTest.openItemMenu(name: String) {
        onNodeWithTag("edit_$name").performClick()
        onNodeWithTag("open_item_$name").performClick()
        onNodeWithTag("item_actions").performClick()
    }

    private fun SkikoComposeUiTest.indent(child: String, parent: String): Float =
        onNodeWithTag("check_$child").fetchSemanticsNode().boundsInWindow.left -
            onNodeWithTag("check_$parent").fetchSemanticsNode().boundsInWindow.left

    private fun SkikoComposeUiTest.indentFromComposer(child: String): Float =
        onNodeWithTag("check_$child").fetchSemanticsNode().boundsInWindow.left -
            onNodeWithTag("shopping_entry_checkbox").fetchSemanticsNode().boundsInWindow.left

}
