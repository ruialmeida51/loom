package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.domain.sound.GameSoundDomain
import com.eyther.lumbridge.games.common.presentation.sound.LocalGameSounds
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
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val BETWEEN_LINES = 260L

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
    val earned = remember(pay) {
        listOf(
            Res.string.pay_stair to pay.stair,
            Res.string.pay_hands to pay.hands,
            Res.string.pay_interest to pay.interest,
            Res.string.pay_charms to pay.charms,
            Res.string.pay_found to pay.found,
            Res.string.pay_rent to -pay.rent,
        )
            .filter { (_, buttons) -> buttons != 0 }
    }
    // One line after the other, each with its own coin.
    val sounds = LocalGameSounds.current
    var counted by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(earned) {
        while (counted < earned.size) {
            delay(BETWEEN_LINES)
            sounds.play(sound = GameSoundDomain.COIN, step = counted)
            counted++
        }
    }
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
            earned.forEachIndexed { index, (name, buttons) ->
                PayLine(
                    modifier = Modifier.alpha(if (index < counted) 1f else 0f),
                    name = stringResource(name),
                    buttons = buttons,
                )
            }
        }
        if (pay.practised > 0) HouseNote(stringResource(Res.string.pay_practised))
    }
}

@Composable
private fun PayLine(name: String, buttons: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = LoomSpacing.extraSmall),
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
