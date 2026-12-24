package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.upstairs.domain.climb.hasNoRules
import com.eyther.lumbridge.games.upstairs.domain.climb.hasRoom
import com.eyther.lumbridge.games.upstairs.domain.climb.shortcut
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShortcutDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.needs_points
import com.eyther.lumbridge.games.upstairs.generated.resources.next_stair
import com.eyther.lumbridge.games.upstairs.generated.resources.sneak_buttons
import com.eyther.lumbridge.games.upstairs.generated.resources.sneak_charm
import com.eyther.lumbridge.games.upstairs.generated.resources.sneak_practice
import com.eyther.lumbridge.games.upstairs.generated.resources.sneak_treats
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.bigNumber
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.ruleAhead
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Who waits on the next stair, and the way around when there is one. */
@Composable
internal fun NextStair(
    climb: ClimbDomain,
    stair: StairDomain,
    sprites: SpriteSheet,
    onSneak: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rule = stair.rule
    val shortcut = climb.shortcut(stair)
    LoomCard(
        modifier = modifier.fillMaxWidth().testTag("stairs_next"),
        contentPadding = PaddingValues(LoomSpacing.medium),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpriteImage(modifier = Modifier.size(56.dp), span = 96f) { middle ->
                drawPicture(
                    sprites = sprites,
                    picture = rule?.picture ?: stair.guard.picture,
                    at = middle,
                )
            }
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text(
                    text = stringResource(Res.string.next_stair, stair.number),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(stair.nameText),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(Res.string.needs_points, bigNumber(stair.target)),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (rule != null && !climb.hasNoRules) {
                    Text(
                        text = ruleAhead(rule),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gold,
                    )
                }
            }
        }
        if (shortcut != null) {
            LoomSecondaryButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = LoomSpacing.small)
                    .testTag("stairs_sneak"),
                text = stringResource(shortcut.text),
                enabled = climb.hasRoom(shortcut),
                onClick = onSneak,
            )
        }
    }
}

private val ShortcutDomain.text: StringResource
    get() = when (this) {
        ShortcutDomain.BUTTONS -> Res.string.sneak_buttons
        ShortcutDomain.CHARM -> Res.string.sneak_charm
        ShortcutDomain.PRACTICE -> Res.string.sneak_practice
        ShortcutDomain.TREATS -> Res.string.sneak_treats
    }
