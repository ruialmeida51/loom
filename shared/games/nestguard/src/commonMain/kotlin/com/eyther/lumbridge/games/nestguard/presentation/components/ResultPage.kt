package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomTonalButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameFact
import com.eyther.lumbridge.games.common.presentation.components.GameResults
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.battle.NestResult
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.best_waves
import com.eyther.lumbridge.games.nestguard.generated.resources.how_it_ends
import com.eyther.lumbridge.games.nestguard.generated.resources.lives_kept
import com.eyther.lumbridge.games.nestguard.generated.resources.lost_text
import com.eyther.lumbridge.games.nestguard.generated.resources.lost_title
import com.eyther.lumbridge.games.nestguard.generated.resources.new_best
import com.eyther.lumbridge.games.nestguard.generated.resources.next_level
import com.eyther.lumbridge.games.nestguard.generated.resources.play_again
import com.eyther.lumbridge.games.nestguard.generated.resources.stairs_over
import com.eyther.lumbridge.games.nestguard.generated.resources.stars_won
import com.eyther.lumbridge.games.nestguard.generated.resources.to_rooms
import com.eyther.lumbridge.games.nestguard.generated.resources.took
import com.eyther.lumbridge.games.nestguard.generated.resources.waves_held
import com.eyther.lumbridge.games.nestguard.generated.resources.won_text
import com.eyther.lumbridge.games.nestguard.generated.resources.won_title
import org.jetbrains.compose.resources.stringResource

/** How a round went. */
@Composable
internal fun ResultPage(
    place: PlaceDomain,
    result: NestResult,
    lives: Int,
    bestWaves: Int,
    newBest: Boolean,
    sprites: SpriteSheet,
    onNext: () -> Unit,
    onAgain: () -> Unit,
    onLeave: () -> Unit,
) {
    val level = when (place) {
        is PlaceDomain.Level -> place.level
        is PlaceDomain.Stairs -> null
    }
    val took = GameFact(
        value = result.seconds.toInt().minutesAndSeconds(),
        label = stringResource(Res.string.took),
    )
    GameResults(
        modifier = Modifier.testTag("nest_result"),
        title = stringResource(
            when {
                level == null && newBest -> Res.string.new_best
                result.won -> Res.string.won_title
                else -> Res.string.lost_title
            },
        ),
        text = stringResource(
            when {
                level == null -> Res.string.stairs_over
                result.won -> Res.string.won_text
                else -> Res.string.lost_text
            },
        ),
        facts = when {
            level == null -> listOf(
                GameFact(
                    value = result.wavesHeld.toString(),
                    label = stringResource(Res.string.waves_held),
                ),
                GameFact(
                    value = bestWaves.toString(),
                    label = stringResource(Res.string.best_waves),
                ),
            )
            result.won -> listOf(
                GameFact(value = lives.toString(), label = stringResource(Res.string.lives_kept)),
                took,
            )
            else -> listOf(
                GameFact(
                    value = result.wavesHeld.toString(),
                    label = stringResource(Res.string.waves_held),
                ),
                took,
            )
        },
    ) {
        if (level != null && result.won) {
            WonStars(stars = result.stars, sprites = sprites)
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("nest_next_level"),
                text = stringResource(
                    if (level.next == null) Res.string.how_it_ends else Res.string.next_level,
                ),
                onClick = onNext,
            )
        }
        AfterwardsButtons(again = !result.won, onAgain = onAgain, onLeave = onLeave)
    }
}

/** @param again is the main thing to do now. */
@Composable
private fun AfterwardsButtons(again: Boolean, onAgain: () -> Unit, onLeave: () -> Unit) {
    val text = stringResource(Res.string.play_again)
    val modifier = Modifier.fillMaxWidth().testTag("nest_again")
    if (again) {
        LoomButton(modifier = modifier, text = text, onClick = onAgain)
    } else {
        LoomTonalButton(modifier = modifier, text = text, onClick = onAgain)
    }
    LoomTonalButton(
        modifier = Modifier.fillMaxWidth().testTag("nest_to_rooms"),
        text = stringResource(Res.string.to_rooms),
        onClick = onLeave,
    )
}

@Composable
private fun WonStars(stars: Int, sprites: SpriteSheet) {
    val label = stringResource(Res.string.stars_won, stars)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = LoomSpacing.small)
            .clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(NestTuning.MOST_STARS) { index ->
            SpriteImage(
                modifier = Modifier.size(if (index == 1) 84.dp else 68.dp),
                span = STAR_SPAN,
            ) { middle ->
                val sprite = if (index < stars) "star" else "star_empty"
                drawSprite(sprite = sprites[sprite], at = middle)
            }
        }
    }
}

private fun Int.minutesAndSeconds(): String =
    "${this / 60}:${(this % 60).toString().padStart(length = 2, padChar = '0')}"
