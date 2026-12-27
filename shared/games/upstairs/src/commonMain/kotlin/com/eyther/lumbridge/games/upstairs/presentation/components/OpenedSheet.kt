package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain

/** What was held or tapped, in its own words, and what can be done with it. */
@Composable
internal fun OpenedSheet(
    opened: Opened,
    climb: ClimbDomain,
    record: StairsRecordDomain,
    picked: Int,
    sprites: PixelSheet,
    actions: ClimbActions,
    onClose: () -> Unit,
) = when (opened) {
    is Opened.Card -> CardSheet(
        climb = climb,
        card = opened.card,
        sprites = sprites,
        onClose = onClose,
    )
    is Opened.Charm -> CharmSheet(
        climb = climb,
        charm = opened.charm,
        sprites = sprites,
        actions = actions,
        onClose = onClose,
    )
    is Opened.CharmForSale -> CharmForSaleSheet(
        climb = climb,
        offer = opened.offer,
        sprites = sprites,
        onBuy = actions.onBuyCharm,
        onClose = onClose,
    )
    is Opened.Treat -> TreatSheet(
        climb = climb,
        treat = opened.treat,
        picked = picked,
        sprites = sprites,
        onUse = actions.onUseTreat,
        onClose = onClose,
    )
    is Opened.TreatForSale -> TreatForSaleSheet(
        climb = climb,
        treat = opened.treat,
        sprites = sprites,
        onBuy = actions.onBuyTreat,
        onClose = onClose,
    )
    is Opened.Lesson -> LessonSheet(
        climb = climb,
        kind = opened.kind,
        sprites = sprites,
        onPractise = actions.onPractise,
        onClose = onClose,
    )
    is Opened.Parcel -> ParcelSheet(
        climb = climb,
        parcel = opened.parcel,
        sprites = sprites,
        onBuy = actions.onBuyParcel,
        onClose = onClose,
    )
    is Opened.Alteration -> AlterationSheet(
        climb = climb,
        alteration = opened.alteration,
        sprites = sprites,
        onBuy = actions.onBuyAlteration,
        onClose = onClose,
    )
    is Opened.Item -> ItemSheet(
        climb = climb,
        item = opened.item,
        picked = picked,
        sprites = sprites,
        onKeep = actions.onKeepItem,
        onClose = onClose,
    )
    is Opened.Hands -> HandsSheet(
        climb = climb,
        record = record,
        sprites = sprites,
        onQuick = actions.onQuick,
        onClose = onClose,
    )
}
