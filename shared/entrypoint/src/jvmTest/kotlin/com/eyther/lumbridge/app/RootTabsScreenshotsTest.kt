package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import java.io.File
import kotlin.test.Test
import org.jetbrains.skia.EncodedImageFormat

/** Comparable five-tab evidence uses one viewport and captures the real shared navigation flow. */
@OptIn(ExperimentalTestApi::class)
class RootTabsScreenshotsTest {
    @Test
    fun captureCompactBalancesWithLargerText() =
        runSkikoComposeUiTest(size = Size(360f, 780f), density = Density(1f, 1.3f)) {
            ThemePreferences.set("DARK")
            setContent { LoomDemoApp() }
            awaitLoadedDestination("home_content")
            onNodeWithTag("navigation_money").performClick()
            awaitLoadedDestination("expenses_content")
            onNodeWithTag("expenses_content").performScrollToNode(hasTestTag("see_balances"))
            onNodeWithTag("see_balances").performClick()
            awaitLoadedDestination("balances_content")
            val folder =
                File(System.getProperty("loom.screenshots.dir", "build/screenshots")).apply {
                    mkdirs()
                }
            val bytes =
                onRoot().captureToImage().asSkiaBitmap().let {
                    org.jetbrains.skia.Image.makeFromBitmap(it)
                        .encodeToData(EncodedImageFormat.PNG)!!
                        .bytes
                }
            File(folder, "balances-compact-dark-large-text.png").writeBytes(bytes)
        }

    @Test
    fun captureFiveTabsAtTheSameViewport() =
        runSkikoComposeUiTest(size = Size(440f, 800f)) {
            ThemePreferences.set("DARK")
            setContent { LoomDemoApp() }
            awaitLoadedDestination("home_content")
            val targets =
                listOf(
                    "home" to "home_content",
                    "shopping" to "shopping_content",
                    "money" to "expenses_content",
                    "plan" to "tasks_content",
                    "house" to "household_details_content",
                )
            val directory =
                File(
                        System.getProperty("loom.screenshots.dir", "build/screenshots"),
                        "household-management",
                    )
                    .apply { mkdirs() }
            targets.forEach { (tab, content) ->
                onNodeWithTag("navigation_$tab").performClick()
                awaitLoadedDestination(content)
                val bytes =
                    onRoot().captureToImage().asSkiaBitmap().let {
                        org.jetbrains.skia.Image.makeFromBitmap(it)
                            .encodeToData(EncodedImageFormat.PNG)!!
                            .bytes
                    }
                File(directory, "root-$tab.png").writeBytes(bytes)
            }
        }
}
