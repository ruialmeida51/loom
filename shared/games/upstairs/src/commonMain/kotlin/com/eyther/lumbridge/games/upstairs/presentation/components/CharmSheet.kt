package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.climb.worth
import com.eyther.lumbridge.games.upstairs.domain.climb.worthNow
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.GainDomain
import com.eyther.lumbridge.games.upstairs.domain.model.RarityDomain
import com.eyther.lumbridge.games.upstairs.domain.rules
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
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
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.colour
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.charmDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.wholeGain
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** A charm of one's own: what it does, what it comes to now, and where it lies. */
@Composable
internal fun CharmSheet(
    climb: ClimbDomain,
    charm: CharmDomain,
    sprites: SpriteSheet,
    actions: ClimbActions,
    onClose: () -> Unit,
) {
    val place = climb.charms.indexOfFirst { it.charm == charm }
    val owned = climb.charms.getOrNull(place) ?: return
    CharmWordsSheet(
        charm = charm,
        sprites = sprites,
        onClose = onClose,
        now = climb.worthNow(owned),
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
                onClick = {
                    onClose()
                    actions.onSell(charm)
                },
            )
        },
    ) {
        CharmShelf(climb = climb, sprites = sprites, onOpened = {})
        SheetText(
            text = stringResource(Res.string.order_matters),
            colour = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One on the ghost's table. */
@Composable
internal fun CharmForSaleSheet(
    climb: ClimbDomain,
    charm: CharmDomain,
    sprites: SpriteSheet,
    onBuy: (charm: CharmDomain) -> Unit,
    onClose: () -> Unit,
) = CharmWordsSheet(
    charm = charm,
    sprites = sprites,
    onClose = onClose,
    now = null,
    buttons = {
        BuyButton(
            price = charm.price,
            affordable = climb.canPay(charm.price),
            full = if (climb.charms.size < climb.places) {
                null
            } else {
                stringResource(Res.string.places_full)
            },
            onBuy = {
                onClose()
                onBuy(charm)
            },
        )
    },
)

/** @param now what one that changes comes to at this moment. */
@Composable
private fun CharmWordsSheet(
    charm: CharmDomain,
    sprites: SpriteSheet,
    now: GainDomain?,
    onClose: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit = {},
) = HouseSheet(
    title = stringResource(charm.words.name),
    onClose = onClose,
    picture = { DrawnPicture(sprites = sprites, picture = charm.picture) },
    label = stringResource(charm.rules.rarity.text),
    labelColour = charm.rules.rarity.colour,
    buttons = buttons,
) {
    SheetText(charmDoes(charm))
    if (now != null) {
        SheetText(text = stringResource(Res.string.right_now, wholeGain(now)), colour = Gold)
    }
    content()
}

private val RarityDomain.text: StringResource
    get() = when (this) {
        RarityDomain.COMMON -> Res.string.rarity_common
        RarityDomain.UNCOMMON -> Res.string.rarity_uncommon
        RarityDomain.RARE -> Res.string.rarity_rare
        RarityDomain.ODD -> Res.string.rarity_odd
    }
