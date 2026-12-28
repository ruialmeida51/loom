package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.presentation.board.LocalStairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.StagePlace
import com.eyther.lumbridge.games.upstairs.presentation.board.stagePlace
import com.eyther.lumbridge.games.upstairs.presentation.text.lines
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val FALLS = 1.4f
private const val LANDS_AFTER = 240L
private const val SAYS_FOR = 2_000L
private const val TILT = 11f
private val GuardMargin = 52.dp

/** Whoever guards the stair being played: they drop in, take what they are dealt, and talk. */
@Composable
internal fun StairGuard(
    climb: ClimbDomain,
    counting: CountingGlance?,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
) {
    val stage = LocalStairsStage.current
    val sounds = LocalGameSounds.current
    val stair = climb.here
    val lines = stair.lines
    val isHit = counting?.beat == CountingBeat.HIT
    val drop = remember(stair.number) { Animatable(1f) }
    val squeeze = remember { Animatable(0f) }
    val white = remember { Animatable(0f) }
    // They get over a hit in their own time, even if the hand is put away at once.
    val scope = rememberCoroutineScope()
    var said by remember { mutableStateOf<StringResource?>(null) }
    var isGone by remember(stair.number) { mutableStateOf(false) }
    LaunchedEffect(stair.number) {
        launch { drop.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 180f)) }
        delay(LANDS_AFTER)
        sounds.play(GameSoundDomain.THUMP)
        stage?.shake(strength = 7f)
        stage?.areaOf(StagePlace.Guard)?.let { stage.dust(at = it.bottomCenter, count = 14) }
        said = lines.hello
    }
    // Apart from the hit, which ends when the hand is put away, so that a line always goes.
    LaunchedEffect(said) {
        delay(SAYS_FOR)
        said = null
    }
    LaunchedEffect(isHit) {
        if (counting == null || !isHit) return@LaunchedEffect
        val share = counting.shareOfRest(climb)
        val isBeaten = counting.isBeaten
        said = if (isBeaten) lines.bye else lines.hurt
        scope.launch {
            white.snapTo(1f)
            white.animateTo(targetValue = 0f, animationSpec = tween(durationMillis = 160))
        }
        scope.launch {
            squeeze.snapTo(0.4f + 0.6f * share.coerceAtMost(1f))
            squeeze.animateTo(0f, spring(dampingRatio = 0.3f, stiffness = 320f))
        }
        if (isBeaten) {
            delay(SHATTERS_AFTER)
            isGone = true
        }
    }
    Box(modifier) {
        GuardPicture(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = GuardMargin)
                .stagePlace(stage = stage, place = StagePlace.Guard)
                .graphicsLayer {
                    alpha = if (isGone) 0f else 1f
                    translationY = -drop.value * size.height * FALLS
                    rotationZ = squeeze.value * TILT
                    scaleX = 1 + squeeze.value * 0.35f
                    scaleY = 1 - squeeze.value * 0.35f
                    transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
                },
            stair = stair,
            sprites = sprites,
            white = { white.value },
        )
        said?.let { line ->
            SpeechBubble(
                modifier = Modifier.align(Alignment.TopCenter),
                text = stringResource(line),
            )
        }
    }
}
