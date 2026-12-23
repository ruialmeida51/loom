package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.drawing.HouseScene
import com.eyther.lumbridge.core.presentation.components.drawing.HouseSky
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.house_switch
import org.jetbrains.compose.resources.stringResource

private val SceneHeight = 176.dp
private const val DARK_LUMINANCE = 0.5f

/** The house under a warm sky, reaching the edges of the screen, with its name on top. */
@Composable
internal fun HouseHeader(name: String, onSwitch: () -> Unit, modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < DARK_LUMINANCE
    val sky = if (isDark) HouseSky.NIGHT else HouseSky.DUSK
    val switchLabel = stringResource(Res.string.house_switch, name)
    Box(modifier = modifier.fillMaxWidth()) {
        HouseScene(modifier = Modifier.matchParentSize(), sky = sky, centered = true)
        Box(modifier = Modifier.statusBarsPadding().height(SceneHeight)) {
            Row(
                modifier = Modifier
                    .padding(horizontal = LoomSpacing.small, vertical = LoomSpacing.small)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(role = Role.Button, onClick = onSwitch)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = LoomSpacing.small)
                    .testTag("house_switch")
                    .semantics { contentDescription = switchLabel },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                Text(
                    modifier = Modifier.weight(1f, fill = false),
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = sky.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LoomIcon(
                    modifier = Modifier.size(20.dp),
                    glyph = Glyph.CHEVRON_DOWN,
                    tint = sky.ink,
                    decorative = true,
                )
            }
        }
    }
}
