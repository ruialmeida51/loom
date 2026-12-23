package com.eyther.lumbridge.games.tidyup.presentation.screen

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
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.tidyup.domain.model.FindDomain
import com.eyther.lumbridge.games.tidyup.generated.resources.Res
import com.eyther.lumbridge.games.tidyup.generated.resources.find_somewhere
import com.eyther.lumbridge.games.tidyup.generated.resources.find_unknown
import com.eyther.lumbridge.games.tidyup.generated.resources.finds
import com.eyther.lumbridge.games.tidyup.generated.resources.finds_text
import com.eyther.lumbridge.games.tidyup.presentation.text.isText
import com.eyther.lumbridge.games.tidyup.presentation.text.nameText
import com.eyther.lumbridge.games.tidyup.presentation.viewmodel.contracts.TidyUpScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun TidyFindsScreen(
    viewModel: TidyUpScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    TidyFindsInnerScreen(finds = state.progress.finds, sprites = sprites, onBack = onBack)
}

@Composable
private fun TidyFindsInnerScreen(
    finds: Set<FindDomain>,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    if (sprites == null) return
    val shadow = MaterialTheme.colorScheme.onSurface
    GamePage(
        modifier = Modifier.testTag("tidy_finds_page"),
        title = stringResource(Res.string.finds),
        text = stringResource(Res.string.finds_text),
        onBack = onBack,
    ) {
        for (find in FindDomain.entries) {
            val found = find in finds
            GameRow(
                title = stringResource(if (found) find.nameText else Res.string.find_unknown),
                text = stringResource(if (found) find.isText else Res.string.find_somewhere),
            ) { modifier ->
                SpriteImage(modifier = modifier, span = 52f) { middle ->
                    drawSprite(
                        sprite = sprites["find_${find.name.lowercase()}"],
                        at = middle,
                        alpha = if (found) 1f else 0.15f,
                        tint = if (found) null else shadow,
                    )
                }
            }
        }
    }
}
