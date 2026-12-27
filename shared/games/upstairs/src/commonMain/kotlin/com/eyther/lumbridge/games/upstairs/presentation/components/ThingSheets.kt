package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.alterationPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.model.AlterationDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.alteration_kind
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_holds
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

/** Building work that is for sale. */
@Composable
internal fun AlterationSheet(
    climb: ClimbDomain,
    alteration: AlterationDomain,
    sprites: PixelSheet,
    onBuy: (alteration: AlterationDomain) -> Unit,
    onClose: () -> Unit,
) = HouseSheet(
    title = stringResource(alteration.words.name),
    onClose = onClose,
    picture = {
        TilePicture(
            modifier = Modifier.width(SheetPicture),
            name = alteration.picture,
            sprites = sprites,
        )
    },
    label = stringResource(Res.string.alteration_kind),
    labelColour = MaterialTheme.colorScheme.onSurfaceVariant,
    buttons = {
        BuyButton(
            price = climb.alterationPrice,
            affordable = climb.canPay(climb.alterationPrice),
            refusal = null,
            onBuy = {
                onClose()
                onBuy(alteration)
            },
        )
    },
) { SheetText(stringResource(alteration.words.does)) }

/** A parcel that is for sale. */
@Composable
internal fun ParcelSheet(
    climb: ClimbDomain,
    parcel: ParcelDomain,
    sprites: PixelSheet,
    onBuy: (parcel: ParcelDomain) -> Unit,
    onClose: () -> Unit,
) = HouseSheet(
    title = stringResource(parcel.kind.words.name),
    onClose = onClose,
    picture = {
        PixelPicture(
            modifier = Modifier.size(SheetPicture),
            name = parcel.picture,
            sprites = sprites,
        )
    },
    label = stringResource(parcel.size.nameText),
    labelColour = MaterialTheme.colorScheme.onSurfaceVariant,
    buttons = {
        BuyButton(
            price = climb.price(parcel),
            affordable = climb.canPay(climb.price(parcel)),
            refusal = null,
            onBuy = {
                onClose()
                onBuy(parcel)
            },
        )
    },
) {
    SheetText(stringResource(Res.string.parcel_holds, parcel.inside, parcel.size.kept))
    SheetText(stringResource(parcel.kind.words.does))
}
