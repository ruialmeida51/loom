package com.eyther.lumbridge.games.common.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.games.common.generated.resources.Res
import com.eyther.lumbridge.games.common.generated.resources.sound_settings
import com.eyther.lumbridge.games.common.presentation.sound.LocalSoundSettings
import org.jetbrains.compose.resources.stringResource

private const val TAG = "game_sound"

/** Opens the volumes. It is the last thing in the top bar of every game. */
@Composable
fun SoundControl(modifier: Modifier = Modifier) {
    val settings = LocalSoundSettings.current
    FloatingControl(
        modifier = modifier.testTag(TAG),
        label = stringResource(Res.string.sound_settings),
        onClick = settings.onOpened,
    ) {
        SoundIcon(on = settings.heard)
    }
}

/** [SoundControl] for the pages around a game, which have a toolbar. */
@Composable
internal fun SoundAction() {
    val settings = LocalSoundSettings.current
    val label = stringResource(Res.string.sound_settings)
    IconButton(
        modifier = Modifier.testTag(TAG).semantics { contentDescription = label },
        onClick = settings.onOpened,
    ) {
        SoundIcon(on = settings.heard)
    }
}

@Composable
private fun SoundIcon(on: Boolean) = LoomIcon(
    modifier = Modifier.size(22.dp),
    glyph = if (on) Glyph.SOUND else Glyph.SOUND_OFF,
    decorative = true,
)
