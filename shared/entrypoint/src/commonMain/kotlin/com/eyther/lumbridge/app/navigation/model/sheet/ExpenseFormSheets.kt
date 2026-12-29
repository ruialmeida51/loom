package com.eyther.lumbridge.app.navigation.model.sheet

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

@Stable
internal sealed interface ExpenseFormSheets : BottomSheetType {
    @Stable data object Date : ExpenseFormSheets

    @Stable data object BoughtItems : ExpenseFormSheets

    @Stable data class Split(val amountMinor: Long) : ExpenseFormSheets
}
