package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.SoundControl
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.fittingSize
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.leave
import org.jetbrains.compose.resources.stringResource

/** The way out, the stair, who guards it, and the purse. */
@Composable
internal fun ClimbHeader(
    title: String,
    text: String,
    buttons: Int,
    sprites: SpriteSheet,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FloatingControl(
            modifier = Modifier.testTag("stairs_leave"),
            label = stringResource(Res.string.leave),
            onClick = onLeave,
        ) {
            LoomIcon(
                modifier = Modifier.size(22.dp),
                glyph = Glyph.CHEVRON_LEFT,
                decorative = true,
            )
        }
        Column(Modifier.weight(1f).semantics(mergeDescendants = true) { heading() }) {
            val titleStyle = MaterialTheme.typography.titleLarge
            Text(
                text = title,
                style = titleStyle,
                autoSize = titleStyle.fittingSize(),
                maxLines = 1,
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Purse(buttons = buttons, sprites = sprites)
        SoundControl()
    }
}
