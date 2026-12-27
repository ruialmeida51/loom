package com.eyther.lumbridge.games.upstairs.presentation.board

import androidx.compose.foundation.layout.size
import com.eyther.lumbridge.games.upstairs.domain.climb.rule
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeroDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WaxDomain

// The names that drawings have on the game's sheet.
internal val CharmDomain.picture: String get() = "charm_${name.lowercase()}"

internal val TreatDomain.picture: String get() = "treat_${name.lowercase()}"

internal val HeroDomain.picture: String get() = "hero_${name.lowercase()}"

internal val AlterationDomain.picture: String get() = "alteration_${name.lowercase()}"

internal val WaxDomain.picture: String get() = "wax_${name.lowercase()}"

internal val StickerDomain.picture: String get() = "sticker_${name.lowercase()}"

internal val StairDomain.picture: String
    get() = rule?.let { "rule_${it.name.lowercase()}" } ?: "guard_${guard.name.lowercase()}"

internal val ParcelDomain.picture: String
    get() = "parcel_${kind.name.lowercase()}_${size.name.lowercase()}"

internal val UnlockDomain.picture: String get() = charm?.picture ?: hero?.picture ?: "candle"

internal const val LESSON_PICTURE = "lesson"
