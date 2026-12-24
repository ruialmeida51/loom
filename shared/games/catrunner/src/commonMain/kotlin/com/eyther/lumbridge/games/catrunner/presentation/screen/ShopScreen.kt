package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.shop
import com.eyther.lumbridge.games.catrunner.generated.resources.shop_text
import com.eyther.lumbridge.games.catrunner.generated.resources.tab_disguises
import com.eyther.lumbridge.games.catrunner.generated.resources.tab_runners
import com.eyther.lumbridge.games.catrunner.generated.resources.tab_upgrades
import com.eyther.lumbridge.games.catrunner.presentation.components.DisguiseRow
import com.eyther.lumbridge.games.catrunner.presentation.components.RunnerRow
import com.eyther.lumbridge.games.catrunner.presentation.components.ShopTabs
import com.eyther.lumbridge.games.catrunner.presentation.components.UpgradeRow
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerScreenViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import org.jetbrains.compose.resources.stringResource

private enum class ShopShelf { UPGRADES, RUNNERS, DISGUISES }

@Composable
fun ShopScreen(
    viewModel: CatRunnerScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    ShopInnerScreen(
        progress = state.progress,
        sprites = sprites,
        onUpgrade = viewModel::onUpgrade,
        onRunner = viewModel::onRunner,
        onDisguise = viewModel::onDisguise,
        onBack = onBack,
    )
}

@Composable
private fun ShopInnerScreen(
    progress: CatProgressDomain,
    sprites: SpriteSheet?,
    onUpgrade: (upgrade: UpgradeDomain) -> Unit,
    onRunner: (runner: RunnerDomain) -> Unit,
    onDisguise: (disguise: DisguiseDomain) -> Unit,
    onBack: () -> Unit,
) {
    if (sprites == null) return
    var shelf by rememberSaveable { mutableStateOf(ShopShelf.UPGRADES) }
    GamePage(
        modifier = Modifier.testTag("cat_shop_page"),
        title = stringResource(Res.string.shop),
        text = stringResource(Res.string.shop_text),
        onBack = onBack,
        actions = { Purse(progress.fish) },
    ) {
        ShopTabs(
            tabs = listOf(
                SegmentedTab(stringResource(Res.string.tab_upgrades), tag = "cat_upgrades"),
                SegmentedTab(stringResource(Res.string.tab_runners), tag = "cat_runners"),
                SegmentedTab(stringResource(Res.string.tab_disguises), tag = "cat_disguises"),
            ),
            selectedIndex = shelf.ordinal,
            onSelect = { index -> shelf = ShopShelf.entries[index] },
        )
        when (shelf) {
            ShopShelf.UPGRADES -> for (upgrade in UpgradeDomain.entries) {
                UpgradeRow(upgrade, progress, sprites, onBuy = { onUpgrade(upgrade) })
            }
            ShopShelf.RUNNERS -> for (runner in RunnerDomain.entries) {
                RunnerRow(runner, progress, sprites, onRunner = { onRunner(runner) })
            }
            ShopShelf.DISGUISES -> for (disguise in DisguiseDomain.entries) {
                DisguiseRow(disguise, progress, sprites, onDisguise = { onDisguise(disguise) })
            }
        }
    }
}
