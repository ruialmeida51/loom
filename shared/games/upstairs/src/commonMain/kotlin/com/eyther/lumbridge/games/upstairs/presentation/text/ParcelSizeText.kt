package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.ParcelSizeDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_size_huge
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_size_large
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_size_small
import org.jetbrains.compose.resources.StringResource

internal val ParcelSizeDomain.nameText: StringResource
    get() = when (this) {
        ParcelSizeDomain.SMALL -> Res.string.parcel_size_small
        ParcelSizeDomain.LARGE -> Res.string.parcel_size_large
        ParcelSizeDomain.HUGE -> Res.string.parcel_size_huge
    }
