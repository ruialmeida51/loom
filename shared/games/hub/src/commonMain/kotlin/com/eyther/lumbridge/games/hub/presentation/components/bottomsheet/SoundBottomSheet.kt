package com.eyther.lumbridge.games.hub.presentation.components.bottomsheet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.domain.sound.GameMusicDomain
import com.eyther.lumbridge.games.common.domain.sound.GameVolumesDomain
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.effects_volume
import com.eyther.lumbridge.games.hub.generated.resources.music_by
import com.eyther.lumbridge.games.hub.generated.resources.music_credits
import com.eyther.lumbridge.games.hub.generated.resources.music_volume
import com.eyther.lumbridge.games.hub.generated.resources.sound
import com.eyther.lumbridge.games.hub.generated.resources.sound_in_games
import org.jetbrains.compose.resources.stringResource

/** How loud the games are, and whose music it is. Everything counts at once. */
@Composable
internal fun SoundBottomSheet(
    volumes: GameVolumesDomain,
    onChanged: (volumes: GameVolumesDomain) -> Unit,
) = FormBottomSheet(title = stringResource(Res.string.sound)) {
    GroupedSurface {
        SwitchRow(
            modifier = Modifier.testTag("sound_on"),
            title = stringResource(Res.string.sound_in_games),
            glyph = if (volumes.on) Glyph.SOUND else Glyph.SOUND_OFF,
            checked = volumes.on,
            onCheckedChange = { on -> onChanged(volumes.copy(on = on)) },
        )
        LoomDivider()
        VolumeRow(
            modifier = Modifier.testTag("music_volume"),
            title = stringResource(Res.string.music_volume),
            glyph = if (volumes.music > 0) Glyph.MUSIC else Glyph.MUSIC_OFF,
            volume = volumes.music,
            enabled = volumes.on,
            onVolume = { volume -> onChanged(volumes.copy(music = volume)) },
        )
        LoomDivider()
        VolumeRow(
            modifier = Modifier.testTag("effects_volume"),
            title = stringResource(Res.string.effects_volume),
            glyph = if (volumes.effects > 0) Glyph.SOUND else Glyph.SOUND_OFF,
            volume = volumes.effects,
            enabled = volumes.on,
            onVolume = { volume -> onChanged(volumes.copy(effects = volume)) },
        )
    }
    MusicCredits()
}

@Composable
private fun VolumeRow(
    title: String,
    glyph: Glyph,
    volume: Float,
    enabled: Boolean,
    onVolume: (volume: Float) -> Unit,
    modifier: Modifier = Modifier,
) = Row(
    modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    verticalAlignment = Alignment.CenterVertically,
) {
    IconTile(glyph = glyph, size = 40.dp)
    Column(Modifier.weight(1f)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        Slider(
            modifier = modifier.semantics { contentDescription = title },
            value = volume,
            enabled = enabled,
            onValueChange = onVolume,
        )
    }
}

// Two of the licences ask for this, and the others have earned it.
@Composable
private fun MusicCredits() = TitledGroup(title = stringResource(Res.string.music_credits)) {
    Column(
        modifier = Modifier.padding(horizontal = LoomSpacing.extraSmall),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        for (music in GameMusicDomain.entries) {
            Text(
                text = stringResource(
                    Res.string.music_by,
                    music.title,
                    music.artist,
                    music.licence,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
