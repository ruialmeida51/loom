package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.here
import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.see_hands
import com.eyther.lumbridge.games.upstairs.generated.resources.sort
import com.eyther.lumbridge.games.upstairs.generated.resources.stair
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.ruleDoes
import com.eyther.lumbridge.games.upstairs.presentation.viewmodel.contracts.CountingGlance
import org.jetbrains.compose.resources.stringResource

private val GuardMargin = 52.dp
private val LowestForTwo = 100.dp

/** The half of the board that says how the stair is going. */
@Composable
internal fun StairPart(
    climb: ClimbDomain,
    counting: CountingGlance?,
    hurt: Float,
    sprites: SpriteSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stair = climb.here
    val score = if (hurt > 0 && counting != null) {
        climb.score + counting.counted.score
    } else {
        climb.score
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        ClimbHeader(
            title = stringResource(Res.string.stair, stair.number),
            text = stringResource(stair.nameText),
            buttons = climb.buttons,
            sprites = sprites,
            onLeave = actions.onLeave,
        )
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            // Beside each other where two of them under each other would not fit.
            val low = maxHeight < LowestForTwo
            GuardPicture(
                modifier = Modifier.fillMaxSize().padding(horizontal = GuardMargin),
                stair = stair,
                hurt = hurt,
                sprites = sprites,
            )
            ScoreBurst(modifier = Modifier.fillMaxSize(), part = hurt)
            Two(modifier = Modifier.align(Alignment.TopStart), beside = low) {
                BoardButton(
                    modifier = Modifier.testTag("stairs_hands"),
                    label = stringResource(Res.string.see_hands),
                    glyph = Glyph.DOCUMENT,
                    onClick = { onOpened(Opened.Hands) },
                )
                BoardButton(
                    modifier = Modifier.testTag("stairs_sort"),
                    label = stringResource(Res.string.sort),
                    glyph = Glyph.SHUFFLE,
                    onClick = actions.onSort,
                )
            }
            Two(modifier = Modifier.align(Alignment.TopEnd), beside = low) {
                repeat(StairsTuning.TREAT_PLACES) { place ->
                    TreatPocket(
                        treat = climb.treats.getOrNull(place),
                        sprites = sprites,
                        onOpened = { onOpened(Opened.Treat(it)) },
                    )
                }
            }
        }
        climb.rule?.let { rule ->
            Text(
                modifier = Modifier.testTag("stairs_rule"),
                text = ruleDoes(rule = rule, ignored = climb.ignored),
                style = MaterialTheme.typography.titleSmall,
                color = Gold,
                textAlign = TextAlign.Center,
            )
        }
        TargetBar(score = score, target = stair.target)
        CharmShelf(
            climb = climb,
            gains = counting?.charmGains.orEmpty(),
            sprites = sprites,
            onOpened = { onOpened(Opened.Charm(it.charm)) },
        )
    }
}

@Composable
private fun Two(beside: Boolean, modifier: Modifier, content: @Composable () -> Unit) = FlowRow(
    modifier = modifier,
    maxItemsInEachRow = if (beside) 2 else 1,
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
) { content() }

@Composable
private fun BoardButton(
    label: String,
    glyph: Glyph,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = FloatingControl(modifier = modifier, label = label, onClick = onClick) {
    LoomIcon(modifier = Modifier.size(20.dp), glyph = glyph, decorative = true)
}
