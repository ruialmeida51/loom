package com.eyther.lumbridge.core.presentation.components.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

/** Material owns sheet/IME insets here; feature content only supplies fields and actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetLayout(
    controller: BottomSheetController,
    dismissEnabled: Boolean = true,
    onDismissed: () -> Unit,
    content: @Composable () -> Unit,
) {
    val requestedSheet by controller.currentSheet
    var displayedSheet by remember { mutableStateOf<BottomSheetType?>(null) }
    val canDismiss by rememberUpdatedState(dismissEnabled)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { target -> target != SheetValue.Hidden || canDismiss },
    )
    LaunchedEffect(requestedSheet) {
        if (displayedSheet != requestedSheet) {
            if (displayedSheet != null) sheetState.hide()
            displayedSheet = requestedSheet
        }
    }
    LaunchedEffect(displayedSheet) {
        if (displayedSheet != null) sheetState.show()
    }
    Box(modifier = Modifier.fillMaxSize()) {
        content()
        displayedSheet?.let { sheet ->
            key(sheet) {
                ModalBottomSheet(
                    modifier = Modifier.testTag("modal_sheet"),
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge.copy(
                        bottomStart = ZeroCornerSize,
                        bottomEnd = ZeroCornerSize,
                    ),
                    dragHandle = { SheetHandle() },
                    onDismissRequest = {
                        controller.hideBottomSheet()
                        onDismissed()
                    },
                    properties = ModalBottomSheetProperties(
                        shouldDismissOnBackPress = dismissEnabled,
                        shouldDismissOnClickOutside = dismissEnabled,
                    ),
                ) {
                    controller.registry[sheet::class]?.invoke(sheet)
                }
            }
        }
    }
}

@Composable
private fun SheetHandle() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 18.dp)
            .size(width = 40.dp, height = 4.dp)
            .background(color = MaterialTheme.colorScheme.outline, shape = CircleShape),
    )
}
