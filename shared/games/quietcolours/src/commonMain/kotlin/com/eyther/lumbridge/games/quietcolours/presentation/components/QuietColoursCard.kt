package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.extensions.shimmer
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.quietcolours.generated.resources.Res
import com.eyther.lumbridge.games.quietcolours.generated.resources.card_carry_on
import com.eyther.lumbridge.games.quietcolours.generated.resources.card_description
import com.eyther.lumbridge.games.quietcolours.generated.resources.games_quiet_colours
import com.eyther.lumbridge.games.quietcolours.presentation.mapper.getString
import com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts.GalleryScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

private val CoverHeight = 180.dp

/** The way into this game from the Games page, showing the picture to carry on with. */
@Composable
fun QuietColoursCard(viewModel: GalleryScreenViewModelContract, onClick: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val current = state.gallery?.current
    // Nothing started yet looks like an empty page, so a finished pattern stands in for it.
    val cover = if (current?.painted.isNullOrEmpty()) state.sample else current
    LoomCard(
        modifier = Modifier.testTag("open_quiet_colours"),
        onClick = onClick,
        contentPadding = PaddingValues(),
    ) {
        val coverModifier = Modifier.fillMaxWidth().height(CoverHeight)
        if (cover != null) {
            PictureThumbnail(modifier = coverModifier, painting = cover)
        } else {
            Box(coverModifier.shimmer(shouldShimmer = true, shape = RectangleShape))
        }
        Column(Modifier.padding(LoomSpacing.content)) {
            Text(
                text = stringResource(Res.string.games_quiet_colours),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = if (current == null || current.painted.isEmpty()) {
                    stringResource(Res.string.card_description)
                } else {
                    stringResource(
                        Res.string.card_carry_on,
                        current.picture.title.getString(),
                        current.percent,
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
