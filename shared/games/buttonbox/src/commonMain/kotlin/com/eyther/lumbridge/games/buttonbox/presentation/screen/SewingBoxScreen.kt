package com.eyther.lumbridge.games.buttonbox.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.title
import com.eyther.lumbridge.games.buttonbox.presentation.components.BottomlessCard
import com.eyther.lumbridge.games.buttonbox.presentation.components.DrawerCard
import com.eyther.lumbridge.games.buttonbox.presentation.components.KeepsakesCard
import com.eyther.lumbridge.games.buttonbox.presentation.components.RoomsView
import com.eyther.lumbridge.games.buttonbox.presentation.components.rememberBoxSprites
import com.eyther.lumbridge.games.buttonbox.presentation.viewmodel.contracts.ButtonBoxHostViewModelContract
import com.eyther.lumbridge.games.common.presentation.components.GameScaffold
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.stringResource

@Composable
fun SewingBoxScreen(
    viewModel: ButtonBoxHostViewModelContract,
    onBack: () -> Unit,
    onDrawer: () -> Unit,
    onBottomless: () -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    SewingBoxInnerScreen(
        save = state.save,
        sprites = rememberBoxSprites(),
        onBack = onBack,
        onDrawer = onDrawer,
        onBottomless = onBottomless,
    )
}

@Composable
private fun SewingBoxInnerScreen(
    save: BoxSaveDomain?,
    sprites: PixelSheet?,
    onBack: () -> Unit,
    onDrawer: () -> Unit,
    onBottomless: () -> Unit,
) {
    var keepsake by rememberSaveable { mutableStateOf<KeepsakeDomain?>(null) }
    GameScaffold(title = stringResource(Res.string.title), onBack = onBack) { padding ->
        if (save == null || sprites == null) return@GameScaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .testTag("button_box")
                .padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            RoomsView(rooms = save.rooms, back = save.shop)
            DrawerCard(save = save, sprites = sprites, onDrawer = onDrawer)
            BottomlessCard(save = save, onBottomless = onBottomless)
            KeepsakesCard(
                found = save.keepsakes,
                chosen = keepsake,
                sprites = sprites,
                onKeepsake = { keepsake = it },
            )
        }
    }
}
