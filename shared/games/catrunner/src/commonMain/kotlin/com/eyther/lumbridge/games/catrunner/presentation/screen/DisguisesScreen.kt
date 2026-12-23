package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.disguises
import com.eyther.lumbridge.games.catrunner.generated.resources.disguises_text
import com.eyther.lumbridge.games.catrunner.generated.resources.wear
import com.eyther.lumbridge.games.catrunner.generated.resources.worn
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.text.isText
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerScreenViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import org.jetbrains.compose.resources.stringResource

@Composable
fun DisguisesScreen(
    viewModel: CatRunnerScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    DisguisesInnerScreen(
        progress = state.progress,
        sprites = sprites,
        onDisguise = viewModel::onDisguise,
        onBack = onBack,
    )
}

@Composable
private fun DisguisesInnerScreen(
    progress: CatProgressDomain,
    sprites: SpriteSheet?,
    onDisguise: (disguise: DisguiseDomain) -> Unit,
    onBack: () -> Unit,
) {
    if (sprites == null) return
    val cat = remember(sprites) { CatDrawing(sprites) }
    GamePage(
        modifier = Modifier.testTag("cat_disguises_page"),
        title = stringResource(Res.string.disguises),
        text = stringResource(Res.string.disguises_text),
        onBack = onBack,
        actions = { Purse(progress.fish) },
    ) {
        for (disguise in DisguiseDomain.entries) {
            val owned = disguise in progress.disguises
            val worn = disguise == progress.worn
            GameRow(
                modifier = Modifier.testTag("disguise_${disguise.name}"),
                title = stringResource(disguise.nameText),
                text = stringResource(disguise.isText),
                end = when {
                    worn -> stringResource(Res.string.worn)
                    owned -> stringResource(Res.string.wear)
                    else -> disguise.price.toString()
                },
                enabled = owned || progress.fish >= disguise.price,
                marked = worn,
                onClick = { onDisguise(disguise) },
            ) { modifier ->
                SpriteImage(modifier = modifier, span = 76f) { middle ->
                    with(cat) {
                        draw(
                            at = middle + Offset(x = -2f, y = 30f),
                            scale = 1.05f,
                            pose = CatPose(stride = 1f, worn = disguise),
                        )
                    }
                }
            }
        }
    }
}
