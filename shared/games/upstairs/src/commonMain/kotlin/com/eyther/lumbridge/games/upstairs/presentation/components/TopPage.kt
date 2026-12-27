package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.best_hand_now
import com.eyther.lumbridge.games.upstairs.generated.resources.go_to_bed
import com.eyther.lumbridge.games.upstairs.generated.resources.keep_going
import com.eyther.lumbridge.games.upstairs.generated.resources.top_text
import com.eyther.lumbridge.games.upstairs.generated.resources.top_title
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import org.jetbrains.compose.resources.stringResource

/** All eight floors are climbed. There is a bed, and there is another staircase. */
@Composable
internal fun TopPage(
    climb: ClimbDomain,
    sprites: PixelSheet,
    unlocked: List<UnlockDomain>,
    onKeepGoing: () -> Unit,
    onBed: () -> Unit,
) = HousePage(
    modifier = Modifier.testTag("stairs_top"),
    sprites = sprites,
    actions = {
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("stairs_keep_going"),
            text = stringResource(Res.string.keep_going),
            onClick = onKeepGoing,
        )
        LoomSecondaryButton(
            modifier = Modifier.fillMaxWidth().testTag("stairs_bed"),
            text = stringResource(Res.string.go_to_bed),
            onClick = onBed,
        )
    },
) {
    StaircasePicture(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(MaterialTheme.shapes.large),
        hero = climb.hero,
        sprites = sprites,
    )
    HouseTitle(
        title = stringResource(Res.string.top_title),
        text = stringResource(Res.string.top_text),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
        Fact(name = stringResource(Res.string.best_hand_now), value = bigNumber(climb.bestHand))
    }
    for (unlock in unlocked) UnlockedRow(unlock = unlock, sprites = sprites)
}
