package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.text.storyText
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun KeepsakeRow(
    keepsake: KeepsakeDomain,
    sprites: PixelSheet,
    title: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PixelPicture(modifier = Modifier.size(52.dp), name = keepsake.sprite, sprites = sprites)
        Column(Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = stringResource(keepsake.storyText),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
