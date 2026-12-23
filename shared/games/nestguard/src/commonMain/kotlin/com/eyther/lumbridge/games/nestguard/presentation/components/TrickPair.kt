package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TrickDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.level_value
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_choose
import com.eyther.lumbridge.games.nestguard.generated.resources.trick_opens
import com.eyther.lumbridge.games.nestguard.presentation.board.ReadyColour
import com.eyther.lumbridge.games.nestguard.presentation.board.colours
import com.eyther.lumbridge.games.nestguard.presentation.text.doesText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val TrickHeight = 78.dp

/** One choice of two. It can be changed whenever you like. */
@Composable
internal fun TrickPair(
    hero: HeroDomain,
    pair: Int,
    progress: HeroProgressDomain,
    opensAt: Int,
    onTrick: (trick: TrickDomain) -> Unit,
) {
    val open = progress.level >= opensAt
    val chosen = progress.trick(pair)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = when {
                !open -> stringResource(Res.string.trick_opens, opensAt)
                chosen == null -> stringResource(Res.string.trick_choose)
                else -> stringResource(Res.string.level_value, opensAt)
            },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.height(IntrinsicSize.Min).selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (trick in TrickDomain.entries) {
                if (trick.hero != hero || trick.pair != pair) continue
                TrickCard(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    trick = trick,
                    open = open,
                    chosen = chosen,
                    onClick = { onTrick(trick) },
                )
            }
        }
    }
}

@Composable
private fun TrickCard(
    trick: TrickDomain,
    open: Boolean,
    chosen: TrickDomain?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = chosen == trick
    val colours = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    Surface(
        modifier = modifier
            .heightIn(min = TrickHeight)
            .alpha(if (open) 1f else 0.45f)
            .clip(shape)
            .selectable(
                selected = selected,
                enabled = open,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag("nest_trick_${trick.name.lowercase()}"),
        shape = shape,
        color = if (selected) LoomColors.action else colours.surfaceContainerLow,
        contentColor = if (selected) LoomColors.onAction else colours.onSurface,
        border = if (open && chosen == null) {
            BorderStroke(width = 2.dp, color = ReadyColour)
        } else {
            BorderStroke(width = 1.dp, color = LoomColors.cardBorder)
        },
    ) {
        Column(Modifier.padding(LoomSpacing.medium)) {
            Text(
                text = stringResource(trick.nameText),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(trick.doesText),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
