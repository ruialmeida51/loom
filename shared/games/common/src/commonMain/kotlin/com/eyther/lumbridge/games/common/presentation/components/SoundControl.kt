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
import com.eyther.lumbridge.games.common.generated.resources.all_sound_off
import com.eyther.lumbridge.games.common.generated.resources.all_sound_on
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSoundSwitch
import org.jetbrains.compose.resources.stringResource

private const val TAG = "game_sound"

/**
 * All that can be heard, off and on. It is the last thing in the top bar of every game, and in the
 * side rail of one that has no top bar when the phone lies on its side.
 */
@Composable
fun SoundControl(modifier: Modifier = Modifier) {
    val switch = LocalGameSoundSwitch.current
    FloatingControl(
        modifier = modifier.testTag(TAG),
        label = soundLabel(on = switch.on),
        onClick = switch.onTurned,
    ) {
        SoundIcon(on = switch.on)
    }
}

/** [SoundControl] for the pages around a game, which have a toolbar. */
@Composable
internal fun SoundAction() {
    val switch = LocalGameSoundSwitch.current
    val label = soundLabel(on = switch.on)
    IconButton(
        modifier = Modifier.testTag(TAG).semantics { contentDescription = label },
        onClick = switch.onTurned,
    ) {
        SoundIcon(on = switch.on)
    }
}

@Composable
private fun soundLabel(on: Boolean): String =
    stringResource(if (on) Res.string.all_sound_off else Res.string.all_sound_on)

@Composable
private fun SoundIcon(on: Boolean) = LoomIcon(
    modifier = Modifier.size(22.dp),
    glyph = if (on) Glyph.SOUND else Glyph.SOUND_OFF,
    decorative = true,
)
