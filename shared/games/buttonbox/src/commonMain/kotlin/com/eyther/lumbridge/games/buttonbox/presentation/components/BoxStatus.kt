package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxDrawerDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.best
import com.eyther.lumbridge.games.buttonbox.generated.resources.bottomless
import com.eyther.lumbridge.games.buttonbox.generated.resources.drawer
import com.eyther.lumbridge.games.buttonbox.generated.resources.leave
import com.eyther.lumbridge.games.buttonbox.generated.resources.show_move
import com.eyther.lumbridge.games.buttonbox.generated.resources.swaps_left
import com.eyther.lumbridge.games.buttonbox.generated.resources.swaps_of
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.components.SoundControl
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.text.FittingText
import com.eyther.lumbridge.games.common.presentation.text.gameNumber
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The way out, and how it is going, over the top of the board.
 *
 * @param onHint null when there is no move left to show.
 */
@Composable
internal fun BoxStatus(
    round: BoxRoundDomain,
    best: Int,
    sprites: PixelSheet,
    onHint: (() -> Unit)?,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val drawer = round.drawer
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            FloatingControl(
                modifier = Modifier.testTag("box_leave"),
                label = stringResource(Res.string.leave),
                onClick = onLeave,
            ) {
                LoomIcon(
                    modifier = Modifier.size(22.dp),
                    glyph = Glyph.CHEVRON_LEFT,
                    decorative = true,
                )
            }
            FloatingSurface(Modifier.weight(1f).height(FloatingControlSize)) {
                Row(
                    modifier = Modifier.padding(horizontal = LoomSpacing.medium),
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (drawer == null) {
                        BottomlessLine(round = round, best = best)
                    } else {
                        StatusText(
                            modifier = Modifier.weight(1f),
                            title = stringResource(Res.string.drawer, drawer.number),
                            text = round.swapsText(drawer),
                        ) {
                            Spools(count = round.spools, sprites = sprites, size = 18.dp)
                        }
                    }
                }
            }
            if (onHint != null) HintControl(onHint)
            SoundControl()
        }
        if (drawer == null) {
            JarPill(buttons = round.buttons, sprites = sprites)
        } else {
            GoalPills(
                goals = drawer.goals,
                left = round.left,
                theme = drawer.theme,
                sprites = sprites,
            )
        }
    }
}

@Composable
private fun BoxRoundDomain.swapsText(drawer: BoxDrawerDomain): String {
    val left = swapsLeft
        ?: return pluralStringResource(Res.plurals.swaps_of, swaps, swaps, drawer.par)
    return pluralStringResource(Res.plurals.swaps_left, left, left)
}

@Composable
private fun HintControl(onHint: () -> Unit) {
    FloatingControl(
        modifier = Modifier.testTag("box_hint"),
        label = stringResource(Res.string.show_move),
        onClick = onHint,
    ) {
        LoomIcon(
            modifier = Modifier.size(22.dp),
            glyph = Glyph.BULB,
            decorative = true,
        )
    }
}

@Composable
private fun RowScope.BottomlessLine(round: BoxRoundDomain, best: Int) {
    StatusText(
        modifier = Modifier.weight(1f),
        title = stringResource(Res.string.bottomless),
        text = stringResource(Res.string.best, gameNumber(best.toDouble())),
    )
    Text(
        text = gameNumber(round.points.toDouble()),
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
private fun StatusText(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    beside: @Composable () -> Unit = {},
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FittingText(
                modifier = Modifier.weight(1f),
                text = title,
                style = MaterialTheme.typography.labelLarge,
            )
            beside()
        }
        FittingText(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
