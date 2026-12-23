package com.eyther.lumbridge.games.quietcolours.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.viewmodel.LoomViewModel
import kotlinx.coroutines.flow.StateFlow

abstract class GalleryScreenViewModelContract : LoomViewModel() {
    abstract val state: StateFlow<GalleryState>
}
