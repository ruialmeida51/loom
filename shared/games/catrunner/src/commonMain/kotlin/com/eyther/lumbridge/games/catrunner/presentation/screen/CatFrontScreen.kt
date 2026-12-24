package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.charges
import com.eyther.lumbridge.games.catrunner.generated.resources.charges_count
import com.eyther.lumbridge.games.catrunner.generated.resources.fish_count
import com.eyther.lumbridge.games.catrunner.generated.resources.front_text
import com.eyther.lumbridge.games.catrunner.generated.resources.furthest
import com.eyther.lumbridge.games.catrunner.generated.resources.metres_short
import com.eyther.lumbridge.games.catrunner.generated.resources.run
import com.eyther.lumbridge.games.catrunner.generated.resources.shop
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_affordable
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_row
import com.eyther.lumbridge.games.catrunner.generated.resources.title
import com.eyther.lumbridge.games.catrunner.presentation.board.PowerBadge
import com.eyther.lumbridge.games.catrunner.presentation.components.RoofPicture
import com.eyther.lumbridge.games.catrunner.presentation.text.text
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerScreenViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CatFrontScreen(
    viewModel: CatRunnerScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onRun: () -> Unit,
    onShop: () -> Unit,
    onCharges: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    if (!state.ready) return
    CatFrontInnerScreen(
        progress = state.progress,
        sprites = sprites,
        onBack = onBack,
        onRun = {
            viewModel.onStarted()
            onRun()
        },
        onShop = onShop,
        onCharges = onCharges,
    )
}

@Composable
private fun CatFrontInnerScreen(
    progress: CatProgressDomain,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
    onRun: () -> Unit,
    onShop: () -> Unit,
    onCharges: () -> Unit,
) {
    if (sprites == null) return
    val badge = remember(sprites) { PowerBadge(sprites) }
    GamePage(
        modifier = Modifier.testTag("cat_front"),
        title = stringResource(Res.string.title),
        text = stringResource(Res.string.front_text),
        onBack = onBack,
        actions = { Purse(progress.fish) },
        picture = { modifier ->
            RoofPicture(
                modifier = modifier,
                sprites = sprites,
                runner = progress.runner,
                worn = progress.worn,
            )
        },
        buttons = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("cat_run"),
                text = stringResource(Res.string.run),
                onClick = onRun,
            )
        },
    ) {
        GameRow(
            modifier = Modifier.testTag("cat_shop"),
            title = stringResource(Res.string.shop),
            text = stringResource(
                if (progress.canBuy) Res.string.shop_affordable else Res.string.shop_row,
            ),
            marked = progress.canBuy,
            onClick = onShop,
        ) { modifier ->
            SpriteImage(modifier = modifier, span = 44f) { middle ->
                with(badge) { draw(power = PowerDomain.MAGNET, at = middle, radius = 17f) }
            }
        }
        for (mission in progress.missions) {
            GameRow(
                title = mission.text(),
                text = pluralStringResource(Res.plurals.fish_count, mission.pay, mission.pay),
            )
        }
        GameRow(
            modifier = Modifier.testTag("cat_charges"),
            title = stringResource(Res.string.charges),
            text = stringResource(Res.string.charges_count, progress.loot.values.sum()),
            onClick = onCharges,
        ) { modifier ->
            SpriteImage(modifier = modifier, span = 44f) { middle ->
                drawSprite(
                    sprite = sprites["loot_urn"],
                    at = middle + Offset(x = 0f, y = 15f),
                )
            }
        }
        if (progress.best > 0) {
            GameRow(
                title = stringResource(Res.string.furthest),
                text = stringResource(Res.string.metres_short, progress.best),
            )
        }
    }
}

@Composable
internal fun Purse(fish: Int) = Text(
    modifier = Modifier.padding(end = LoomSpacing.content),
    text = pluralStringResource(Res.plurals.fish_count, fish, fish),
    style = MaterialTheme.typography.titleSmall,
)
