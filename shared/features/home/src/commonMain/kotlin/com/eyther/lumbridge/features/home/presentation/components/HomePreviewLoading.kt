package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingLine
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing

// Match the title/action row while keeping the news rail below it.
private val SectionHeaderHeight = 48.dp
private val HeroBarHeight = 18.dp
private const val HERO_BAR_ALPHA = 0.2f
private val HERO_BAR_WIDTHS = listOf(0.3f, 0.7f, 0.5f)

/** Holds the Today card's place in its own colour, so only the words arrive. */
@Composable
internal fun HomeTodayLoading(modifier: Modifier = Modifier) {
    val bar = LoomColors.onHero.copy(alpha = HERO_BAR_ALPHA)
    Surface(
        modifier = modifier.fillMaxWidth().testTag("loading_rows"),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.hero,
    ) {
        Column(
            Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            HERO_BAR_WIDTHS.forEach { width ->
                Box(
                    Modifier
                        .fillMaxWidth(width)
                        .height(HeroBarHeight)
                        .background(color = bar, shape = CircleShape),
                )
            }
        }
    }
}

@Composable
internal fun HomeShoppingLoading() {
    GroupedSurface(modifier = Modifier.testTag("loading_rows")) {
        Column(
            Modifier.padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            repeat(3) { LoadingLine(widthFraction = .6f) }
        }
    }
}

/** Uses the retained section's bounds, including empty cards, without moving the content below. */
@Composable
internal fun HomeRefreshLoading() {
    Column(
        Modifier.fillMaxSize().padding(horizontal = LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Box(
            Modifier.fillMaxWidth().heightIn(min = SectionHeaderHeight),
            contentAlignment = Alignment.CenterStart,
        ) {
            LoadingLine(widthFraction = .4f, style = MaterialTheme.typography.titleLarge)
        }
        Surface(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier.padding(LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                repeat(3) { LoadingLine(widthFraction = .65f) }
            }
        }
    }
}
