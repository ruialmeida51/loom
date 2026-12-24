package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.level_up_label
import com.eyther.lumbridge.games.nestguard.generated.resources.sell_for
import com.eyther.lumbridge.games.nestguard.generated.resources.sell_short
import com.eyther.lumbridge.games.nestguard.presentation.board.HeartColour
import com.eyther.lumbridge.games.nestguard.presentation.board.InkColour
import com.eyther.lumbridge.games.nestguard.presentation.board.StarColour
import com.eyther.lumbridge.games.nestguard.presentation.board.colour
import com.eyther.lumbridge.games.nestguard.presentation.board.drawHelper
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.SpotChoice
import org.jetbrains.compose.resources.stringResource

private const val ARROW = 5f

@Composable
internal fun ImproveMenu(
    choice: SpotChoice.Improve,
    facing: Float?,
    sprites: SpriteSheet,
    onLevelUp: () -> Unit,
    onSell: () -> Unit,
) {
    SpotMenu(modifier = Modifier.testTag("nest_improve_menu"), facing = facing) {
        choice.levelPrice?.let { price ->
            LevelUpChoice(
                choice = choice,
                price = price,
                sprites = sprites,
                onLevelUp = onLevelUp,
            )
        }
        SpotChoiceButton(
            modifier = Modifier.testTag("nest_sell"),
            label = stringResource(Res.string.sell_for, choice.worth),
            colour = HeartColour,
            onClick = onSell,
            price = {
                ButtonCount(
                    sprites = sprites,
                    buttons = choice.worth,
                    size = 14.dp,
                    style = MaterialTheme.typography.labelLarge,
                )
            },
        ) {
            Text(
                text = stringResource(Res.string.sell_short),
                style = MaterialTheme.typography.labelMedium,
                color = HeartColour,
            )
        }
    }
}

@Composable
private fun LevelUpChoice(
    choice: SpotChoice.Improve,
    price: Int,
    sprites: SpriteSheet,
    onLevelUp: () -> Unit,
) {
    val helper = choice.built.helper
    SpotChoiceButton(
        modifier = Modifier.testTag("nest_level_up"),
        label = stringResource(Res.string.level_up_label, choice.built.level + 1, price),
        colour = helper.colour,
        onClick = onLevelUp,
        enabled = choice.affordable,
        price = {
            ButtonCount(
                sprites = sprites,
                buttons = price,
                size = 14.dp,
                style = MaterialTheme.typography.labelLarge,
            )
        },
    ) {
        SpriteImage(modifier = Modifier.size(ChoiceSize), span = 58f) { middle ->
            drawHelper(sprites = sprites, helper = helper, at = middle, scale = 0.9f)
            drawArrow(middle + Offset(x = 15f, y = -13f))
        }
    }
}

private fun DrawScope.drawArrow(at: Offset) {
    val arrow = Path().apply {
        moveTo(x = at.x, y = at.y - ARROW * 1.4f)
        lineTo(x = at.x + ARROW * 1.4f, y = at.y + ARROW * 0.2f)
        lineTo(x = at.x + ARROW * 0.6f, y = at.y + ARROW * 0.2f)
        lineTo(x = at.x + ARROW * 0.6f, y = at.y + ARROW * 1.4f)
        lineTo(x = at.x - ARROW * 0.6f, y = at.y + ARROW * 1.4f)
        lineTo(x = at.x - ARROW * 0.6f, y = at.y + ARROW * 0.2f)
        lineTo(x = at.x - ARROW * 1.4f, y = at.y + ARROW * 0.2f)
        close()
    }
    drawPath(path = arrow, color = InkColour, style = Stroke(width = 3f, join = StrokeJoin.Round))
    drawPath(path = arrow, color = StarColour)
}
