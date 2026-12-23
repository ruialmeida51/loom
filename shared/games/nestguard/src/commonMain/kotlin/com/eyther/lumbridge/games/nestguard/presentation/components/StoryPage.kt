package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardMargins
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.effects.rememberBoardLetters
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.line_of
import com.eyther.lumbridge.games.nestguard.generated.resources.skip
import com.eyther.lumbridge.games.nestguard.generated.resources.tap_to_go_on
import com.eyther.lumbridge.games.nestguard.presentation.board.StoryDrawing
import com.eyther.lumbridge.games.nestguard.presentation.text.StoryLine
import com.eyther.lumbridge.games.nestguard.presentation.text.lines
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.text.text
import org.jetbrains.compose.resources.stringResource

private const val HOP_MILLIS = 700
private val StoryArea = PlayArea(top = 250f, bottom = 560f)
private val WordsHeight = 196.dp

/** A scene of the story. A tap anywhere on the words goes on. */
@Composable
internal fun StoryPage(
    scene: StorySceneDomain,
    progress: NestProgressDomain,
    line: Int,
    sprites: SpriteSheet,
    onTapped: (lines: Int) -> Unit,
    onSkipped: () -> Unit,
) {
    val lines = scene.lines
    val letters = rememberBoardLetters()
    val drawing = remember(progress, sprites, letters, line) {
        StoryDrawing(progress = progress, sprites = sprites, letters = letters, line = line)
    }
    val hop = remember(scene, line) { Animatable(0f) }
    LaunchedEffect(hop) {
        hop.animateTo(targetValue = 1f, animationSpec = tween(HOP_MILLIS, easing = LinearEasing))
    }
    Box(Modifier.fillMaxSize()) {
        BoardPicture(
            modifier = Modifier.fillMaxSize(),
            playArea = StoryArea,
            margins = BoardMargins(below = WordsHeight),
        ) { area ->
            with(drawing) { draw(area = area, started = hop.value) }
        }
        LoomSecondaryButton(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(LoomSpacing.medium)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = CircleShape,
                )
                .testTag("nest_skip"),
            text = stringResource(Res.string.skip),
            onClick = onSkipped,
            compact = true,
        )
        StoryWords(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(LoomSpacing.content),
            line = lines[line.coerceAtMost(lines.lastIndex)],
            count = stringResource(Res.string.line_of, line + 1, lines.size),
            onClick = { onTapped(lines.size) },
        )
    }
}

@Composable
private fun StoryWords(
    line: StoryLine,
    count: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val speaker = line.hero?.nameText ?: line.boss?.nameText
    LoomCard(
        modifier = modifier.testTag("nest_story"),
        onClick = onClick,
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(20.dp),
    ) {
        if (speaker != null) {
            Text(
                text = stringResource(speaker),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(line.text),
            style = MaterialTheme.typography.titleLarge,
            minLines = 3,
        )
        Row {
            QuietText(modifier = Modifier.weight(1f), text = count)
            QuietText(text = stringResource(Res.string.tap_to_go_on))
        }
    }
}

@Composable
private fun QuietText(text: String, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
