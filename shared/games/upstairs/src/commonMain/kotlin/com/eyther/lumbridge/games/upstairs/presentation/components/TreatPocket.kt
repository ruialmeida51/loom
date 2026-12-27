package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.treatPlaces
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_place
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_HEIGHT
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_WIDTH
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

private val PocketWidth = 48.dp

/** Everything in the pockets, and the pockets with nothing in them. */
@Composable
internal fun Pockets(
    climb: ClimbDomain,
    sprites: PixelSheet,
    onOpened: (treat: TreatDomain) -> Unit,
    modifier: Modifier = Modifier,
    across: Int = Int.MAX_VALUE,
) = FlowRow(
    modifier = modifier,
    maxItemsInEachRow = across,
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
) {
    repeat(maxOf(climb.treatPlaces, climb.treats.size)) { place ->
        TreatPocket(
            treat = climb.treats.getOrNull(place),
            sprites = sprites,
            onOpened = onOpened,
        )
    }
}

/** One of the places for a treat. @param treat null when it is empty. */
@Composable
private fun TreatPocket(
    treat: TreatDomain?,
    sprites: PixelSheet,
    onOpened: (treat: TreatDomain) -> Unit,
) {
    val shape = Modifier.width(PocketWidth).aspectRatio(CHARM_WIDTH / CHARM_HEIGHT)
    if (treat == null) {
        val empty = stringResource(Res.string.treat_place)
        Box(shape.dashedEdge(5.dp).semantics { contentDescription = empty })
    } else {
        val name = stringResource(treat.words.name)
        PixelPicture(
            modifier = shape
                .clickable(role = Role.Button) { onOpened(treat) }
                .semantics { contentDescription = name }
                .testTag("stairs_treat_${treat.name.lowercase()}"),
            name = treat.picture,
            sprites = sprites,
        )
    }
}
