package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runSkikoComposeUiTest
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NewsPicturesUiTest {
    @Test
    fun todaysReadsCloseTheHouseOverviewWithTheirPictures() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            ThemePreferences.set("LIGHT")
            setContent { LoomDemoApp() }
            waitUntil(timeoutMillis = 10_000) {
                onAllNodesWithTag("home_content").fetchSemanticsNodes().isNotEmpty() &&
                    onAllNodesWithTag("loading_rows").fetchSemanticsNodes().isEmpty()
            }
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag("article_picture", useUnmergedTree = true)
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }
            val reads = onAllNodesWithText("News").fetchSemanticsNodes().single()
            val today = onNodeWithTag("home_next").fetchSemanticsNode()
            assertTrue(
                today.boundsInRoot.top < reads.boundsInRoot.top,
                "The day's tasks come before the news",
            )
            capture("home-todays-reads")
            onNodeWithText("All news").performClick()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithText("The reading corner").fetchSemanticsNodes().isNotEmpty() &&
                    onAllNodesWithTag("article_picture", useUnmergedTree = true)
                        .fetchSemanticsNodes()
                        .isNotEmpty()
            }
            capture("news-list-pictures")
        }

}
