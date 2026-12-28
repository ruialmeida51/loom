package com.eyther.lumbridge.games.hub.presentation.navigation.model

import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

sealed interface GamesSheets : BottomSheetType {
    data object Sound : GamesSheets
}
