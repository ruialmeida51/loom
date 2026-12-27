package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.canComplain
import com.eyther.lumbridge.games.upstairs.domain.climb.hasNoRules
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.complain_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.stair
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_beaten
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_later
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_now
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_pays
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_pays_nothing
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_state
import com.eyther.lumbridge.games.upstairs.generated.resources.stair_target
import com.eyther.lumbridge.games.upstairs.presentation.board.DarkPane
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.Raised
import com.eyther.lumbridge.games.upstairs.presentation.board.TimesBright
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.ruleAhead
import org.jetbrains.compose.resources.stringResource

private const val OTHER_ALPHA = 0.55f
private val CardShape = RoundedCornerShape(16.dp)

/** One stair of the floor: who guards it, what it asks for and what it pays. */
@Composable
internal fun StairCard(
    climb: ClimbDomain,
    stair: StairDomain,
    sprites: PixelSheet,
    onComplain: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rule = stair.rule
    val here = stair.number == climb.stair
    val state = when {
        here -> Res.string.stair_now
        stair.number < climb.stair -> Res.string.stair_beaten
        else -> Res.string.stair_later
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (here || stair.isBig) 1f else OTHER_ALPHA)
            .background(color = DarkPane, shape = CardShape)
            .border(width = 2.dp, color = if (here) Gold else Raised, shape = CardShape)
            .padding(LoomSpacing.medium)
            .testTag("stairs_ahead_${stair.number}"),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelPicture(modifier = Modifier.size(64.dp), name = stair.picture, sprites = sprites)
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        Res.string.stair_state,
                        stringResource(Res.string.stair, stair.number),
                        stringResource(state),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (here) Gold else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(stair.nameText),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.stair_target, bigNumber(stair.target)),
                    style = MaterialTheme.typography.titleSmall,
                    color = TimesBright,
                )
                if (rule != null && !climb.hasNoRules) {
                    Text(
                        text = ruleAhead(rule),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gold,
                    )
                }
            }
            Pay(buttons = stair.pay, sprites = sprites)
        }
        if (stair.isBig && climb.canComplain) {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_complain"),
                text = stringResource(Res.string.complain_spoken, StairsTuning.RULE_PRICE),
                onClick = onComplain,
            )
        }
    }
}

@Composable
private fun Pay(buttons: Int, sprites: PixelSheet) {
    val spoken = if (buttons == 0) {
        stringResource(Res.string.stair_pays_nothing)
    } else {
        stringResource(Res.string.stair_pays, buttons)
    }
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ButtonPicture(sprites)
        Text(text = buttons.toString(), style = MaterialTheme.typography.titleMedium)
    }
}
