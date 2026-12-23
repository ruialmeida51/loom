package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.go_to_bed
import com.eyther.lumbridge.games.upstairs.generated.resources.hardest_hit
import com.eyther.lumbridge.games.upstairs.generated.resources.keep_going
import com.eyther.lumbridge.games.upstairs.generated.resources.stairs_climbed
import com.eyther.lumbridge.games.upstairs.generated.resources.top_text
import com.eyther.lumbridge.games.upstairs.generated.resources.top_title
import org.jetbrains.compose.resources.stringResource

/** The end of the story. The stairs go on for those who want more. */
@Composable
internal fun TopPage(
    climb: ClimbDomain,
    record: StairsRecordDomain,
    unlocked: List<UnlockDomain>,
    sprites: SpriteSheet,
    actions: RoomActions,
) {
    HousePage(
        modifier = Modifier.testTag("stairs_top"),
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.top_title),
        text = stringResource(Res.string.top_text),
        actions = {
            LoomButton(
                text = stringResource(Res.string.keep_going),
                onClick = actions.onKeptGoing,
            )
            LoomSecondaryButton(
                text = stringResource(Res.string.go_to_bed),
                onClick = actions.onWentToBed,
            )
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            Fact(
                name = stringResource(Res.string.stairs_climbed),
                value = (climb.stairs + 1).toString(),
            )
            Fact(
                name = stringResource(Res.string.hardest_hit),
                value = record.hardestHit.toString(),
            )
        }
        for (unlock in unlocked) UnlockedRow(unlock = unlock, sprites = sprites)
    }
}
