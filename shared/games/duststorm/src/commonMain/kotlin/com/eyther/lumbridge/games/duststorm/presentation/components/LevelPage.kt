package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.level
import com.eyther.lumbridge.games.duststorm.generated.resources.level_text
import com.eyther.lumbridge.games.duststorm.generated.resources.skip
import com.eyther.lumbridge.games.duststorm.generated.resources.swap_left
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LevelPage(
    picks: List<StormPickDomain>,
    tonight: StormNightDomain,
    sprites: SpriteSheet,
    onPick: (pick: StormPickDomain) -> Unit,
    onSwap: () -> Unit,
    onSkip: () -> Unit,
) {
    StormPanel(
        modifier = Modifier.testTag("storm_level"),
        title = stringResource(Res.string.level, tonight.level),
        text = stringResource(Res.string.level_text),
        footer = {
            if (tonight.swaps > 0) {
                LoomSecondaryButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = pluralStringResource(
                        Res.plurals.swap_left,
                        tonight.swaps,
                        tonight.swaps,
                    ),
                    onClick = onSwap,
                )
            }
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.skip),
                onClick = onSkip,
            )
        },
    ) {
        for (pick in picks) {
            PickRow(
                modifier = Modifier.testTag("storm_pick"),
                pick = pick,
                tonight = tonight,
                sprites = sprites,
                onClick = { onPick(pick) },
            )
        }
    }
}
