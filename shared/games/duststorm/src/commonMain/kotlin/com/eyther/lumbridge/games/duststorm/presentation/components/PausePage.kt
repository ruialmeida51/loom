package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.cleared
import com.eyther.lumbridge.games.duststorm.generated.resources.evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.idea_tag
import com.eyther.lumbridge.games.duststorm.generated.resources.lasted
import com.eyther.lumbridge.games.duststorm.generated.resources.paused
import com.eyther.lumbridge.games.duststorm.generated.resources.paused_text
import com.eyther.lumbridge.games.duststorm.generated.resources.resume
import com.eyther.lumbridge.games.duststorm.generated.resources.ripe_tag
import com.eyther.lumbridge.games.duststorm.generated.resources.stop_here
import com.eyther.lumbridge.games.duststorm.generated.resources.walks_alone
import com.eyther.lumbridge.games.duststorm.generated.resources.walks_alone_text
import com.eyther.lumbridge.games.duststorm.generated.resources.wants_tag
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.text.doesText
import com.eyther.lumbridge.games.duststorm.presentation.text.duration
import com.eyther.lumbridge.games.duststorm.presentation.text.evolvedText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PausePage(
    tonight: StormNightDomain,
    walksAlone: Boolean,
    sprites: PixelSheet,
    onWalksAlone: (walksAlone: Boolean) -> Unit,
    onResume: () -> Unit,
    onLeave: () -> Unit,
) {
    StormPanel(
        modifier = Modifier.testTag("storm_pause"),
        title = stringResource(Res.string.paused),
        text = stringResource(Res.string.paused_text),
        footer = {
            LoomButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.resume),
                onClick = onResume,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("storm_leave"),
                text = stringResource(Res.string.stop_here),
                onClick = onLeave,
            )
        },
    ) {
        Facts(
            first = stringResource(Res.string.cleared) to gameNumber(tonight.cleared.toDouble()),
            second = stringResource(Res.string.lasted) to duration(tonight.seconds),
        )
        for ((weapon, arm) in tonight.weapons) {
            val mate = stringResource(weapon.mate.nameText)
            StormRow(
                title = stringResource(if (arm.evolved) weapon.evolvedText else weapon.nameText),
                pips = arm.level to StormTuning.LAST_LEVEL,
                tag = when {
                    arm.evolved -> stringResource(Res.string.evolved)
                    tonight.item(weapon.mate) > 0 -> stringResource(Res.string.ripe_tag)
                    else -> stringResource(Res.string.wants_tag, mate)
                },
                picture = {
                    WeaponPicture(sprites = sprites, weapon = weapon, evolved = arm.evolved)
                },
            )
        }
        for ((item, count) in tonight.items) {
            StormRow(
                title = stringResource(item.nameText),
                text = stringResource(item.doesText),
                pips = count to item.most,
                picture = { StormPicture(sprites = sprites, name = item.sprite) },
            )
        }
        for (idea in tonight.ideas) {
            StormRow(
                title = stringResource(idea.nameText),
                text = stringResource(idea.doesText),
                tag = stringResource(Res.string.idea_tag),
                picture = { StormPicture(sprites = sprites, name = idea.sprite) },
            )
        }
        LoomCard(contentPadding = PaddingValues()) {
            SwitchRow(
                title = stringResource(Res.string.walks_alone),
                description = stringResource(Res.string.walks_alone_text),
                checked = walksAlone,
                onCheckedChange = onWalksAlone,
            )
        }
    }
}
