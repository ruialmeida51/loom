package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.duststorm.domain.StormTuning
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.bed
import com.eyther.lumbridge.games.duststorm.generated.resources.buttons
import com.eyther.lumbridge.games.duststorm.generated.resources.cleared
import com.eyther.lumbridge.games.duststorm.generated.resources.dawn
import com.eyther.lumbridge.games.duststorm.generated.resources.dawn_text
import com.eyther.lumbridge.games.duststorm.generated.resources.no_dawn
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold
import com.eyther.lumbridge.games.duststorm.presentation.board.drawRays
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DawnPage(
    tonight: StormNightDomain,
    sprites: SpriteSheet,
    onNoDawn: () -> Unit,
    onBed: () -> Unit,
) {
    StormPanel(
        modifier = Modifier.testTag("storm_dawn"),
        top = { SleepingDuke(sprites) },
        title = stringResource(Res.string.dawn),
        text = stringResource(Res.string.dawn_text),
        footer = {
            LoomButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.no_dawn),
                onClick = onNoDawn,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("storm_bed"),
                text = stringResource(Res.string.bed),
                onClick = onBed,
            )
        },
    ) {
        Facts(
            first = stringResource(Res.string.cleared) to gameNumber(tonight.cleared.toDouble()),
            second = stringResource(Res.string.buttons) to
                "+${gameNumber(StormTuning.pay(tonight).toDouble())}",
        )
    }
}

@Composable
private fun SleepingDuke(sprites: SpriteSheet) {
    SpriteImage(modifier = Modifier.size(180.dp), span = 80f) { middle ->
        drawRays(at = middle, reach = 40f, seconds = 0f, colour = NightGold.copy(alpha = 0.5f))
        drawSprite(sprite = sprites["duke_asleep"], at = middle, scale = 1.1f)
    }
}
