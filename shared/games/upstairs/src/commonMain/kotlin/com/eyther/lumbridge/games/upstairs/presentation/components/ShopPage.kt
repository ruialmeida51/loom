package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.climb.ahead
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.lookPrice
import com.eyther.lumbridge.games.upstairs.domain.climb.places
import com.eyther.lumbridge.games.upstairs.domain.climb.price
import com.eyther.lumbridge.games.upstairs.domain.model.CharmDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ShopDomain
import com.eyther.lumbridge.games.upstairs.domain.rules
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.for_sale
import com.eyther.lumbridge.games.upstairs.generated.resources.go_up
import com.eyther.lumbridge.games.upstairs.generated.resources.hint_shop
import com.eyther.lumbridge.games.upstairs.generated.resources.look_again
import com.eyther.lumbridge.games.upstairs.generated.resources.look_free
import com.eyther.lumbridge.games.upstairs.generated.resources.practise_tag
import com.eyther.lumbridge.games.upstairs.generated.resources.shop
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_1
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_2
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_3
import com.eyther.lumbridge.games.upstairs.generated.resources.shop_4
import com.eyther.lumbridge.games.upstairs.generated.resources.small_things
import com.eyther.lumbridge.games.upstairs.generated.resources.sold_out
import com.eyther.lumbridge.games.upstairs.generated.resources.your_charms
import com.eyther.lumbridge.games.upstairs.presentation.board.Gold
import com.eyther.lumbridge.games.upstairs.presentation.board.LessonPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import com.eyther.lumbridge.games.upstairs.presentation.board.colour
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.charmTag
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The ghost's table between two stairs. */
@Composable
internal fun ShopPage(
    climb: ClimbDomain,
    shop: ShopDomain,
    hinted: Boolean,
    sprites: SpriteSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
) {
    val lines = listOf(
        Res.string.shop_1,
        Res.string.shop_2,
        Res.string.shop_3,
        Res.string.shop_4,
    )
    val ahead = climb.ahead
    HousePage(
        modifier = Modifier.testTag("stairs_shop"),
        centred = false,
        actions = {
            NextStair(climb = climb, stair = ahead, sprites = sprites, onSneak = actions.onSneak)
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
        ShopHeading(
            stringResource(Res.string.your_charms, climb.charms.size, climb.places),
        )
        CharmShelf(
            climb = climb,
            sprites = sprites,
            onOpened = { onOpened(Opened.Charm(it.charm)) },
        )
        ShopHeading(stringResource(Res.string.for_sale))
        if (hinted) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Res.string.hint_shop),
                style = MaterialTheme.typography.labelLarge,
                color = Gold,
            )
        }
        CharmsForSale(
            climb = climb,
            charms = shop.charms,
            sprites = sprites,
            onOpened = { onOpened(Opened.CharmForSale(it)) },
        )
        ShopHeading(stringResource(Res.string.small_things))
        SmallThings(climb = climb, shop = shop, sprites = sprites, onOpened = onOpened)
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
    }
}

@Composable
private fun ShopHeading(text: String) = Text(
    modifier = Modifier.fillMaxWidth().semantics { heading() },
    text = text,
    style = MaterialTheme.typography.titleSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
private fun CharmsForSale(
    climb: ClimbDomain,
    charms: List<CharmDomain>,
    sprites: SpriteSheet,
    onOpened: (charm: CharmDomain) -> Unit,
) {
    if (charms.isEmpty()) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.sold_out),
            style = MaterialTheme.typography.bodyMedium,
        )
        return
    }
    TileRow(places = StairsTuning.CHARMS_FOR_SALE, taken = charms.size) {
        for (charm in charms) {
            val name = stringResource(charm.words.name)
            Tile(
                modifier = Modifier.testTag("stairs_sale_${charm.name.lowercase()}"),
                name = name,
                picture = charm.picture,
                tag = charmTag(charm),
                price = charm.price,
                affordable = climb.canPay(charm.price),
                edge = charm.rules.rarity.colour,
                sprites = sprites,
                onClick = { onOpened(charm) },
            )
        }
    }
}

@Composable
private fun SmallThings(
    climb: ClimbDomain,
    shop: ShopDomain,
    sprites: SpriteSheet,
    onOpened: (opened: Opened) -> Unit,
) {
    TileRow(
        places = StairsTuning.TREATS_FOR_SALE + StairsTuning.LESSONS_FOR_SALE,
        taken = shop.treats.size + shop.lessons.size,
    ) {
        for (treat in shop.treats) {
            val name = stringResource(treat.words.name)
            Tile(
                modifier = Modifier.testTag("stairs_sale_${treat.name.lowercase()}"),
                name = name,
                picture = treat.picture,
                tag = name,
                price = StairsTuning.TREAT_PRICE,
                affordable = climb.canPay(StairsTuning.TREAT_PRICE),
                sprites = sprites,
                onClick = { onOpened(Opened.TreatForSale(treat)) },
            )
        }
        for (kind in shop.lessons) {
            val tag = stringResource(
                Res.string.practise_tag,
                stringResource(kind.nameText),
                climb.level(kind) + 1,
            )
            Tile(
                modifier = Modifier.testTag("stairs_sale_${kind.name.lowercase()}"),
                name = tag,
                picture = LessonPicture,
                tag = tag,
                price = StairsTuning.LESSON_PRICE,
                affordable = climb.canPay(StairsTuning.LESSON_PRICE),
                sprites = sprites,
                onClick = { onOpened(Opened.Lesson(kind)) },
            )
        }
    }
}

/** Tiles of one size, with nothing where something was bought. */
@Composable
private fun TileRow(places: Int, taken: Int, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        content()
        repeat(places - taken) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun RowScope.Tile(
    name: String,
    picture: Picture,
    tag: String,
    price: Int,
    affordable: Boolean,
    sprites: SpriteSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    edge: Color = Color.Transparent,
) {
    val cost = pluralStringResource(Res.plurals.buttons, price, price)
    val spoken = if (tag == name) name else stringResource(Res.string.charm_spoken, name, tag)
    PictureTile(
        modifier = modifier.weight(1f).fillMaxHeight(),
        picture = picture,
        tag = tag,
        edge = edge,
        spoken = stringResource(Res.string.charm_spoken, spoken, cost),
        sprites = sprites,
        onClick = onClick,
        end = {
            Row(
                modifier = Modifier
                    .padding(top = LoomSpacing.extraSmall)
                    .alpha(if (affordable) 1f else 0.45f),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ButtonPicture(modifier = Modifier.size(14.dp), sprites = sprites)
                Text(text = price.toString(), style = MaterialTheme.typography.titleSmall)
            }
        },
    )
}
