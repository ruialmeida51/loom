package com.eyther.lumbridge.app.testutil

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag

/** Pictures are decoded in the background, which `waitForIdle` does not wait for. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.awaitArticlePictures() {
    waitUntil(timeoutMillis = 5_000) {
        onAllNodesWithTag("article_picture_loading", useUnmergedTree = true)
            .fetchSemanticsNodes()
            .isEmpty()
    }
    waitForIdle()
}
