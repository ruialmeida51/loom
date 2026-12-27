package com.eyther.lumbridge.games.catrunner.presentation.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.charge_unknown
import com.eyther.lumbridge.games.catrunner.generated.resources.charges
import com.eyther.lumbridge.games.catrunner.generated.resources.charges_text
import com.eyther.lumbridge.games.catrunner.generated.resources.not_yet
import com.eyther.lumbridge.games.catrunner.presentation.board.spriteName
import com.eyther.lumbridge.games.catrunner.presentation.text.countText
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.catrunner.presentation.viewmodel.contracts.CatRunnerHostViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.GamePage
import com.eyther.lumbridge.games.common.presentation.components.GameRow
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChargeSheetScreen(
    viewModel: CatRunnerHostViewModelContract,
    sheet: PixelSheet?,
    onBack: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    ChargeSheetInnerScreen(loot = state.progress.loot, sheet = sheet, onBack = onBack)
}

@Composable
private fun ChargeSheetInnerScreen(
    loot: Map<LootDomain, Int>,
    sheet: PixelSheet?,
    onBack: () -> Unit,
) {
    if (sheet == null) return
    GamePage(
        modifier = Modifier.testTag("cat_charges_page"),
        title = stringResource(Res.string.charges),
        text = stringResource(Res.string.charges_text),
        onBack = onBack,
    ) {
        for (item in LootDomain.entries) {
            val count = loot[item] ?: 0
            GameRow(
                title = if (count == 0) {
                    stringResource(Res.string.charge_unknown)
                } else {
                    pluralStringResource(item.countText, count, count)
                },
                text = stringResource(if (count == 0) Res.string.not_yet else item.nameText),
            ) { modifier ->
                SpriteImage(modifier = modifier, span = 30f) { middle ->
                    drawPixels(
                        sheet = sheet,
                        sprite = sheet[item.spriteName],
                        at = middle + Offset(x = 0f, y = 13f),
                        scale = 1f,
                        alpha = if (count == 0) 0.3f else 1f,
                    )
                }
            }
        }
    }
}
