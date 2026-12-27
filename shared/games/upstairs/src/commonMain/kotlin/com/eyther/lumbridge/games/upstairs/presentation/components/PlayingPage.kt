package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import kotlin.math.sin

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
    val shake = remember { Animatable(0f) }
    val part = counting?.counted?.score?.partOf(climb.here.target) ?: 0f
    val totalled = counting?.isTotalled == true
    LaunchedEffect(totalled) {
        if (totalled) {
            shake.snapTo(1f)
            shake.animateTo(targetValue = 0f, animationSpec = tween(durationMillis = 450))
        }
    }
    val upper: @Composable (modifier: Modifier) -> Unit = { modifier ->
        StairPart(
            modifier = modifier,
            climb = climb,
            counting = counting,
            hurt = if (totalled) part else 0f,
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
            part = part,
            hints = hints,
            sprites = sprites,
            actions = actions,
            onOpened = onOpened,
        )
    }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = density.density,
            fontScale = density.fontScale.coerceAtMost(LARGEST_LETTERS),
        ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .houseWall(sprites)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .graphicsLayer {
                    val strength = 4 + 14 * part.coerceAtMost(1f)
                    translationX = sin(shake.value * 34) * shake.value * strength
                }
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
                        upper(Modifier.weight(0.8f).fillMaxHeight())
                        lower(Modifier.weight(1f).fillMaxHeight())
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
                        upper(Modifier.weight(1f))
                        lower(Modifier)
                    }
                }
            }
        }
    }
}
