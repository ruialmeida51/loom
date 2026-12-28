package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.fish_count
import com.eyther.lumbridge.games.catrunner.generated.resources.front_text
import com.eyther.lumbridge.games.catrunner.generated.resources.play_level
import com.eyther.lumbridge.games.catrunner.generated.resources.shop
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_affordable
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_row
import com.eyther.lumbridge.games.catrunner.generated.resources.title
import com.eyther.lumbridge.games.catrunner.presentation.board.spriteName
import com.eyther.lumbridge.games.catrunner.presentation.components.LevelPicker
import com.eyther.lumbridge.games.catrunner.presentation.components.RoofPicture
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerHostViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CatFrontScreen(
    viewModel: CatRunnerHostViewModelContract,
    sheet: PixelSheet?,
    onBack: () -> Unit,
    onRun: () -> Unit,
    onShop: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    if (!state.ready) return
    CatFrontInnerScreen(
        progress = state.progress,
        sheet = sheet,
        onBack = onBack,
        onLevel = viewModel::onLevel,
        onRun = {
            viewModel.onStarted()
            onRun()
        },
        onShop = onShop,
    )
}

@Composable
private fun CatFrontInnerScreen(
    progress: CatProgressDomain,
    sheet: PixelSheet?,
    onBack: () -> Unit,
    onLevel: (level: Int) -> Unit,
    onRun: () -> Unit,
    onShop: () -> Unit,
) {
    if (sheet == null) return
    GamePage(
        modifier = Modifier.testTag("cat_front"),
        title = stringResource(Res.string.title),
        text = stringResource(Res.string.front_text),
        onBack = onBack,
        actions = { Purse(progress.fish) },
        picture = { modifier ->
            RoofPicture(modifier = modifier, sheet = sheet, progress = progress)
        },
        buttons = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("cat_run"),
                text = stringResource(Res.string.play_level, progress.level),
                onClick = onRun,
            )
        },
    ) {
        LevelPicker(progress = progress, sheet = sheet, onLevel = onLevel)
        GameRow(
            modifier = Modifier.testTag("cat_shop"),
            title = stringResource(Res.string.shop),
            text = stringResource(
                if (progress.canBuy) Res.string.shop_affordable else Res.string.shop_row,
            ),
            marked = progress.canBuy,
            onClick = onShop,
        ) { modifier ->
            SpriteImage(modifier = modifier, span = 34f) { middle ->
                drawPixels(
                    sheet = sheet,
                    sprite = sheet[PowerDomain.MAGNET.spriteName],
                    at = middle,
                    scale = 1f,
                )
            }
        }
    }
}

@Composable
internal fun Purse(fish: Int) = Text(
    modifier = Modifier.padding(end = LoomSpacing.content),
    text = pluralStringResource(Res.plurals.fish_count, fish, fish),
    style = MaterialTheme.typography.titleSmall,
)
