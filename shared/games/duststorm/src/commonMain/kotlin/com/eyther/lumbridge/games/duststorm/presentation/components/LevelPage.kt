package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.level
import com.eyther.lumbridge.games.duststorm.generated.resources.level_text
import com.eyther.lumbridge.games.duststorm.generated.resources.never_left
import com.eyther.lumbridge.games.duststorm.generated.resources.refuse_back
import com.eyther.lumbridge.games.duststorm.generated.resources.refuse_text
import com.eyther.lumbridge.games.duststorm.generated.resources.refuse_title
import com.eyther.lumbridge.games.duststorm.generated.resources.skip
import com.eyther.lumbridge.games.duststorm.generated.resources.swap_left
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** One thing for a new level. Instead, something can be sent away for the rest of the night. */
@Composable
internal fun LevelPage(
    picks: List<StormPickDomain>,
    tonight: StormNightDomain,
    sprites: PixelSheet,
    onPick: (pick: StormPickDomain) -> Unit,
    onSwap: () -> Unit,
    onRefuse: (pick: StormPickDomain) -> Unit,
    onSkip: () -> Unit,
) {
    var refusing by remember(picks) { mutableStateOf(false) }
    StormPanel(
        modifier = Modifier.testTag("storm_level"),
        title = if (refusing) {
            stringResource(Res.string.refuse_title)
        } else {
            stringResource(Res.string.level, tonight.level)
        },
        text = stringResource(if (refusing) Res.string.refuse_text else Res.string.level_text),
        footer = {
            if (refusing) {
                LoomSecondaryButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(Res.string.refuse_back),
                    onClick = { refusing = false },
                )
            } else {
                OtherPicks(tonight = tonight, onSwap = onSwap, onRefuse = { refusing = true })
                LoomSecondaryButton(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(Res.string.skip),
                    onClick = onSkip,
                )
            }
        },
    ) {
        for (pick in picks) {
            // Everybody wants a biscuit sooner or later.
            val lasts = pick is StormPickDomain.Weapon || pick is StormPickDomain.Item
            if (refusing && !lasts) continue
            PickRow(
                modifier = Modifier.testTag("storm_pick"),
                pick = pick,
                tonight = tonight,
                sprites = sprites,
                onClick = { if (refusing) onRefuse(pick) else onPick(pick) },
            )
        }
    }
}

@Composable
private fun OtherPicks(tonight: StormNightDomain, onSwap: () -> Unit, onRefuse: () -> Unit) {
    if (tonight.swaps == 0 && tonight.refusals == 0) return
    Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        if (tonight.swaps > 0) {
            LoomSecondaryButton(
                modifier = Modifier.weight(1f),
                text = pluralStringResource(
                    Res.plurals.swap_left,
                    tonight.swaps,
                    tonight.swaps,
                ),
                onClick = onSwap,
            )
        }
        if (tonight.refusals > 0) {
            LoomSecondaryButton(
                modifier = Modifier.weight(1f).testTag("storm_refuse"),
                text = pluralStringResource(
                    Res.plurals.never_left,
                    tonight.refusals,
                    tonight.refusals,
                ),
                onClick = onRefuse,
            )
        }
    }
}
