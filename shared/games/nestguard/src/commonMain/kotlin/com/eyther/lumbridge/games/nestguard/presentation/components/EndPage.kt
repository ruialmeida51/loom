package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.end_text
import com.eyther.lumbridge.games.nestguard.generated.resources.end_title
import com.eyther.lumbridge.games.nestguard.generated.resources.let_him_sleep
import com.eyther.lumbridge.games.nestguard.generated.resources.spring_clean
import com.eyther.lumbridge.games.nestguard.generated.resources.spring_clean_start
import com.eyther.lumbridge.games.nestguard.generated.resources.spring_clean_text
import com.eyther.lumbridge.games.nestguard.presentation.board.colours
import com.eyther.lumbridge.games.nestguard.presentation.text.isText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardState
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private const val PERCENT = 100

/** The story is over. The house can start again, or you can go up. */
@Composable
internal fun EndPage(
    state: NestGuardState,
    onTwist: (twist: TwistDomain) -> Unit,
    onSpringClean: () -> Unit,
    onStairs: () -> Unit,
    onLeave: () -> Unit,
) {
    val stronger = (state.progress.springCleans + 1) * NestTuning.STRONGER_SPRING_CLEAN * PERCENT
    ChoicePage(
        title = stringResource(Res.string.end_title),
        text = stringResource(Res.string.end_text),
    ) {
        LoomCard {
            Text(
                text = stringResource(Res.string.spring_clean),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = stringResource(Res.string.spring_clean_text, stronger.roundToInt()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.height(IntrinsicSize.Min).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (twist in TwistDomain.entries) {
                    TwistCard(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        twist = twist,
                        selected = state.twist == twist,
                        onClick = { onTwist(twist) },
                    )
                }
            }
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("nest_spring_clean"),
                text = stringResource(Res.string.spring_clean_start),
                onClick = onSpringClean,
            )
        }
        StairsCard(best = state.progress.climb?.best, climbing = false, onStairs = onStairs)
        LoomSecondaryButton(
            text = stringResource(Res.string.let_him_sleep),
            onClick = onLeave,
        )
    }
}

@Composable
private fun TwistCard(
    twist: TwistDomain,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colours = MaterialTheme.colorScheme
    val lilac = LoomColors.tone(LoomTone.LILAC)
    Surface(
        modifier = modifier.clip(MaterialTheme.shapes.large).selectable(
            selected = selected,
            role = Role.RadioButton,
            onClick = onClick,
        ),
        shape = MaterialTheme.shapes.large,
        color = if (selected) lilac.container else colours.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) lilac.content else colours.outlineVariant,
        ),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = stringResource(twist.nameText),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(twist.isText),
                style = MaterialTheme.typography.bodySmall,
                color = colours.onSurfaceVariant,
            )
        }
    }
}
