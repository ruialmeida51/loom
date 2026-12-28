package com.eyther.lumbridge.games.hub.presentation.navigation.model.sheet

import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

internal sealed interface GamesSheets : BottomSheetType {
    data object Sound : GamesSheets
}
