package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.presentation.board.KEY
import com.eyther.lumbridge.games.buttonbox.presentation.board.KNOT
import com.eyther.lumbridge.games.buttonbox.presentation.board.MOTH
import com.eyther.lumbridge.games.buttonbox.presentation.board.PATCH
import com.eyther.lumbridge.games.buttonbox.presentation.board.TIN
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet

private val PictureSize = 26.dp

/** What the drawer still asks for, over the board or on a card. */
@Composable
internal fun GoalPills(
    goals: List<BoxGoalDomain>,
    left: List<Int>,
    theme: BoxThemeDomain,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        goals.forEachIndexed { index, goal ->
            GoalPill(goal = goal, left = left[index], theme = theme, sprites = sprites)
        }
    }
}

@Composable
private fun GoalPill(
    goal: BoxGoalDomain,
    left: Int,
    theme: BoxThemeDomain,
    sprites: PixelSheet,
) {
    val label = goal.text(left = left, theme = theme)
    FloatingSurface(
        Modifier
            .height(FloatingControlSize)
            .clearAndSetSemantics { contentDescription = label },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PixelPicture(
                modifier = Modifier.size(PictureSize),
                name = goal.sprite(theme),
                sprites = sprites,
            )
            if (left == 0) {
                LoomIcon(
                    modifier = Modifier.size(18.dp),
                    glyph = Glyph.CHECK,
                    tint = MaterialTheme.colorScheme.primary,
                    decorative = true,
                )
            } else {
                Text(text = left.toString(), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

private fun BoxGoalDomain.sprite(theme: BoxThemeDomain): String = when (this) {
    is BoxGoalDomain.Collect -> kind.sprite(theme)
    is BoxGoalDomain.Unpick -> PATCH
    is BoxGoalDomain.Untie -> KNOT
    is BoxGoalDomain.OpenTins -> TIN
    is BoxGoalDomain.BringDown -> KEY
    is BoxGoalDomain.CatchMoths -> MOTH
    is BoxGoalDomain.Beat -> boss.goalSprite
}

// The boss itself is far too large for a pill.
internal val BoxBossDomain.goalSprite: String
    get() = when (this) {
        BoxBossDomain.GIANT_KNOT -> "giant_knot_small"
        BoxBossDomain.MOTH_QUEEN -> "moth_queen_small"
    }
