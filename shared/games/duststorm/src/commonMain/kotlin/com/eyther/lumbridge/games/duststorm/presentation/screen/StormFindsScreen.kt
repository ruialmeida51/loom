package com.eyther.lumbridge.games.duststorm.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormFindDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormWeaponDomain
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.finds
import com.eyther.lumbridge.games.duststorm.generated.resources.how_to_evolve
import com.eyther.lumbridge.games.duststorm.generated.resources.not_evolved
import com.eyther.lumbridge.games.duststorm.generated.resources.yours
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.components.StormPicture
import com.eyther.lumbridge.games.duststorm.presentation.components.StormRow
import com.eyther.lumbridge.games.duststorm.presentation.components.WeaponPicture
import com.eyther.lumbridge.games.duststorm.presentation.components.rememberStormSprites
import com.eyther.lumbridge.games.duststorm.presentation.text.deedText
import com.eyther.lumbridge.games.duststorm.presentation.text.evolvedText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormScreenViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun StormFindsScreen(viewModel: StormScreenViewModelContract, onBack: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StormFindsInnerScreen(save = state.save, sprites = rememberStormSprites(), onBack = onBack)
}

private const val WHOLE = 100

@Composable
private fun StormFindsInnerScreen(
    save: StormSaveDomain?,
    sprites: SpriteSheet?,
    onBack: () -> Unit,
) {
    if (save == null || sprites == null) return
    GameScaffold(title = stringResource(Res.string.finds), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("storm_finds")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            for (find in StormFindDomain.entries) {
                val found = save.has(find)
                StormRow(
                    title = stringResource(find.nameText),
                    text = stringResource(find.deedText),
                    trailing = {
                        Text(
                            text = if (found) {
                                stringResource(Res.string.yours)
                            } else {
                                "${(save.part(find) * WHOLE).toInt()}%"
                            },
                            style = MaterialTheme.typography.titleSmall,
                        )
                    },
                    picture = {
                        StormPicture(sprites = sprites, name = find.sprite, found = found)
                    },
                )
            }
            for (weapon in StormWeaponDomain.entries) {
                val evolved = weapon in save.evolved
                val name = stringResource(weapon.nameText)
                StormRow(
                    title = stringResource(
                        if (evolved) weapon.evolvedText else Res.string.not_evolved,
                    ),
                    text = stringResource(
                        Res.string.how_to_evolve,
                        name,
                        stringResource(weapon.mate.nameText),
                    ),
                    picture = {
                        WeaponPicture(
                            sprites = sprites,
                            weapon = weapon,
                            evolved = evolved,
                            found = evolved,
                        )
                    },
                )
            }
        }
    }
}
