package com.eyther.lumbridge.games.nestguard.presentation.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.fixes
import com.eyther.lumbridge.games.nestguard.generated.resources.fixes_text
import com.eyther.lumbridge.games.nestguard.generated.resources.take_stars_back
import com.eyther.lumbridge.games.nestguard.presentation.components.UpgradeRow
import com.eyther.lumbridge.games.nestguard.presentation.viewmodel.contracts.NestGuardScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun UpgradesScreen(
    viewModel: NestGuardScreenViewModelContract,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val progress = state.progress
    if (progress == null || sprites == null) return
    GamePage(
        modifier = Modifier.testTag("nest_upgrades_content"),
        title = stringResource(Res.string.fixes),
        text = stringResource(Res.string.fixes_text, progress.starsLeft),
        onBack = onBack,
    ) {
        for (upgrade in UpgradeDomain.entries) {
            val price = progress.price(upgrade)
            UpgradeRow(
                upgrade = upgrade,
                rank = progress.rank(upgrade),
                price = price,
                affordable = price != null && price <= progress.starsLeft,
                sprites = sprites,
                onBuy = { viewModel.onUpgrade(upgrade) },
            )
        }
        if (progress.upgrades.isNotEmpty()) {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("nest_stars_back"),
                text = stringResource(Res.string.take_stars_back),
                onClick = viewModel::onStarsTakenBack,
            )
        }
    }
}
