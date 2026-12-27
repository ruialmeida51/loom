package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.PayDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.beaten_1
import com.eyther.lumbridge.games.upstairs.generated.resources.beaten_2
import com.eyther.lumbridge.games.upstairs.generated.resources.beaten_3
import com.eyther.lumbridge.games.upstairs.generated.resources.beaten_4
import com.eyther.lumbridge.games.upstairs.generated.resources.collect
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_charms
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_found
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_hands
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_interest
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_practised
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_rent
import com.eyther.lumbridge.games.upstairs.generated.resources.pay_stair
import com.eyther.lumbridge.games.upstairs.generated.resources.plus
import com.eyther.lumbridge.games.upstairs.generated.resources.stair
import com.eyther.lumbridge.games.upstairs.generated.resources.teddy_fell
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import org.jetbrains.compose.resources.stringResource

/** The stair is beaten: what it pays, and why. */
@Composable
internal fun PaidPage(
    climb: ClimbDomain,
    pay: PayDomain,
    sprites: PixelSheet,
    onCollect: () -> Unit,
) {
    val stair = climb.here
    val lines = listOf(
        Res.string.beaten_1,
        Res.string.beaten_2,
        Res.string.beaten_3,
        Res.string.beaten_4,
    )
    // Below the target only one thing can have helped.
    val fell = climb.score < stair.target
    HousePage(
        modifier = Modifier.testTag("stairs_paid"),
        sprites = sprites,
        actions = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_collect"),
                text = stringResource(Res.string.collect, pay.total),
                onClick = onCollect,
            )
        },
    ) {
        GuardPicture(
            modifier = Modifier.fillMaxWidth().height(150.dp).alpha(0.45f),
            stair = stair,
            hurt = 0f,
            sprites = sprites,
        )
        HouseTitle(
            title = stringResource(Res.string.stair, stair.number),
            text = if (fell) {
                stringResource(Res.string.teddy_fell)
            } else {
                stringResource(lines[stair.number % lines.size])
            },
        )
        TargetBar(score = climb.score, target = stair.target)
        LoomCard(modifier = Modifier.fillMaxWidth()) {
            PayLine(name = stringResource(Res.string.pay_stair), buttons = pay.stair)
            PayLine(name = stringResource(Res.string.pay_hands), buttons = pay.hands)
            PayLine(name = stringResource(Res.string.pay_interest), buttons = pay.interest)
            PayLine(name = stringResource(Res.string.pay_charms), buttons = pay.charms)
            PayLine(name = stringResource(Res.string.pay_found), buttons = pay.found)
            PayLine(name = stringResource(Res.string.pay_rent), buttons = -pay.rent)
        }
        if (pay.practised > 0) HouseNote(stringResource(Res.string.pay_practised))
    }
}

@Composable
private fun PayLine(name: String, buttons: Int) {
    if (buttons == 0) return
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = LoomSpacing.extraSmall),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = name,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = if (buttons > 0) {
                stringResource(Res.string.plus, buttons.toString())
            } else {
                buttons.toString()
            },
            style = MaterialTheme.typography.titleMedium,
            color = Gold,
        )
    }
}
