package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.handInOrder
import com.eyther.lumbridge.games.upstairs.domain.climb.isHidden
import com.eyther.lumbridge.games.upstairs.domain.climb.isIgnored
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.card_ignored
import com.eyther.lumbridge.games.upstairs.generated.resources.hidden_card
import com.eyther.lumbridge.games.upstairs.generated.resources.what_is_it
import com.eyther.lumbridge.games.upstairs.presentation.board.FanPlace
import com.eyther.lumbridge.games.upstairs.presentation.board.HandFan
import com.eyther.lumbridge.games.upstairs.presentation.board.LIFT
import com.eyther.lumbridge.games.upstairs.presentation.board.LocalStairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.StagePlace
import com.eyther.lumbridge.games.upstairs.presentation.board.stagePlace
import com.eyther.lumbridge.games.upstairs.presentation.text.cardName
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val DEAL_FROM = 220f
private const val BETWEEN_CARDS = 45L
private const val ASIDE = 96f
private const val DIM = 0.5f
private val SmallestCard = 64.dp
private val LargestCard = 78.dp

/**
 * The hand. A tap picks a card up or puts it down, and holding one tells what it is.
 *
 * @param suggested cards that go well together, for somebody's first hand.
 * @param played the ones that are on the table by now. The rest makes room for them.
 */
@Composable
internal fun HeldCards(
    climb: ClimbDomain,
    bySuit: Boolean,
    picked: Set<Int>,
    suggested: Set<Int>,
    sprites: PixelSheet,
    onPicked: (id: Int) -> Unit,
    onExplained: (card: CardDomain) -> Unit,
    modifier: Modifier = Modifier,
    played: Set<Int> = emptySet(),
) {
    val cards = remember(climb, bySuit, played) {
        climb.handInOrder(bySuit).filter { it.id !in played }
    }
    val aside by animateFloatAsState(if (played.isEmpty()) 0f else 1f)
    BoxWithConstraints(modifier.fillMaxWidth().testTag("stairs_hand")) {
        val width = (maxWidth / 5.2f).coerceIn(SmallestCard, LargestCard)
        val fan = rememberFan(count = cards.size, width = maxWidth, cardWidth = width)
        // As high as with every card in it, so that nothing above it moves when some are played.
        val whole = rememberFan(count = climb.hand.size, width = maxWidth, cardWidth = width)
        Box(
            Modifier
                .fillMaxWidth()
                .height(whole.height.dp)
                .graphicsLayer {
                    translationY = aside * ASIDE * density
                    alpha = 1 - aside * DIM
                },
        ) {
            cards.forEachIndexed { index, card ->
                key(card.id) {
                    HeldCard(
                        card = card,
                        index = index,
                        place = fan.places[index],
                        width = width,
                        picked = card.id in picked,
                        suggested = card.id in suggested && picked.isEmpty(),
                        hidden = climb.isHidden(card),
                        ignored = climb.isIgnored(card),
                        sprites = sprites,
                        onPicked = { onPicked(card.id) },
                        onExplained = { onExplained(card) },
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberFan(count: Int, width: Dp, cardWidth: Dp): HandFan =
    remember(count, width, cardWidth) {
        HandFan(
            count = count,
            width = width.value,
            cardWidth = cardWidth.value,
            cardHeight = cardHeight(cardWidth).value,
        )
    }

@Composable
private fun HeldCard(
    card: CardDomain,
    index: Int,
    place: FanPlace,
    width: Dp,
    picked: Boolean,
    suggested: Boolean,
    hidden: Boolean,
    ignored: Boolean,
    sprites: PixelSheet,
    onPicked: () -> Unit,
    onExplained: () -> Unit,
) {
    var dealt by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * BETWEEN_CARDS)
        dealt = true
    }
    val across by animateFloatAsState(if (dealt) place.x else place.x + DEAL_FROM / 2)
    val down by animateFloatAsState(
        targetValue = when {
            !dealt -> place.y + DEAL_FROM
            picked -> place.y - LIFT
            else -> place.y
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
    )
    val name = when {
        hidden -> stringResource(Res.string.hidden_card)
        ignored -> stringResource(Res.string.card_ignored, cardName(card))
        else -> cardName(card)
    }
    CardFace(
        modifier = Modifier
            .offset { IntOffset(x = across.dp.roundToPx(), y = down.dp.roundToPx()) }
            .stagePlace(stage = LocalStairsStage.current, place = StagePlace.Card(card.id))
            .graphicsLayer { rotationZ = place.turn }
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onLongClickLabel = stringResource(Res.string.what_is_it),
                onLongClick = onExplained,
                onClick = onPicked,
            )
            .semantics {
                contentDescription = name
                selected = picked
            }
            .testTag("stairs_card_${card.id}"),
        card = card,
        width = width,
        sprites = sprites,
        hidden = hidden,
        ignored = ignored,
        marked = suggested || picked,
    )
}
