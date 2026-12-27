package com.eyther.lumbridge.app.navigation.model.sheet

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

@Stable
internal sealed interface SavingsSheets : BottomSheetType {
    @Stable data object Entry : SavingsSheets

    @Stable data object Month : SavingsSheets

    @Stable data object Date : SavingsSheets
}
