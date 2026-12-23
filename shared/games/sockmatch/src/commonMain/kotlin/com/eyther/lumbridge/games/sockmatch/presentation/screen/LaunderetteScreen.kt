package com.eyther.lumbridge.games.sockmatch.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.things_only_look
import com.eyther.lumbridge.games.sockmatch.generated.resources.things_title
import com.eyther.lumbridge.games.sockmatch.generated.resources.yours
import com.eyther.lumbridge.games.sockmatch.presentation.components.ButtonCount
import com.eyther.lumbridge.games.sockmatch.presentation.text.isText
import com.eyther.lumbridge.games.sockmatch.presentation.text.nameText
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun LaunderetteScreen(
    viewModel: SockMatchScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    LaunderetteInnerScreen(
        progress = state.progress,
        sprites = sprites,
        onBack = onBack,
        onBought = viewModel::onBought,
    )
}

@Composable
private fun LaunderetteInnerScreen(
    progress: SockProgressDomain,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onBought: (thing: LaunderetteThingDomain) -> Unit,
) {
    if (sprites == null) return
    GamePage(
        modifier = Modifier.testTag("sock_things_page"),
        title = stringResource(Res.string.things_title),
        text = stringResource(Res.string.things_only_look),
        onBack = onBack,
        actions = { ButtonCount(sprites = sprites, buttons = progress.buttons) },
    ) {
        for (thing in LaunderetteThingDomain.entries) {
            val owned = thing in progress.things
            GameRow(
                title = stringResource(thing.nameText),
                text = stringResource(thing.isText),
                end = if (owned) stringResource(Res.string.yours) else thing.price.toString(),
                enabled = owned || progress.buttons >= thing.price,
                onClick = if (owned) null else ({ onBought(thing) }),
            ) { modifier ->
                SpriteImage(modifier = modifier, span = thing.span) { middle ->
                    drawSprite(
                        sprite = sprites["thing_${thing.name.lowercase()}"],
                        at = middle + Offset(x = 0f, y = thing.lowered),
                    )
                }
            }
        }
    }
}

// How much of the board its picture shows, and how far down from the middle it sits.
private val LaunderetteThingDomain.span: Float
    get() = when (this) {
        LaunderetteThingDomain.FERN -> 112f
        LaunderetteThingDomain.RADIO, LaunderetteThingDomain.NEON_SIGN -> 64f
        LaunderetteThingDomain.MIRROR_BALL -> 40f
        LaunderetteThingDomain.MOON -> 72f
    }

private val LaunderetteThingDomain.lowered: Float
    get() = when (this) {
        LaunderetteThingDomain.FERN -> 6f
        LaunderetteThingDomain.RADIO -> 10f
        LaunderetteThingDomain.NEON_SIGN, LaunderetteThingDomain.MIRROR_BALL,
        LaunderetteThingDomain.MOON -> 0f
    }
