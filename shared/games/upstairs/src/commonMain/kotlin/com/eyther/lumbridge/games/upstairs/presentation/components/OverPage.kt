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
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.again
import com.eyther.lumbridge.games.upstairs.generated.resources.best_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.hardest_hit
import com.eyther.lumbridge.games.upstairs.generated.resources.menu
import com.eyther.lumbridge.games.upstairs.generated.resources.over_1
import com.eyther.lumbridge.games.upstairs.generated.resources.over_2
import com.eyther.lumbridge.games.upstairs.generated.resources.over_3
import com.eyther.lumbridge.games.upstairs.generated.resources.over_4
import com.eyther.lumbridge.games.upstairs.generated.resources.stairs_now
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** How far the climb went, and what it leaves behind. */
@Composable
internal fun OverPage(
    climb: ClimbDomain,
    record: StairsRecordDomain,
    unlocked: List<UnlockDomain>,
    sprites: SpriteSheet,
    onMenu: () -> Unit,
    onAgain: () -> Unit,
) {
    val lines = listOf(
        Res.string.over_1,
        Res.string.over_2,
        Res.string.over_3,
        Res.string.over_4,
    )
    HousePage(
        modifier = Modifier.testTag("stairs_over"),
        floor = climb.floor,
        sprites = sprites,
        title = pluralStringResource(Res.plurals.stairs_now, climb.stairs, climb.stairs),
        text = stringResource(lines[climb.stairs % lines.size]),
        actions = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_again"),
                text = stringResource(Res.string.again),
                onClick = onAgain,
            )
            LoomSecondaryButton(text = stringResource(Res.string.menu), onClick = onMenu)
        },
    ) {
        StaircasePicture(
            modifier = Modifier.fillMaxWidth().height(150.dp).clip(MaterialTheme.shapes.large),
            hero = climb.hero,
            floor = climb.floor,
            sprites = sprites,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            Fact(name = stringResource(Res.string.best_climb), value = record.best.toString())
            Fact(
                name = stringResource(Res.string.hardest_hit),
                value = record.hardestHit.toString(),
            )
        }
        for (unlock in unlocked) UnlockedRow(unlock = unlock, sprites = sprites)
        for (keepsake in climb.keepsakes) KeepsakeRow(keepsake = keepsake, sprites = sprites)
    }
}
