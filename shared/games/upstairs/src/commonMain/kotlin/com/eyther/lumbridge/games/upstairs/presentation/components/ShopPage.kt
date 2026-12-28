package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.alterationPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.lessonPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.lookPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.climb.treatPrice
import com.eyther.lumbridge.games.upstairs.domain.model.CharmOfferDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.for_sale
import com.eyther.lumbridge.games.upstairs.generated.resources.free
import com.eyther.lumbridge.games.upstairs.generated.resources.go_up
import com.eyther.lumbridge.games.upstairs.generated.resources.hint_shop
import com.eyther.lumbridge.games.upstairs.generated.resources.look_again
import com.eyther.lumbridge.games.upstairs.generated.resources.look_free
import com.eyther.lumbridge.games.upstairs.generated.resources.parcels_title
import com.eyther.lumbridge.games.upstairs.generated.resources.practise_tag
import com.eyther.lumbridge.games.upstairs.generated.resources.shop
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_1
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_2
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_3
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_4
import com.eyther.lumbridge.games.upstairs.generated.resources.small_things
import com.eyther.lumbridge.games.upstairs.generated.resources.sold_out
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.LESSON_PICTURE
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.charmTag
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource


// The rows fall one after the other. The higher, the later.
private const val SMALL_THINGS_FALL = 2
private const val LARGE_THINGS_FALL = 3

/** The ghost's table between two stairs. */
@Composable
internal fun ShopPage(
    climb: ClimbDomain,
    shop: ShopDomain,
    hinted: Boolean,
    sprites: PixelSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
) {
    val lines = listOf(
        Res.string.shop_1,
        Res.string.shop_2,
        Res.string.shop_3,
        Res.string.shop_4,
    )
    HousePage(
        modifier = Modifier.testTag("stairs_shop"),
        sprites = sprites,
        centred = false,
        actions = {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_look_again"),
                text = if (climb.lookPrice == 0) {
                    stringResource(Res.string.look_free)
                } else {
                    stringResource(Res.string.look_again, climb.lookPrice)
                },
                enabled = climb.canPay(climb.lookPrice),
                onClick = actions.onLookAgain,
            )
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_go_up"),
                text = stringResource(Res.string.go_up),
                onClick = actions.onGoUp,
            )
        },
    ) {
        ClimbHeader(
            title = stringResource(Res.string.shop),
            text = stringResource(lines[climb.stair % lines.size]),
            buttons = climb.buttons,
            sprites = sprites,
            onLeave = actions.onLeave,
        )
        HouseHeading(stringResource(Res.string.for_sale))
        if (hinted) HouseNote(stringResource(Res.string.hint_shop))
        TableOfCharms(climb = climb, charms = shop.charms, sprites = sprites, onOpened = onOpened)
        HouseHeading(stringResource(Res.string.small_things))
        SmallThings(climb = climb, shop = shop, sprites = sprites, onOpened = onOpened)
        HouseHeading(stringResource(Res.string.parcels_title))
        LargeThings(climb = climb, shop = shop, sprites = sprites, onOpened = onOpened)
        Belongings(climb = climb, sprites = sprites, actions = actions, onOpened = onOpened)
    }
}

@Composable
private fun TableOfCharms(
    climb: ClimbDomain,
    charms: List<CharmOfferDomain>,
    sprites: PixelSheet,
    onOpened: (opened: Opened) -> Unit,
) {
    if (charms.isEmpty()) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.sold_out),
            style = MaterialTheme.typography.bodyMedium,
        )
        return
    }
    Tiles {
        charms.forEachIndexed { index, offer ->
            val price = climb.price(offer)
            SaleTile(
                key = offer.charm.name,
                order = index,
                name = stringResource(offer.charm.words.name),
                tag = charmTag(offer.charm),
                price = price,
                affordable = climb.canPay(price),
                sprites = sprites,
                onClick = { onOpened(Opened.CharmForSale(offer)) },
            ) {
                CharmPicture(
                    charm = offer.charm,
                    finish = offer.finish,
                    stickers = offer.stickers,
                    sprites = sprites,
                )
            }
        }
    }
}

@Composable
private fun SmallThings(
    climb: ClimbDomain,
    shop: ShopDomain,
    sprites: PixelSheet,
    onOpened: (opened: Opened) -> Unit,
) = Tiles {
    for (treat in shop.treats) {
        val name = stringResource(treat.words.name)
        SaleTile(
            key = treat.name,
            order = SMALL_THINGS_FALL,
            name = name,
            tag = name,
            price = climb.treatPrice,
            affordable = climb.canPay(climb.treatPrice),
            sprites = sprites,
            onClick = { onOpened(Opened.TreatForSale(treat)) },
        ) { TilePicture(name = treat.picture, sprites = sprites) }
    }
    for (kind in shop.lessons) {
        val tag = stringResource(
            Res.string.practise_tag,
            stringResource(kind.nameText),
            climb.level(kind) + 1,
        )
        SaleTile(
            key = kind.name,
            order = SMALL_THINGS_FALL,
            name = tag,
            tag = tag,
            price = climb.lessonPrice,
            affordable = climb.canPay(climb.lessonPrice),
            sprites = sprites,
            onClick = { onOpened(Opened.Lesson(kind)) },
        ) { TilePicture(name = LESSON_PICTURE, sprites = sprites) }
    }
}

@Composable
private fun LargeThings(
    climb: ClimbDomain,
    shop: ShopDomain,
    sprites: PixelSheet,
    onOpened: (opened: Opened) -> Unit,
) = Tiles {
    for (parcel in shop.parcels) {
        val name = stringResource(parcel.kind.words.name)
        val price = climb.price(parcel)
        SaleTile(
            key = "${parcel.kind.name}_${parcel.size.name}",
            order = LARGE_THINGS_FALL,
            name = name,
            tag = name,
            price = price,
            affordable = climb.canPay(price),
            sprites = sprites,
            onClick = { onOpened(Opened.Parcel(parcel)) },
        ) { TilePicture(name = parcel.picture, sprites = sprites) }
    }
    for (alteration in climb.onSale) {
        val name = stringResource(alteration.words.name)
        SaleTile(
            key = alteration.name,
            order = LARGE_THINGS_FALL,
            name = name,
            tag = name,
            price = climb.alterationPrice,
            affordable = climb.canPay(climb.alterationPrice),
            sprites = sprites,
            onClick = { onOpened(Opened.Alteration(alteration)) },
        ) { TilePicture(name = alteration.picture, sprites = sprites) }
    }
}

@Composable
private fun Tiles(content: @Composable RowScope.() -> Unit) = Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    content = content,
)

@Composable
private fun RowScope.SaleTile(
    key: String,
    order: Int,
    name: String,
    tag: String,
    price: Int,
    affordable: Boolean,
    sprites: PixelSheet,
    onClick: () -> Unit,
    picture: @Composable () -> Unit,
) {
    val cost = pluralStringResource(Res.plurals.buttons, price, price)
    val spoken = if (tag == name) name else stringResource(Res.string.charm_spoken, name, tag)
    // Something new is a new tile, and falls onto the table like the rest.
    key(key) {
        PictureTile(
            modifier = Modifier
                .weight(weight = 1f, fill = false)
                .dropIn(order)
                .testTag("stairs_sale_${key.lowercase()}"),
            tag = tag,
            spoken = stringResource(Res.string.charm_spoken, spoken, cost),
            onClick = onClick,
            end = {
                Row(
                    modifier = Modifier.alpha(if (affordable) 1f else 0.45f),
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (price == 0) {
                        Text(
                            text = stringResource(Res.string.free),
                            style = MaterialTheme.typography.titleSmall,
                            color = Gold,
                        )
                    } else {
                        ButtonPicture(modifier = Modifier.size(14.dp), sprites = sprites)
                        Text(text = price.toString(), style = MaterialTheme.typography.titleSmall)
                    }
                }
            },
            picture = picture,
        )
    }
}
