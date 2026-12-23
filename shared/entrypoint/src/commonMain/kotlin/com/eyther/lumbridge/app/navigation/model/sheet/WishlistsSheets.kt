package com.eyther.lumbridge.app.navigation.model.sheet

import androidx.compose.runtime.Stable
import com.eyther.lumbridge.core.presentation.components.bottomsheet.model.BottomSheetType

@Stable
internal sealed interface WishlistsSheets : BottomSheetType {
    @Stable data object Birthday : WishlistsSheets

    @Stable data object Wish : WishlistsSheets

    @Stable data object Received : WishlistsSheets

    @Stable data object Visibility : WishlistsSheets

    @Stable data object Part : WishlistsSheets

    @Stable data object Idea : WishlistsSheets

    @Stable data object SharedIdeas : WishlistsSheets
}
