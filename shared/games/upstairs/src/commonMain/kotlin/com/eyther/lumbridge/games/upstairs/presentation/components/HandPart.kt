package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.canSwap
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HandGlanceDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsHintDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.hint_pick
import com.eyther.lumbridge.games.upstairs.generated.resources.hint_play
import com.eyther.lumbridge.games.upstairs.generated.resources.hint_swap
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import org.jetbrains.compose.resources.stringResource

/** The half of the board that is played on: the hand, or what a played one comes to. */
@Composable
internal fun HandPart(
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
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        // It keeps its place while a hand is counted, so that nothing above it moves.
        val silent = if (counting == null) Modifier else Modifier.clearAndSetSemantics { }
        val hidden = if (counting == null) Modifier else Modifier.alpha(0f)
        val played = counting?.counted?.cards.orEmpty().map { it.id }.toSet()
        Column(
            modifier = Modifier.fillMaxWidth().then(silent),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            HandValue(
                modifier = Modifier.heightIn(min = 92.dp).then(hidden),
                glance = glance,
                hint = hint(climb = climb, glance = glance, hints = hints),
            )
            HeldCards(
                climb = climb,
                bySuit = bySuit,
                picked = picked,
                suggested = suggested,
                played = played,
                sprites = sprites,
                onPicked = actions.onCard,
                onExplained = { onOpened(Opened.Card(it)) },
            )
            PlayButtons(
                modifier = hidden,
                hands = climb.hands,
                swaps = climb.swaps,
                canSwap = climb.canSwap,
                ready = picked.isNotEmpty() && counting == null,
                onPlay = actions.onPlay,
                onSwap = actions.onSwap,
            )
        }
        if (counting != null) {
            CountingBoard(
                modifier = Modifier.matchParentSize(),
                counting = counting,
                sprites = sprites,
                onSkipped = actions.onSkip,
            )
        }
    }
}

// One thing at a time, and only until it has been done once.
@Composable
private fun hint(
    climb: ClimbDomain,
    glance: HandGlanceDomain?,
    hints: Set<StairsHintDomain>,
): String? = when {
    StairsHintDomain.PICK !in hints && glance == null -> stringResource(Res.string.hint_pick)
    StairsHintDomain.PLAY !in hints && glance != null -> stringResource(Res.string.hint_play)
    StairsHintDomain.SWAP !in hints && StairsHintDomain.PLAY in hints && climb.canSwap &&
        glance == null -> stringResource(Res.string.hint_swap)
    else -> null
}
