package com.eyther.lumbridge.core.presentation.components.bottomsheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

/** Opens the [sheet] a ViewModel asks for, and closes it once it asks for none. */
@Composable
fun HandleBottomSheet(controller: BottomSheetController, sheet: BottomSheetType?) {
    LaunchedEffect(sheet) {
        if (sheet == null) controller.hideBottomSheet()
        else controller.showBottomSheet(sheet)
    }
}
