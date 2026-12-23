package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.presentation.board.Night
import com.eyther.lumbridge.games.upstairs.presentation.board.RoomDrawing
import com.eyther.lumbridge.games.upstairs.presentation.text.text

internal val PageWidth = 480.dp
private val WallArea = PlayArea(top = 0f, bottom = 844f)
private const val VEIL = 0.86f

/**
 * A page inside the house, with the wall of its [floor] behind it.
 *
 * @param actions stay at the bottom while a long page scrolls.
 */
@Composable
internal fun HousePage(
    floor: Int,
    sprites: SpriteSheet,
    title: String,
    text: String?,
    modifier: Modifier = Modifier,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val room = remember(floor, sprites) { RoomDrawing(floor = floor, sprites = sprites) }
    Box(modifier = Modifier.fillMaxSize().background(Night), contentAlignment = Alignment.Center) {
        BoardPicture(modifier = Modifier.fillMaxSize(), playArea = WallArea) { area ->
            with(room) { draw(area) }
            drawRect(
                color = Night,
                topLeft = area.topLeft,
                size = area.size,
                alpha = VEIL,
            )
        }
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = PageWidth)
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            Column(
                modifier = modifier
                    .weight(weight = 1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                Text(
                    modifier = Modifier.fillMaxWidth().semantics { heading() },
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (text != null) {
                    Text(
                        modifier = Modifier.fillMaxWidth(),
                        text = text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                content()
            }
            actions?.invoke(this)
        }
    }
}
