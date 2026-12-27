package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountSourceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CountStepDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WHOLE
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.fairness
import com.eyther.lumbridge.games.upstairs.generated.resources.said
import com.eyther.lumbridge.games.upstairs.generated.resources.skip
import com.eyther.lumbridge.games.upstairs.generated.resources.total_spoken
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.colour
import com.eyther.lumbridge.games.upstairs.presentation.text.hundredths
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.shortGain
import com.eyther.lumbridge.games.upstairs.presentation.text.wholeGain
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import org.jetbrains.compose.resources.stringResource

private const val MOST_CARDS = 5
private val Gap = 6.dp
private val LargestCard = 72.dp

/** A played hand while it adds up: its cards, points times multiplier, and what it comes to. */
@Composable
internal fun CountingBoard(
    counting: CountingGlance,
    part: Float,
    target: WholeNumber,
    sprites: PixelSheet,
    onSkipped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = counting.step
    val source = step?.source
    val kind = stringResource(counting.counted.hand.kind.nameText)
    val skip = stringResource(Res.string.skip)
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
            verticalArrangement = Arrangement.spacedBy(
                space = LoomSpacing.small,
                alignment = Alignment.CenterVertically,
            ),
        ) {
            PlayedCards(counting = counting, sprites = sprites)
            ValueBoxes(
                strength = if (counting.isTotalled) part.coerceAtMost(1f) else step.partOf(target),
                points = step?.let { bigNumber(it.points) } ?: "0",
                multiplier = step?.let { hundredths(it.multiplier) } ?: "0",
            )
            if (counting.isTotalled) {
                Total(score = counting.counted.score, kind = kind, part = part)
            } else {
                val said = when (source) {
                    is CountSourceDomain.Charm -> stringResource(source.charm.words.name)
                    is CountSourceDomain.Fairness -> stringResource(Res.string.fairness)
                    is CountSourceDomain.Rule -> stringResource(source.rule.words.name)
                    else -> kind
                }
                Said(
                    text = if (step == null || step.gain == GainDomain()) {
                        said
                    } else {
                        stringResource(Res.string.said, said, wholeGain(step.gain))
                    },
                    colour = step?.gain?.colour ?: Color.White,
                )
            }
        }
    }
}

@Composable
private fun PlayedCards(counting: CountingGlance, sprites: PixelSheet) {
    val gains = counting.gains
    val source = counting.step?.source
    val now = when (source) {
        is CountSourceDomain.Card -> source.id
        is CountSourceDomain.Charm -> source.card
        else -> null
    }
    val counted = counting.counted.hand.counted.map { it.id }
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val width = ((maxWidth - Gap * (MOST_CARDS - 1)) / MOST_CARDS).coerceAtMost(LargestCard)
        Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
            for (card in counting.counted.cards) {
                PlayedCard(
                    card = card,
                    width = width,
                    gain = gains[card.id],
                    lit = card.id == now,
                    counts = card.id in counted,
                    sprites = sprites,
                )
            }
        }
    }
}

@Composable
private fun PlayedCard(
    card: CardDomain,
    width: Dp,
    gain: GainDomain?,
    lit: Boolean,
    counts: Boolean,
    sprites: PixelSheet,
) {
    val jump by animateFloatAsState(
        targetValue = if (lit) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 1_100f),
    )
    Column(
        modifier = Modifier.offset { IntOffset(x = 0, y = (-7 * jump).dp.roundToPx()) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            modifier = Modifier.graphicsLayer {
                scaleX = 1f + jump * 0.35f
                scaleY = 1f + jump * 0.35f
                alpha = 0.75f + jump * 0.25f
            },
            text = gain?.let { shortGain(it) }.orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = gain?.colour ?: Color.White,
            maxLines = 1,
        )
        CardFace(
            card = card,
            width = width,
            sprites = sprites,
            ignored = !counts,
            marked = lit,
        )
    }
}

// The more of the stair it is, the larger it gets.
@Composable
private fun Total(score: WholeNumber, kind: String, part: Float) {
    val size = 40f + 24 * part.coerceAtMost(1f)
    val scale = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.38f, stiffness = 520f),
        )
    }
    val spoken = stringResource(Res.string.total_spoken, bigNumber(score), kind)
    Text(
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
            fontSize = size.dp.asLetters(),
            lineHeight = (size * 1.05f).dp.asLetters(),
            fontWeight = FontWeight.Bold,
        ),
        color = Gold,
        maxLines = 1,
    )
}

@Composable
private fun Said(text: String, colour: Color) = Text(
    modifier = Modifier.heightIn(min = 44.dp).padding(horizontal = LoomSpacing.small),
    text = text,
    style = MaterialTheme.typography.titleMedium,
    color = colour,
    textAlign = TextAlign.Center,
    maxLines = 2,
)

// The last thing that happened on each card.
private val CountingGlance.gains: Map<Int, GainDomain>
    get() = counted.steps.take(shown).mapNotNull { step ->
        when (val source = step.source) {
            is CountSourceDomain.Card -> source.id to step.gain
            is CountSourceDomain.Charm -> source.card?.let { it to step.gain }
            else -> null
        }
    }.toMap()

// How much of the stair the hand would take if it ended here.
private fun CountStepDomain?.partOf(target: WholeNumber): Float =
    if (this == null) 0f else (points * multiplier / WHOLE).partOf(target).coerceIn(0f, 1f)
