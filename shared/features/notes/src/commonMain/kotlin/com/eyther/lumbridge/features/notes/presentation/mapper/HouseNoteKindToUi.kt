package com.eyther.lumbridge.features.notes.presentation.mapper

import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.notes_kind_bins
import com.eyther.lumbridge.features.notes.generated.resources.notes_kind_contact
import com.eyther.lumbridge.features.notes.generated.resources.notes_kind_key
import com.eyther.lumbridge.features.notes.generated.resources.notes_kind_other
import com.eyther.lumbridge.features.notes.generated.resources.notes_kind_wifi
import org.jetbrains.compose.resources.StringResource

internal fun HouseNoteKindDomain.label(): StringResource =
    when (this) {
        HouseNoteKindDomain.WIFI -> Res.string.notes_kind_wifi
        HouseNoteKindDomain.CONTACT -> Res.string.notes_kind_contact
        HouseNoteKindDomain.KEY -> Res.string.notes_kind_key
        HouseNoteKindDomain.BINS -> Res.string.notes_kind_bins
        HouseNoteKindDomain.OTHER -> Res.string.notes_kind_other
    }

internal fun HouseNoteKindDomain.glyph(): Glyph =
    when (this) {
        HouseNoteKindDomain.WIFI -> Glyph.WIFI
        HouseNoteKindDomain.CONTACT -> Glyph.WRENCH
        HouseNoteKindDomain.KEY -> Glyph.KEY
        HouseNoteKindDomain.BINS -> Glyph.LEAF
        HouseNoteKindDomain.OTHER -> Glyph.DOCUMENT
    }

internal fun HouseNoteKindDomain.tone(): LoomTone =
    when (this) {
        HouseNoteKindDomain.WIFI -> LoomTone.MINT
        HouseNoteKindDomain.CONTACT -> LoomTone.PEACH
        HouseNoteKindDomain.KEY -> LoomTone.LILAC
        HouseNoteKindDomain.BINS -> LoomTone.SAGE
        HouseNoteKindDomain.OTHER -> LoomTone.SKY
    }
