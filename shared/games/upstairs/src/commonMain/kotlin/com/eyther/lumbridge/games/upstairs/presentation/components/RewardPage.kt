package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.leave_all
import com.eyther.lumbridge.games.upstairs.generated.resources.quiet_now
import com.eyther.lumbridge.games.upstairs.generated.resources.reward
import com.eyther.lumbridge.games.upstairs.generated.resources.take_one
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RewardPage(
    page: StairsPageDomain.Reward,
    climb: ClimbDomain,
    sprites: SpriteSheet,
    onTaken: (card: CardDomain?) -> Unit,
) {
    HousePage(
        modifier = Modifier.testTag("stairs_reward"),
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(if (page.boss) Res.string.quiet_now else Res.string.take_one),
        text = stringResource(Res.string.reward, page.buttons, page.hardestHit),
        actions = {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_leave_all"),
                text = stringResource(Res.string.leave_all),
                onClick = { onTaken(null) },
            )
        },
    ) {
        page.cards.forEachIndexed { index, card ->
            CardRow(
                modifier = Modifier.testTag("stairs_take_$index"),
                card = HeldCardDomain(card),
                sprites = sprites,
                onClick = { onTaken(card) },
            )
        }
    }
}
