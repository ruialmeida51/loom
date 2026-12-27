package com.eyther.lumbridge.games.duststorm.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.duststorm.domain.model.StormHeroDomain
import com.eyther.lumbridge.games.duststorm.domain.model.StormSaveDomain
import com.eyther.lumbridge.games.duststorm.domain.model.find
import com.eyther.lumbridge.games.duststorm.generated.resources.Res
import com.eyther.lumbridge.games.duststorm.generated.resources.who_goes
import com.eyther.lumbridge.games.duststorm.presentation.board.sprite
import com.eyther.lumbridge.games.duststorm.presentation.components.StormPicture
import com.eyther.lumbridge.games.duststorm.presentation.components.StormRow
import com.eyther.lumbridge.games.duststorm.presentation.components.rememberStormSprites
import com.eyther.lumbridge.games.duststorm.presentation.text.doesText
import com.eyther.lumbridge.games.duststorm.presentation.text.lockedText
import com.eyther.lumbridge.games.duststorm.presentation.text.nameText
import com.eyther.lumbridge.games.duststorm.presentation.viewmodel.contracts.StormHostViewModelContract
import org.jetbrains.compose.resources.stringResource

@Composable
fun StormHeroesScreen(viewModel: StormHostViewModelContract, onBack: () -> Unit) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    StormHeroesInnerScreen(
        save = state.save,
        sprites = rememberStormSprites(),
        onBack = onBack,
        onHero = { hero ->
            viewModel.onHero(hero)
            onBack()
        },
    )
}

@Composable
private fun StormHeroesInnerScreen(
    save: StormSaveDomain?,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onHero: (hero: StormHeroDomain) -> Unit,
) {
    if (save == null || sprites == null) return
    GameScaffold(title = stringResource(Res.string.who_goes), onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("storm_heroes")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            for (hero in StormHeroDomain.entries) {
                val found = save.has(hero)
                StormRow(
                    title = stringResource(hero.nameText),
                    text = lockedText(find = hero.find, save = save)
                        ?: stringResource(hero.doesText),
                    marked = hero == save.hero,
                    enabled = found,
                    onClick = { onHero(hero) },
                    picture = {
                        StormPicture(sprites = sprites, name = hero.sprite, found = found)
                    },
                )
            }
        }
    }
}
