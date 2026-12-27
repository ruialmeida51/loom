package com.eyther.lumbridge.games.sockmatch.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.sockmatch.domain.model.LaunderetteThingDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.things_only_look
import com.eyther.lumbridge.games.sockmatch.generated.resources.things_title
import com.eyther.lumbridge.games.sockmatch.generated.resources.yours
import com.eyther.lumbridge.games.sockmatch.presentation.board.sprite
import com.eyther.lumbridge.games.sockmatch.presentation.components.ButtonCount
import com.eyther.lumbridge.games.sockmatch.presentation.text.isText
import com.eyther.lumbridge.games.sockmatch.presentation.text.nameText
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchHostViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun LaunderetteScreen(
    viewModel: SockMatchHostViewModelContract,
    sprites: PixelSheet?,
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
    sprites: PixelSheet?,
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
                PixelPicture(modifier = modifier, name = thing.sprite, sprites = sprites)
            }
        }
    }
}
