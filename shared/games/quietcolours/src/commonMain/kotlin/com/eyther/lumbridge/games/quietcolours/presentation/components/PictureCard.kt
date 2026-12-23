package com.eyther.lumbridge.games.quietcolours.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.quietcolours.domain.model.PaintingDomain
import com.eyther.lumbridge.games.quietcolours.domain.model.PictureDomain
import com.eyther.lumbridge.games.quietcolours.presentation.mapper.progressText

/** A picture to pick, showing how far it is. */
@Composable
internal fun PictureCard(painting: PaintingDomain, title: String, onClick: () -> Unit) {
    LoomCard(
        modifier = Modifier.testTag("picture_${painting.picture.id}"),
        onClick = onClick,
        contentPadding = PaddingValues(),
    ) {
        PictureThumbnail(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(PictureDomain.WIDTH / PictureDomain.HEIGHT.toFloat()),
            painting = painting,
        )
        Column(
            Modifier.padding(
                start = LoomSpacing.medium,
                end = LoomSpacing.medium,
                bottom = LoomSpacing.medium,
            ),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = painting.progressText(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
