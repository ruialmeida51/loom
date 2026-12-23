package com.eyther.lumbridge.games.tidyup.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.tidyup.domain.TidyTuning
import com.eyther.lumbridge.games.tidyup.domain.model.FindDomain
import com.eyther.lumbridge.games.tidyup.domain.model.RoomDomain
import com.eyther.lumbridge.games.tidyup.domain.model.TidyProgressDomain
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.generated.resources.carry_on
import com.eyther.lumbridge.games.tidyup.generated.resources.cupboard
import com.eyther.lumbridge.games.tidyup.generated.resources.finds
import com.eyther.lumbridge.games.tidyup.generated.resources.finds_of
import com.eyther.lumbridge.games.tidyup.generated.resources.front_text
import com.eyther.lumbridge.games.tidyup.generated.resources.put_right
import com.eyther.lumbridge.games.tidyup.generated.resources.put_right_count
import com.eyther.lumbridge.games.tidyup.generated.resources.title
import com.eyther.lumbridge.games.tidyup.generated.resources.wall
import com.eyther.lumbridge.games.tidyup.generated.resources.wall_closed
import com.eyther.lumbridge.games.tidyup.generated.resources.wall_length
import com.eyther.lumbridge.games.tidyup.generated.resources.wall_text
import com.eyther.lumbridge.games.tidyup.presentation.components.ParlourPicture
import com.eyther.lumbridge.games.tidyup.presentation.theme.InkColour
import com.eyther.lumbridge.games.tidyup.presentation.theme.colours
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpScreenViewModelContract
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpState
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun TidyFrontScreen(
    viewModel: TidyUpScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onCupboard: () -> Unit,
    onFinds: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    TidyFrontInnerScreen(
        state = state,
        sprites = sprites,
        onBack = onBack,
        onOpened = { wall ->
            viewModel.onOpened(wall)
            onCupboard()
        },
        onFinds = onFinds,
    )
}

@Composable
private fun TidyFrontInnerScreen(
    state: TidyUpState,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onOpened: (wall: Boolean) -> Unit,
    onFinds: () -> Unit,
) {
    if (!state.ready || sprites == null) return
    val progress = state.progress
    GamePage(
        modifier = Modifier.testTag("tidy_front"),
        title = stringResource(Res.string.title),
        text = stringResource(Res.string.front_text),
        onBack = onBack,
        picture = { modifier -> ParlourPicture(modifier = modifier, sprites = sprites) },
        buttons = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("tidy_open"),
                text = if (progress.cupboard == null) {
                    stringResource(Res.string.cupboard, progress.nextCupboard)
                } else {
                    stringResource(Res.string.carry_on)
                },
                onClick = { onOpened(false) },
            )
        },
    ) {
        WallRow(progress = progress, onClick = { onOpened(true) })
        GameRow(
            modifier = Modifier.testTag("tidy_finds"),
            title = stringResource(Res.string.finds),
            text = stringResource(
                Res.string.finds_of,
                progress.finds.size,
                FindDomain.entries.size,
            ),
            onClick = onFinds,
        ) { modifier ->
            SpriteImage(modifier = modifier, span = 52f) { middle ->
                drawSprite(sprite = sprites["find_key"], at = middle)
            }
        }
        if (progress.thingsPutRight > 0) {
            GameRow(
                title = stringResource(Res.string.put_right),
                text = stringResource(Res.string.put_right_count, progress.thingsPutRight),
            )
        }
    }
}

@Composable
private fun WallRow(progress: TidyProgressDomain, onClick: () -> Unit) {
    val length = progress.wallLength
    GameRow(
        modifier = Modifier.testTag("tidy_wall"),
        title = stringResource(Res.string.wall),
        text = when {
            !progress.wallOpen ->
                stringResource(Res.string.wall_closed, TidyTuning.WALL_OPENS_AFTER)
            length > 0 -> pluralStringResource(Res.plurals.wall_length, length, length)
            else -> stringResource(Res.string.wall_text)
        },
        enabled = progress.wallOpen,
        onClick = onClick,
    ) { modifier ->
        SpriteImage(modifier = modifier, span = 52f) { middle -> drawThreeCupboards(middle) }
    }
}

private fun DrawScope.drawThreeCupboards(middle: Offset) {
    listOf(RoomDomain.STUDY, RoomDomain.WITCH, RoomDomain.ARCADE).forEachIndexed { index, room ->
        val corner = middle + Offset(x = index * 17f - 24.5f, y = -19f)
        drawRoundRect(
            color = room.colours.edge,
            topLeft = corner,
            size = Size(width = 15f, height = 38f),
            cornerRadius = CornerRadius(2f),
        )
        drawRoundRect(
            color = InkColour,
            topLeft = corner,
            size = Size(width = 15f, height = 38f),
            cornerRadius = CornerRadius(2f),
            style = Stroke(width = 2f),
        )
        drawCircle(
            color = Color(0xFFF2C14E),
            radius = 1.6f,
            center = corner + Offset(x = 11f, y = 20f),
        )
    }
}
