package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.again
import com.eyther.lumbridge.games.upstairs.generated.resources.best_climb
import com.eyther.lumbridge.games.upstairs.generated.resources.best_hand_now
import com.eyther.lumbridge.games.upstairs.generated.resources.menu
import com.eyther.lumbridge.games.upstairs.generated.resources.over_1
import com.eyther.lumbridge.games.upstairs.generated.resources.over_2
import com.eyther.lumbridge.games.upstairs.generated.resources.over_3
import com.eyther.lumbridge.games.upstairs.generated.resources.over_4
import com.eyther.lumbridge.games.upstairs.generated.resources.over_bed
import com.eyther.lumbridge.games.upstairs.generated.resources.stairs_now
import com.eyther.lumbridge.games.upstairs.generated.resources.stopped_by
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** How far the climb went, who ended it, and what it leaves behind. */
@Composable
internal fun OverPage(
    climb: ClimbDomain,
    record: StairsRecordDomain,
    unlocked: List<UnlockDomain>,
    sprites: PixelSheet,
    onAgain: () -> Unit,
    onMenu: () -> Unit,
) {
    val lines = listOf(
        Res.string.over_1,
        Res.string.over_2,
        Res.string.over_3,
        Res.string.over_4,
    )
    val stair = climb.here
    // Whoever went to bed was not stopped by anybody.
    val stopped = climb.climbed < climb.stair
    HousePage(
        modifier = Modifier.testTag("stairs_over"),
        sprites = sprites,
        actions = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_again"),
                text = stringResource(Res.string.again),
                onClick = onAgain,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_to_menu"),
                text = stringResource(Res.string.menu),
                onClick = onMenu,
            )
        },
    ) {
        if (stopped) {
            GuardPicture(
                modifier = Modifier.fillMaxWidth().height(130.dp),
                stair = stair,
                hurt = 0f,
                sprites = sprites,
            )
        } else {
            PixelPicture(
                modifier = Modifier.size(120.dp),
                name = climb.hero.picture,
                sprites = sprites,
            )
        }
        HouseTitle(
            title = pluralStringResource(Res.plurals.stairs_now, climb.climbed, climb.climbed),
            text = if (stopped) {
                stringResource(lines[climb.climbed % lines.size])
            } else {
                stringResource(Res.string.over_bed)
            },
        )
        if (stopped) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(Res.string.stopped_by, stair.number),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(stair.nameText),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            TargetBar(score = climb.score, target = stair.target)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
            Fact(
                name = stringResource(Res.string.best_hand_now),
                value = bigNumber(climb.bestHand),
            )
            Fact(name = stringResource(Res.string.best_climb), value = record.best.toString())
        }
        if (climb.charms.isNotEmpty()) {
            CharmShelf(climb = climb, sprites = sprites, onOpened = {})
        }
        for (unlock in unlocked) UnlockedRow(unlock = unlock, sprites = sprites)
    }
}
