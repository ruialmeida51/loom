package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.carry_on
import com.eyther.lumbridge.games.upstairs.generated.resources.paused
import com.eyther.lumbridge.games.upstairs.generated.resources.paused_text
import com.eyther.lumbridge.games.upstairs.generated.resources.stop_here
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PausePage(
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onStop: () -> Unit,
    onCarryOn: () -> Unit,
) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.paused),
        text = stringResource(Res.string.paused_text),
        actions = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_unpause"),
                text = stringResource(Res.string.carry_on),
                onClick = onCarryOn,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_stop"),
                text = stringResource(Res.string.stop_here),
                onClick = onStop,
            )
        },
    ) {
        for (keepsake in climb.keepsakes) KeepsakeRow(keepsake = keepsake, sprites = sprites)
    }
}
