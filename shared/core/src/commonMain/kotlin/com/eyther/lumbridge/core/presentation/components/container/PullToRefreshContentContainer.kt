package com.eyther.lumbridge.core.presentation.components.container

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LocalFloatingGlass
import com.eyther.lumbridge.core.presentation.components.RefreshSkeletonContent
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

/**
 * Plannot's refresh container adapted to host-owned toolbars/insets. The child owns scrolling and
 * content padding. Explicit refresh briefly covers the existing composition with skeletons; drafts,
 * scroll anchors and focused composers remain alive underneath. [floatingActionButton] is frosted
 * glass over the content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PullToRefreshContentContainer(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    coverContentOnRefresh: Boolean = true,
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: (@Composable () -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val refreshState = rememberPullToRefreshState()
    val glass = remember { HazeState() }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = snackbarHost,
        floatingActionButton = {
            floatingActionButton?.let { button ->
                CompositionLocalProvider(LocalFloatingGlass provides glass, content = button)
            }
        },
    ) {
        PullToRefreshBox(
            // Only what a floating button covers is drawn a second time to blur it.
            modifier = Modifier
                .fillMaxSize()
                .then(if (floatingActionButton != null) Modifier.hazeSource(glass) else Modifier)
                .testTag("pull_to_refresh"),
            state = refreshState,
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            indicator = {
                Indicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    state = refreshState,
                    isRefreshing = isRefreshing,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            },
            content = {
                RefreshSkeletonContent(
                    modifier = Modifier.fillMaxSize(),
                    isRefreshing = isRefreshing && coverContentOnRefresh,
                ) {
                    content()
                }
            },
        )
    }
}
