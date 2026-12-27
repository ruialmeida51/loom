package com.eyther.lumbridge.games.duststorm.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormUpgradeDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.full
import com.eyther.lumbridge.games.duststorm.generated.resources.shop
import com.eyther.lumbridge.games.duststorm.generated.resources.shop_text
import com.eyther.lumbridge.games.duststorm.generated.resources.take_back
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.components.ButtonCount
import com.eyther.lumbridge.games.duststorm.presentation.components.StormPicture
import com.eyther.lumbridge.games.duststorm.presentation.components.StormRow
import com.eyther.lumbridge.games.duststorm.presentation.components.rememberStormSprites
import com.eyther.lumbridge.games.duststorm.presentation.text.doesText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun StormShopScreen(viewModel: StormHostViewModelContract, onBack: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StormShopInnerScreen(
        save = state.save,
        sprites = rememberStormSprites(),
        onBack = onBack,
        onUpgrade = viewModel::onUpgrade,
        onTakenBack = viewModel::onUpgradesTakenBack,
    )
}

@Composable
private fun StormShopInnerScreen(
    save: StormSaveDomain?,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onUpgrade: (upgrade: StormUpgradeDomain) -> Unit,
    onTakenBack: () -> Unit,
) {
    if (save == null || sprites == null) return
    GameScaffold(
        title = stringResource(Res.string.shop),
        onBack = onBack,
        actions = {
            ButtonCount(
                modifier = Modifier.padding(end = LoomSpacing.content),
                sprites = sprites,
                buttons = save.buttons,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("storm_shop")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            Text(
                modifier = Modifier.padding(bottom = LoomSpacing.small),
                text = stringResource(Res.string.shop_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            for (upgrade in StormUpgradeDomain.entries) {
                UpgradeRow(
                    upgrade = upgrade,
                    save = save,
                    sprites = sprites,
                    onUpgrade = { onUpgrade(upgrade) },
                )
            }
            if (save.upgrades.isNotEmpty()) {
                LoomSecondaryButton(
                    modifier = Modifier.fillMaxWidth().padding(top = LoomSpacing.small),
                    text = stringResource(Res.string.take_back),
                    onClick = onTakenBack,
                )
            }
        }
    }
}

@Composable
private fun UpgradeRow(
    upgrade: StormUpgradeDomain,
    save: StormSaveDomain,
    sprites: PixelSheet,
    onUpgrade: () -> Unit,
) {
    val cost = save.cost(upgrade)
    StormRow(
        title = stringResource(upgrade.nameText),
        text = stringResource(upgrade.doesText),
        pips = save.upgrade(upgrade) to upgrade.most,
        enabled = cost != null && cost <= save.buttons,
        onClick = onUpgrade,
        picture = { StormPicture(sprites = sprites, name = upgrade.sprite) },
        trailing = {
            if (cost == null) {
                Text(
                    text = stringResource(Res.string.full),
                    style = MaterialTheme.typography.titleSmall,
                )
            } else {
                ButtonCount(sprites = sprites, buttons = cost)
            }
        },
    )
}
