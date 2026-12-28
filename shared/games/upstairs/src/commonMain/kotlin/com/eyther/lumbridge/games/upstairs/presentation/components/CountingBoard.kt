package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.skip
import com.eyther.lumbridge.games.upstairs.generated.resources.total_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.LocalStairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.StagePlace
import com.eyther.lumbridge.games.upstairs.presentation.board.stagePlace
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.hundredths
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingBeat
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import org.jetbrains.compose.resources.stringResource

private const val MOST_CARDS = 5
private const val LARGEST_TOTAL = 60f
private val Gap = 6.dp
private val LargestCard = 66.dp

/** A played hand while it adds up: its cards, points times multiplier, and what it comes to. */
@Composable
internal fun CountingBoard(
    counting: CountingGlance,
    sprites: PixelSheet,
    onSkipped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = counting.step
    val kind = stringResource(counting.counted.hand.kind.nameText)
    val skip = stringResource(Res.string.skip)
    val stage = LocalStairsStage.current
    Box(modifier) {
        Box(
            Modifier
                .matchParentSize()
                .testTag("stairs_counting")
                .clickable(interactionSource = null, indication = null, onClick = onSkipped)
                .semantics { contentDescription = skip },
        )
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            PlayedCards(counting = counting, sprites = sprites)
            if (step != null) KindName(text = kind)
            Box(
                modifier = Modifier
                    .heightIn(min = 72.dp)
                    .stagePlace(stage = stage, place = StagePlace.Values),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    counting.beat > CountingBeat.TOTALLED -> Unit
                    counting.isTotalled -> Total(score = counting.counted.score, kind = kind)
                    step != null -> ValueBoxes(
                        heat = { stage?.heat ?: 0f },
                        isHeld = counting.beat == CountingBeat.HELD,
                        points = bigNumber(step.points),
                        multiplier = hundredths(step.multiplier),
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayedCards(counting: CountingGlance, sprites: PixelSheet) {
    val now = when (val source = counting.step?.source) {
        is CountSourceDomain.Card -> source.id
        is CountSourceDomain.Charm -> source.card
        else -> null
    }
    val counted = counting.counted.hand.counted.map { it.id }
    val isCounting = counting.beat == CountingBeat.COUNTING
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val width = ((maxWidth - Gap * (MOST_CARDS - 1)) / MOST_CARDS).coerceAtMost(LargestCard)
        Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
            counting.counted.cards.forEachIndexed { index, card ->
                TableCard(
                    card = card,
                    width = width,
                    landed = index < counting.landed,
                    lit = isCounting && card.id == now,
                    ignored = counting.beat > CountingBeat.LANDING && card.id !in counted,
                    gone = counting.beat == CountingBeat.HIT,
                    sprites = sprites,
                )
            }
        }
    }
}

// What kind of hand it is, stamped on the table.
@Composable
private fun KindName(text: String) {
    val size = remember { Animatable(2.2f) }
    LaunchedEffect(Unit) { size.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 900f)) }
    OutlinedText(
        modifier = Modifier.graphicsLayer {
            scaleX = size.value
            scaleY = size.value
            rotationZ = -1.5f
        },
        text = text,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        colour = Gold,
    )
}

@Composable
private fun Total(score: WholeNumber, kind: String) {
    val scale = remember { Animatable(2.4f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 520f))
    }
    val spoken = stringResource(Res.string.total_spoken, bigNumber(score), kind)
    OutlinedText(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .testTag("stairs_total")
            .clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Assertive
            },
        text = bigNumber(score),
        style = MaterialTheme.typography.displayMedium.copy(
            fontSize = LARGEST_TOTAL.dp.asLetters(),
            lineHeight = (LARGEST_TOTAL * 1.1f).dp.asLetters(),
            fontWeight = FontWeight.Bold,
        ),
        colour = Gold,
    )
}

// What the hand would come to if it ended here.
internal fun CountStepDomain?.worth(): WholeNumber =
    if (this == null) WholeNumber.Zero else points * multiplier / WHOLE
