package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.hasPlace
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.climb.worth
import com.eyther.lumbridge.games.upstairs.domain.climb.worthNow
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FinishDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StickerDomain
import com.eyther.lumbridge.games.upstairs.domain.rules
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_owned
import com.eyther.lumbridge.games.upstairs.generated.resources.faded
import com.eyther.lumbridge.games.upstairs.generated.resources.move_hint
import com.eyther.lumbridge.games.upstairs.generated.resources.move_left
import com.eyther.lumbridge.games.upstairs.generated.resources.move_right
import com.eyther.lumbridge.games.upstairs.generated.resources.order_matters
import com.eyther.lumbridge.games.upstairs.generated.resources.places_full
import com.eyther.lumbridge.games.upstairs.generated.resources.rarity_common
import com.eyther.lumbridge.games.upstairs.generated.resources.rarity_odd
import com.eyther.lumbridge.games.upstairs.generated.resources.rarity_rare
import com.eyther.lumbridge.games.upstairs.generated.resources.rarity_uncommon
import com.eyther.lumbridge.games.upstairs.generated.resources.right_now
import com.eyther.lumbridge.games.upstairs.generated.resources.sell
import com.eyther.lumbridge.games.upstairs.generated.resources.stairs_left
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.colour
import com.eyther.lumbridge.games.upstairs.presentation.text.charmDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.wholeGain
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val SheetPicture = 72.dp

/** A charm of one's own: what it does, what it comes to now, and where it lies. */
@Composable
internal fun CharmSheet(
    climb: ClimbDomain,
    charm: CharmDomain,
    sprites: PixelSheet,
    actions: ClimbActions,
    onClose: () -> Unit,
) {
    val place = climb.charms.indexOfFirst { it.charm == charm }
    val owned = climb.charms.getOrNull(place) ?: return
    val now = climb.worthNow(owned)
    CharmHouseSheet(
        offer = CharmOfferDomain(
            charm = charm,
            finish = owned.finish,
            stickers = owned.stickers,
        ),
        sprites = sprites,
        onClose = onClose,
        buttons = {
            Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
                LoomSecondaryButton(
                    modifier = Modifier.weight(1f).testTag("stairs_move_left"),
                    text = stringResource(Res.string.move_left),
                    enabled = place > 0,
                    onClick = { actions.onMove(charm, -1) },
                )
                LoomSecondaryButton(
                    modifier = Modifier.weight(1f).testTag("stairs_move_right"),
                    text = stringResource(Res.string.move_right),
                    enabled = place < climb.charms.lastIndex,
                    onClick = { actions.onMove(charm, 1) },
                )
            }
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_sell"),
                text = stringResource(Res.string.sell, owned.worth),
                enabled = !owned.isStuck,
                onClick = {
                    onClose()
                    actions.onSell(charm)
                },
            )
        },
    ) {
        if (StickerDomain.FADING in owned.stickers) {
            SheetText(
                text = if (owned.isFaded) {
                    stringResource(Res.string.faded)
                } else {
                    stringResource(Res.string.stairs_left, owned.stairsLeft)
                },
                colour = Gold,
            )
        }
        if (now != null) {
            SheetText(text = stringResource(Res.string.right_now, wholeGain(now)), colour = Gold)
        }
        SheetText(
            text = stringResource(Res.string.order_matters),
            colour = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SheetText(
            text = stringResource(Res.string.move_hint),
            colour = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One on the ghost's table. */
@Composable
internal fun CharmForSaleSheet(
    climb: ClimbDomain,
    offer: CharmOfferDomain,
    sprites: PixelSheet,
    onBuy: (offer: CharmOfferDomain) -> Unit,
    onClose: () -> Unit,
) = CharmHouseSheet(
    offer = offer,
    sprites = sprites,
    onClose = onClose,
    buttons = {
        BuyButton(
            price = climb.price(offer),
            affordable = climb.canPay(climb.price(offer)),
            refusal = when {
                climb.has(offer.charm) -> stringResource(Res.string.charm_owned)
                climb.hasPlace(offer) -> null
                else -> stringResource(Res.string.places_full)
            },
            onBuy = {
                onClose()
                onBuy(offer)
            },
        )
    },
)

@Composable
private fun CharmHouseSheet(
    offer: CharmOfferDomain,
    sprites: PixelSheet,
    onClose: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit = {},
) = HouseSheet(
    title = stringResource(offer.charm.words.name),
    onClose = onClose,
    picture = {
        CharmPicture(
            modifier = Modifier.width(SheetPicture),
            charm = offer.charm,
            finish = offer.finish,
            stickers = offer.stickers,
            sprites = sprites,
        )
    },
    label = stringResource(offer.charm.rules.rarity.text),
    labelColour = offer.charm.rules.rarity.colour,
    buttons = buttons,
) {
    CharmWords(charm = offer.charm, finish = offer.finish, stickers = offer.stickers)
    content()
}

/** What a charm does, how it is finished and what is wrong with it. */
@Composable
internal fun CharmWords(
    charm: CharmDomain,
    finish: FinishDomain?,
    stickers: Set<StickerDomain>,
) {
    SheetText(charmDoes(charm))
    if (finish != null) NamedText(finish.words)
    for (sticker in stickers) NamedText(sticker.words)
}

private val RarityDomain.text: StringResource
    get() = when (this) {
        RarityDomain.COMMON -> Res.string.rarity_common
        RarityDomain.UNCOMMON -> Res.string.rarity_uncommon
        RarityDomain.RARE -> Res.string.rarity_rare
        RarityDomain.ODD -> Res.string.rarity_odd
    }
