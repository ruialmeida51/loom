package com.eyther.lumbridge.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class FeedManagementUiTest {
    @Test
    fun subscriptionsCanBeAddedEditedAndRemovedFromTheirOwnDestination() =
        runSkikoComposeUiTest(size = Size(440f, 760f)) {
            ThemePreferences.set("LIGHT")
            setContent { Box(Modifier.fillMaxSize().testTag("feed_app")) { LoomDemoApp() } }
            awaitLoadedDestination(tag = "home_content")
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_feed_preview"))
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("All news").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("All news").performClick()
            awaitLoadedDestination(tag = "feed_menu")
            onNodeWithTag("feed_menu").performClick()
            onNodeWithText("News sources").performClick()
            awaitLoadedDestination(tag = "feed_subscriptions")
            onNodeWithTag("add_feed").performClick()
            onNodeWithText("https://…")
                .performTextInput("https://rss.impresa.pt/feed/latest/expresso.rss")
            onNodeWithTag("save_feed_subscription").performClick()
            onNodeWithTag("feed_subscriptions").performScrollToNode(hasText("rss.impresa.pt"))
            onNodeWithText("rss.impresa.pt").assertExists()
            onNodeWithText("rss.impresa.pt").performClick()
            onNodeWithText("https://…").performTextReplacement("https://www.nasa.gov/feed/")
            onNodeWithTag("save_feed_subscription").performClick()
            onNodeWithTag("feed_subscriptions").performScrollToNode(hasText("www.nasa.gov"))
            onNodeWithText("www.nasa.gov").assertExists()
            onNodeWithText("www.nasa.gov").performClick()
            onNodeWithTag("feed_subscription_menu").performClick()
            onNodeWithText("Refresh").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithTag("modal_sheet").fetchSemanticsNodes().isEmpty() &&
                    onAllNodesWithText("Feed updated").fetchSemanticsNodes().isNotEmpty()
            }
            onNodeWithText("www.nasa.gov").performClick()
            onNodeWithTag("feed_subscription_menu").performClick()
            onNodeWithText("Remove").performClick()
            onNodeWithTag("confirm_remove_feed").performClick()
            waitUntil(timeoutMillis = 5000) {
                onAllNodesWithText("www.nasa.gov").fetchSemanticsNodes().isEmpty()
            }
            waitForIdle()
            val output =
                File(
                    System.getProperty("loom.screenshots.dir", "build/screenshots"),
                    "feed-management-light.png",
                )
            output.parentFile.mkdirs()
            output.writeBytes(
                requireNotNull(
                        Image.makeFromBitmap(
                                onNodeWithTag("feed_app").captureToImage().asSkiaBitmap(),
                            )
                            .encodeToData(EncodedImageFormat.PNG),
                    )
                    .bytes,
            )
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("feed_menu").assertExists()
            for ((mode, name) in listOf("LIGHT" to "feed-light", "DARK" to "feed-dark")) {
                ThemePreferences.set(mode)
                waitForIdle()
                val screen =
                    File(
                        System.getProperty("loom.screenshots.dir", "build/screenshots"),
                        "$name.png",
                    )
                screen.writeBytes(
                    requireNotNull(
                            Image.makeFromBitmap(
                                    onNodeWithTag("feed_app").captureToImage().asSkiaBitmap(),
                                )
                                .encodeToData(EncodedImageFormat.PNG),
                        )
                        .bytes,
                )
            }
            onNodeWithContentDescription("Back").performClick()
            onNodeWithTag("home_content").assertExists()
        }
}
