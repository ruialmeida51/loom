package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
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
import com.eyther.lumbridge.games.duststorm.presentation.board.DAWN_SPRITE
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold
import com.eyther.lumbridge.games.duststorm.presentation.board.drawRays
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DawnPage(
    tonight: StormNightDomain,
    sprites: PixelSheet,
    onNoDawn: () -> Unit,
    onBed: () -> Unit,
) {
    StormPanel(
        modifier = Modifier.testTag("storm_dawn"),
        top = { SleepingBoss(sprites) },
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
private fun SleepingBoss(sprites: PixelSheet) {
    Box(
        modifier = Modifier.size(180.dp).drawBehind {
            drawRays(
                at = center,
                reach = size.minDimension / 2,
                seconds = 0f,
                colour = NightGold.copy(alpha = 0.5f),
            )
        },
        contentAlignment = Alignment.Center,
    ) {
        PixelPicture(modifier = Modifier.size(130.dp), name = DAWN_SPRITE, sprites = sprites)
    }
}
