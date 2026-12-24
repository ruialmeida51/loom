package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.climb.worthNow
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OwnedCharmDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_place
import com.eyther.lumbridge.games.upstairs.presentation.text.charmTag
import com.eyther.lumbridge.games.upstairs.presentation.text.shortGain
import org.jetbrains.compose.resources.stringResource

/**
 * The charms in the order they work, and the places still free.
 *
 * @param gains what a charm adds to the hand being counted. Those light up.
 */
@Composable
internal fun CharmShelf(
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onOpened: (charm: OwnedCharmDomain) -> Unit,
    modifier: Modifier = Modifier,
    gains: Map<CharmDomain, GainDomain> = emptyMap(),
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (owned in climb.charms) {
            val gain = gains[owned.charm] ?: climb.worthNow(owned)
            CharmTile(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                charm = owned.charm,
                tag = gain?.let { shortGain(it) } ?: charmTag(owned.charm),
                lit = owned.charm in gains,
                asleep = owned.charm in climb.napping,
                sprites = sprites,
                onClick = { onOpened(owned) },
            )
        }
        repeat((climb.places - climb.charms.size).coerceAtLeast(0)) {
            FreePlace(Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun FreePlace(modifier: Modifier = Modifier) {
    val label = stringResource(Res.string.charm_place)
    Box(
        modifier = modifier
            .heightIn(min = TileHeight)
            .dashedEdge(16.dp)
            .clearAndSetSemantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        LoomIcon(
            modifier = Modifier.size(18.dp),
            glyph = Glyph.PLUS,
            tint = Color(0xFF5F8F93),
            decorative = true,
        )
    }
}
