package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.LocalStairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.StairsStage
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance

private const val LARGEST_LETTERS = 1.3f
private val LowestTall = 620.dp
private val LowestWide = 344.dp
private val WidestBoard = 480.dp

/** One stair being played: what it asks for, the charms, and the hand. */
@Composable
internal fun PlayingPage(
    climb: ClimbDomain,
    bySuit: Boolean,
    picked: Set<Int>,
    glance: HandGlanceDomain?,
    suggested: Set<Int>,
    counting: CountingGlance?,
    hints: Set<StairsHintDomain>,
    sprites: PixelSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
) {
    val letters = rememberBoardLetters(MaterialTheme.typography.headlineMedium)
    val stage = remember(sprites, letters) { StairsStage(sprites = sprites, letters = letters) }
    StageEffects(stage = stage, climb = climb, counting = counting)
    val upper: @Composable (modifier: Modifier) -> Unit = { modifier ->
        StairPart(
            modifier = modifier,
            climb = climb,
            counting = counting,
            sprites = sprites,
            actions = actions,
            onOpened = onOpened,
        )
    }
    val lower: @Composable (modifier: Modifier) -> Unit = { modifier ->
        HandPart(
            modifier = modifier,
            climb = climb,
            bySuit = bySuit,
            picked = picked,
            glance = glance,
            suggested = suggested,
            counting = counting,
            hints = hints,
            sprites = sprites,
            actions = actions,
            onOpened = onOpened,
        )
    }
    // Turning the phone only moves them, so nobody comes in or lands a second time.
    val movedUpper = rememberMoved(upper)
    val movedLower = rememberMoved(lower)
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale.coerceAtMost(LARGEST_LETTERS),
        ),
        LocalStairsStage provides stage,
    ) {
        // It draws behind the bars of the phone too, so that a place is the same for everybody.
        Box(
            Modifier
                .fillMaxSize()
                .swirlingWall(heat = { stage.heat })
                .graphicsLayer {
                    translationX = stage.shift.x
                    translationY = stage.shift.y
                }
                .onGloballyPositioned { page ->
                    stage.onPagePlaced(page = page, density = density.density)
                },
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .testTag("stairs_playing"),
                contentAlignment = Alignment.TopCenter,
            ) {
                val wide = maxWidth > maxHeight
                val height = maxOf(maxHeight, if (wide) LowestWide else LowestTall)
                Box(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    if (wide) {
                        Row(
                            modifier = Modifier.height(height).padding(LoomSpacing.small),
                            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
                        ) {
                            movedUpper(Modifier.weight(0.8f).fillMaxHeight())
                            movedLower(Modifier.weight(1f).fillMaxHeight())
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .height(height)
                                .widthIn(max = WidestBoard)
                                .padding(horizontal = LoomSpacing.medium)
                                .padding(vertical = LoomSpacing.small),
                            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                        ) {
                            movedUpper(Modifier.weight(1f))
                            movedLower(Modifier)
                        }
                    }
                }
            }
            StageLayer(modifier = Modifier.matchParentSize(), stage = stage)
        }
    }
}

@Composable
private fun rememberMoved(
    content: @Composable (modifier: Modifier) -> Unit,
): @Composable (modifier: Modifier) -> Unit {
    val current by rememberUpdatedState(content)
    return remember { movableContentOf { modifier: Modifier -> current(modifier) } }
}
