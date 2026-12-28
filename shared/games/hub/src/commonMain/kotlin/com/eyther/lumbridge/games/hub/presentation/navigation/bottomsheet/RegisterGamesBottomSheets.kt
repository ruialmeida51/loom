package com.eyther.lumbridge.games.hub.presentation.navigation.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetController
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.games.hub.presentation.components.bottomsheet.SoundBottomSheet
import com.eyther.lumbridge.games.hub.presentation.navigation.model.sheet.GamesSheets
import com.eyther.lumbridge.games.hub.presentation.viewmodel.contracts.GamesHostViewModelContract

@Composable
internal fun RegisterGamesBottomSheets(
    controller: BottomSheetController,
    viewModel: GamesHostViewModelContract,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    controller.registerBottomSheet<GamesSheets.Sound> {
        SoundBottomSheet(volumes = state.volumes, onChanged = viewModel::onVolumesChanged)
    }
}
