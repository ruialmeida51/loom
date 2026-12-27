package com.eyther.lumbridge.games.upstairs.presentation.text

import com.eyther.lumbridge.games.upstairs.domain.model.ParcelKindDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_cards
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_cards_does
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_charms
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_charms_does
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_ghosts
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_ghosts_does
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_lessons
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_lessons_does
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_treats
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_treats_does

// What is wrapped, and what to do with it.
internal val ParcelKindDomain.words: Words
    get() = when (this) {
        ParcelKindDomain.CARDS -> Words(
            name = Res.string.parcel_cards,
            does = Res.string.parcel_cards_does,
        )
        ParcelKindDomain.TREATS -> Words(
            name = Res.string.parcel_treats,
            does = Res.string.parcel_treats_does,
        )
        ParcelKindDomain.LESSONS -> Words(
            name = Res.string.parcel_lessons,
            does = Res.string.parcel_lessons_does,
        )
        ParcelKindDomain.CHARMS -> Words(
            name = Res.string.parcel_charms,
            does = Res.string.parcel_charms_does,
        )
        ParcelKindDomain.GHOSTS -> Words(
            name = Res.string.parcel_ghosts,
            does = Res.string.parcel_ghosts_does,
        )
    }
