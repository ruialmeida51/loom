package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.SoundControl
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.coins
import com.eyther.lumbridge.games.shedwar.generated.resources.him
import com.eyther.lumbridge.games.shedwar.generated.resources.leave
import com.eyther.lumbridge.games.shedwar.generated.resources.speed
import com.eyther.lumbridge.games.shedwar.generated.resources.speed_value
import com.eyther.lumbridge.games.shedwar.generated.resources.you
import com.eyther.lumbridge.games.shedwar.presentation.board.HisColour
import com.eyther.lumbridge.games.shedwar.presentation.board.YourColour
import com.eyther.lumbridge.games.shedwar.presentation.board.colour
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarGlance
import org.jetbrains.compose.resources.stringResource

/** Over the garden: the way out, the coins and how both sheds are holding up. */
@Composable
internal fun WarStatus(
    glance: WarGlance,
    speed: Int,
    sprites: SpriteSheet,
    actions: WarActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .widthIn(max = MaxWidth)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FloatingControl(
                modifier = Modifier.testTag("shed_leave"),
                label = stringResource(Res.string.leave),
                onClick = actions.onLeave,
            ) {
                LoomIcon(
                    modifier = Modifier.size(22.dp),
                    glyph = Glyph.CHEVRON_LEFT,
                    decorative = true,
                )
            }
            val coins = stringResource(Res.string.coins, gameNumber(glance.coins.toDouble()))
            FloatingSurface(
                Modifier
                    .height(FloatingControlSize)
                    .clearAndSetSemantics { contentDescription = coins },
            ) {
                CoinCount(
                    modifier = Modifier.padding(horizontal = LoomSpacing.content),
                    coins = glance.coins,
                    sprites = sprites,
                )
            }
            Spacer(Modifier.weight(1f))
            FloatingControl(
                modifier = Modifier.testTag("shed_speed"),
                label = stringResource(Res.string.speed, speed),
                onClick = actions.onSpeed,
            ) {
                Text(
                    text = stringResource(Res.string.speed_value, speed),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            SoundControl()
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            ShedLife(
                name = stringResource(Res.string.you),
                part = glance.yourLife,
                colour = YourColour,
            )
            ShedLife(
                name = stringResource(Res.string.him),
                part = glance.hisLife,
                colour = HisColour,
            )
        }
    }
}

@Composable
private fun RowScope.ShedLife(name: String, part: Float, colour: Color) {
    val track = MaterialTheme.colorScheme.outlineVariant
    FloatingSurface(Modifier.weight(1f).height(30.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = LoomSpacing.medium),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = name, style = MaterialTheme.typography.labelMedium)
            Box(
                Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .drawBehind {
                        drawRect(track)
                        drawRect(
                            color = colour,
                            size = Size(width = size.width * part, height = size.height),
                        )
                    },
            )
        }
    }
}
