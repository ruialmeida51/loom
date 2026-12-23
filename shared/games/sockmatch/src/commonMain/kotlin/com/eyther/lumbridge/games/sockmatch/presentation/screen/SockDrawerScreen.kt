package com.eyther.lumbridge.games.sockmatch.presentation.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.sockmatch.domain.SockTuning
import com.eyther.lumbridge.games.sockmatch.domain.model.SockKindDomain
import com.eyther.lumbridge.games.sockmatch.domain.model.SockProgressDomain
import com.eyther.lumbridge.games.sockmatch.generated.resources.Res
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer_count
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer_stranger
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer_text
import com.eyther.lumbridge.games.sockmatch.generated.resources.drawer_unseen
import com.eyther.lumbridge.games.sockmatch.generated.resources.sets_folded
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawSock
import com.eyther.lumbridge.games.sockmatch.presentation.board.drawUnknownSock
import com.eyther.lumbridge.games.sockmatch.presentation.text.nameText
import com.eyther.lumbridge.games.sockmatch.presentation.viewmodel.contracts.SockMatchScreenViewModelContract
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun SockDrawerScreen(
    viewModel: SockMatchScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    SockDrawerInnerScreen(progress = state.progress, sprites = sprites, onBack = onBack)
}

@Composable
private fun SockDrawerInnerScreen(
    progress: SockProgressDomain,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    if (sprites == null) return
    GamePage(
        modifier = Modifier.testTag("sock_drawer_page"),
        title = stringResource(Res.string.drawer),
        text = stringResource(Res.string.drawer_text),
        onBack = onBack,
    ) {
        for (kind in SockKindDomain.entries) {
            KindRow(
                kind = kind,
                folded = progress.drawer[kind] ?: 0,
                named = progress.isNamed(kind),
                sprites = sprites,
            )
        }
    }
}

@Composable
private fun KindRow(kind: SockKindDomain, folded: Int, named: Boolean, sprites: SpriteSheet) {
    val shadow = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
    GameRow(
        title = stringResource(
            when {
                named -> kind.nameText
                folded > 0 -> Res.string.drawer_stranger
                else -> Res.string.drawer_unseen
            },
        ),
        text = if (named) {
            pluralStringResource(Res.plurals.sets_folded, folded, folded)
        } else {
            stringResource(Res.string.drawer_count, folded, SockTuning.FOLDS_FOR_A_NAME)
        },
    ) { modifier ->
        SpriteImage(modifier = modifier, span = 52f) { middle ->
            if (folded > 0) {
                drawSock(sprites = sprites, kind = kind, at = middle, scale = 1.05f)
            } else {
                drawUnknownSock(sprites = sprites, at = middle, colour = shadow)
            }
        }
    }
}
