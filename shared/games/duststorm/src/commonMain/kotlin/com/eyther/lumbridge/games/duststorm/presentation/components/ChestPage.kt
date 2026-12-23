package com.eyther.lumbridge.games.duststorm.presentation.components

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.duststorm.domain.model.StormNightDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormPickDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.chest_close
import com.eyther.lumbridge.games.duststorm.generated.resources.chest_many
import com.eyther.lumbridge.games.duststorm.generated.resources.chest_one
import com.eyther.lumbridge.games.duststorm.generated.resources.show_all
import com.eyther.lumbridge.games.duststorm.presentation.board.NightCream
import com.eyther.lumbridge.games.duststorm.presentation.board.NightGold
import com.eyther.lumbridge.games.duststorm.presentation.board.drawRays
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import kotlin.math.sin
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val LID_OPENS = 700L
private const val NEXT_THING = 420L
private const val MANY = 3
private const val NANOS = 1_000_000_000f
private val PictureHeight = 220.dp
private val ChestArea = PlayArea(top = -110f, bottom = 70f)
private val ChestPlace = Offset(x = 195f, y = -20f)

/** The things come out one after the other. A tap is enough to see them all. */
@Composable
internal fun ChestPage(
    things: List<StormPickDomain>,
    tonight: StormNightDomain,
    sprites: SpriteSheet,
    onClosed: () -> Unit,
) {
    var shown by remember(things) { mutableIntStateOf(0) }
    LaunchedEffect(things) {
        delay(LID_OPENS)
        while (shown < things.size) {
            shown++
            delay(NEXT_THING)
        }
    }
    val everything = shown >= things.size
    StormPanel(
        modifier = Modifier.testTag("storm_chest"),
        top = {
            ChestPicture(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PictureHeight)
                    .clickable(
                        onClickLabel = stringResource(Res.string.show_all),
                        interactionSource = null,
                        indication = null,
                        onClick = { shown = things.size },
                    ),
                open = shown > 0,
                sprites = sprites,
            )
        },
        title = when {
            shown == 0 -> ""
            things.size > 1 ->
                pluralStringResource(Res.plurals.chest_many, things.size, things.size)
            else -> stringResource(Res.string.chest_one)
        },
        footer = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("storm_chest_close"),
                text = stringResource(Res.string.chest_close),
                enabled = everything,
                onClick = onClosed,
            )
        },
    ) {
        for (thing in things.take(shown)) {
            if (things.size > MANY && thing !is StormPickDomain.Evolve) {
                ShortPickRow(pick = thing, tonight = tonight, sprites = sprites)
            } else {
                PickRow(pick = thing, tonight = tonight, sprites = sprites, offered = false)
            }
        }
    }
}

@Composable
private fun ChestPicture(open: Boolean, sprites: SpriteSheet, modifier: Modifier = Modifier) {
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withInfiniteAnimationFrameNanos { it }
        while (true) withInfiniteAnimationFrameNanos { seconds = (it - start) / NANOS }
    }
    BoardPicture(modifier = modifier, playArea = ChestArea) {
        drawRays(
            at = ChestPlace,
            reach = 88f,
            seconds = seconds * 2,
            colour = NightGold.copy(alpha = 0.22f),
        )
        drawRays(
            at = ChestPlace,
            reach = 60f,
            seconds = -seconds * 3,
            colour = NightCream.copy(alpha = 0.22f),
        )
        drawSprite(
            sprite = sprites[if (open) "chest_open" else "chest"],
            at = ChestPlace + Offset(x = if (open) 0f else sin(seconds * 60) * 3 * seconds, y = 0f),
            scale = 2.1f,
        )
    }
}
