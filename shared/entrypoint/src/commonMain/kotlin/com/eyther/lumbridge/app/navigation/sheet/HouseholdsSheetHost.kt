package com.eyther.lumbridge.app.navigation.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.eyther.lumbridge.app.navigation.model.sheet.HouseholdsSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.HouseholdDomain
import com.eyther.lumbridge.features.household.presentation.components.bottomsheet.HouseholdsBottomSheet
import com.eyther.lumbridge.features.household.presentation.model.HouseholdChoiceUi
import kotlinx.collections.immutable.ImmutableList

/** The household chooser, over whichever tab the name was tapped on. */
@Composable
internal fun HouseholdsSheetHost(
    visible: Boolean,
    choices: ImmutableList<HouseholdChoiceUi>,
    currentHouseholdId: String?,
    loading: Boolean,
    error: TextResource?,
    onSelect: (household: HouseholdDomain) -> Unit,
    onCreate: () -> Unit,
    onJoin: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val controller = rememberBottomSheetController()
    LaunchedEffect(visible) {
        if (visible) controller.showBottomSheet(HouseholdsSheets.Chooser)
        else controller.hideBottomSheet()
    }
    controller.registerBottomSheet<HouseholdsSheets.Chooser> {
        HouseholdsBottomSheet(
            choices = choices,
            currentHouseholdId = currentHouseholdId,
            loading = loading,
            error = error,
            onSelect = onSelect,
            onCreate = onCreate,
            onJoin = onJoin,
            onRetry = onRetry,
            onDismissError = onDismissError,
        )
    }
    BottomSheetLayout(
        controller = controller,
        dismissEnabled = true,
        onDismissed = onDismiss,
        content = content,
    )
}
