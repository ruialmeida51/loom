package com.eyther.lumbridge.games.duststorm.presentation.components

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
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.again
import com.eyther.lumbridge.games.duststorm.generated.resources.buttons
import com.eyther.lumbridge.games.duststorm.generated.resources.cleared
import com.eyther.lumbridge.games.duststorm.generated.resources.found
import com.eyther.lumbridge.games.duststorm.generated.resources.leave
import com.eyther.lumbridge.games.duststorm.generated.resources.over
import com.eyther.lumbridge.games.duststorm.generated.resources.over_record
import com.eyther.lumbridge.games.duststorm.generated.resources.over_text
import com.eyther.lumbridge.games.duststorm.generated.resources.spend_buttons
import com.eyther.lumbridge.games.duststorm.presentation.board.drawUnderTheSofa
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.text.deedText
import com.eyther.lumbridge.games.duststorm.presentation.text.duration
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormEnd
import org.jetbrains.compose.resources.stringResource

private val PictureHeight = 170.dp
private val SofaArea = PlayArea(top = 0f, bottom = 186f)

@Composable
internal fun OverPage(
    tonight: StormNightDomain,
    end: StormEnd,
    sprites: SpriteSheet,
    onAgain: () -> Unit,
    onShop: () -> Unit,
    onLeave: () -> Unit,
) {
    StormPanel(
        modifier = Modifier.testTag("storm_over"),
        top = {
            BoardPicture(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PictureHeight)
                    .clip(MaterialTheme.shapes.extraLarge),
                playArea = SofaArea,
            ) { area -> drawUnderTheSofa(area = area, hero = tonight.hero, sprites = sprites) }
        },
        title = stringResource(if (end.record) Res.string.over_record else Res.string.over),
        text = stringResource(Res.string.over_text, duration(tonight.seconds)),
        footer = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("storm_again"),
                text = stringResource(Res.string.again),
                onClick = onAgain,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.spend_buttons),
                onClick = onShop,
            )
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.leave),
                onClick = onLeave,
            )
        },
    ) {
        Facts(
            first = stringResource(Res.string.cleared) to gameNumber(tonight.cleared.toDouble()),
            second = stringResource(Res.string.buttons) to
                "+${gameNumber(end.buttons.toDouble())}",
        )
        for (find in end.found) {
            StormRow(
                title = stringResource(find.nameText),
                text = stringResource(Res.string.found, stringResource(find.deedText)),
                marked = true,
                picture = { StormPicture(sprites = sprites, name = find.sprite) },
            )
        }
    }
}
