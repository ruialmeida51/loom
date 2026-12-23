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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxThemeDomain
import com.eyther.lumbridge.games.buttonbox.presentation.board.sprite
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite

private const val SPAN = 52f
private val PictureSize = 26.dp

/** What the drawer still asks for, over the board or on a card. */
@Composable
internal fun GoalPills(
    goals: List<BoxGoalDomain>,
    left: List<Int>,
    theme: BoxThemeDomain,
    sprites: SpriteSheet,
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
    sprites: SpriteSheet,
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
            SpriteImage(modifier = Modifier.size(PictureSize), span = SPAN) { middle ->
                drawGoal(goal = goal, theme = theme, sprites = sprites, at = middle)
            }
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

private fun DrawScope.drawGoal(
    goal: BoxGoalDomain,
    theme: BoxThemeDomain,
    sprites: SpriteSheet,
    at: Offset,
) {
    when (goal) {
        is BoxGoalDomain.Collect ->
            drawSprite(sprite = sprites[goal.kind.sprite(theme)], at = at)
        is BoxGoalDomain.Unpick -> drawPatch(at)
        is BoxGoalDomain.Untie -> drawSprite(sprite = sprites["knot"], at = at, scale = 0.95f)
        is BoxGoalDomain.CatchMoths ->
            drawSprite(sprite = sprites["moth"], at = at, scale = 1.4f)
    }
}
