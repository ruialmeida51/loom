package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.climb.worthNow
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_place
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_HEIGHT
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_WIDTH
import com.eyther.lumbridge.games.upstairs.presentation.board.LocalStairsStage
import com.eyther.lumbridge.games.upstairs.presentation.board.StagePlace
import com.eyther.lumbridge.games.upstairs.presentation.board.stagePlace
import com.eyther.lumbridge.games.upstairs.presentation.text.charmTag
import com.eyther.lumbridge.games.upstairs.presentation.text.shortGain
import org.jetbrains.compose.resources.stringResource

private const val FEWEST_ACROSS = 5

/**
 * The charms in the order they work, and the places still free. One can be dragged along to
 * another place.
 *
 * @param gains what a charm adds to the hand being counted. Those light up.
 */
@Composable
internal fun CharmShelf(
    climb: ClimbDomain,
    sprites: PixelSheet,
    onOpened: (charm: OwnedCharmDomain) -> Unit,
    modifier: Modifier = Modifier,
    gains: Map<CharmDomain, GainDomain> = emptyMap(),
    onMoved: ((charm: CharmDomain, places: Int) -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            space = 6.dp,
            alignment = Alignment.CenterHorizontally,
        ),
    ) {
        for (owned in climb.charms) {
            key(owned.charm) {
                val gain = gains[owned.charm] ?: climb.worthNow(owned)
                CharmTile(
                    modifier = Modifier
                        .weight(weight = 1f, fill = false)
                        .stagePlace(
                            stage = LocalStairsStage.current,
                            place = StagePlace.Charm(owned.charm),
                        )
                        .draggedAlong { places -> onMoved?.invoke(owned.charm, places) },
                    owned = owned,
                    tag = gain?.let { shortGain(it) } ?: charmTag(owned.charm),
                    lit = owned.charm in gains,
                    asleep = owned.isFaded || owned.charm in climb.napping,
                    sprites = sprites,
                    onClick = { onOpened(owned) },
                )
            }
        }
        repeat((maxOf(climb.places, FEWEST_ACROSS) - climb.charms.size).coerceAtLeast(0)) {
            FreePlace(Modifier.weight(weight = 1f, fill = false))
        }
    }
}

@Composable
private fun FreePlace(modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.charm_place)
    Box(
        modifier = modifier
            .widthIn(max = WidestTile)
            .fillMaxWidth()
            .aspectRatio(CHARM_WIDTH / CHARM_HEIGHT)
            .dashedEdge(6.dp)
            .clearAndSetSemantics { contentDescription = label },
    )
}
