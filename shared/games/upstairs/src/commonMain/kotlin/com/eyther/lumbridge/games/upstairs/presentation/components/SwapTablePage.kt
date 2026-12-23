package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StallItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WareDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons_have
import com.eyther.lumbridge.games.upstairs.generated.resources.buttons_price
import com.eyther.lumbridge.games.upstairs.generated.resources.gone
import com.eyther.lumbridge.games.upstairs.generated.resources.leave_room
import com.eyther.lumbridge.games.upstairs.generated.resources.lose_card
import com.eyther.lumbridge.games.upstairs.generated.resources.lose_card_sale
import com.eyther.lumbridge.games.upstairs.generated.resources.swap_text
import com.eyther.lumbridge.games.upstairs.generated.resources.swap_title
import com.eyther.lumbridge.games.upstairs.presentation.board.Picture
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SwapTablePage(
    items: List<StallItemDomain>,
    climb: ClimbDomain,
    sprites: SpriteSheet,
    actions: RoomActions,
) {
    HousePage(
        floor = climb.floor,
        sprites = sprites,
        title = stringResource(Res.string.swap_title),
        text = stringResource(Res.string.swap_text),
        actions = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_leave_room"),
                text = stringResource(Res.string.leave_room),
                onClick = actions.onRoomLeft,
            )
        },
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.buttons_have, climb.buttons),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        items.forEachIndexed { index, item ->
            StallRow(
                item = item,
                affordable = item.price <= climb.buttons,
                sprites = sprites,
                onBuy = { actions.onBought(index) },
            )
        }
    }
}

@Composable
private fun StallRow(
    item: StallItemDomain,
    affordable: Boolean,
    sprites: SpriteSheet,
    onBuy: () -> Unit,
) {
    val price = if (item.sold) {
        stringResource(Res.string.gone)
    } else {
        stringResource(Res.string.buttons_price, item.price)
    }
    val enabled = affordable && !item.sold
    when (val ware = item.ware) {
        is WareDomain.Card -> CardRow(
            card = HeldCardDomain(ware.card),
            sprites = sprites,
            end = price,
            enabled = enabled,
            onClick = onBuy,
        )
        is WareDomain.Keepsake -> KeepsakeRow(
            keepsake = ware.keepsake,
            sprites = sprites,
            end = price,
            enabled = enabled,
            onClick = onBuy,
        )
        is WareDomain.LoseCard -> HouseRow(
            name = stringResource(Res.string.lose_card),
            text = stringResource(Res.string.lose_card_sale),
            picture = { DrawnPicture(sprites = sprites, picture = Picture("pan")) },
            end = price,
            enabled = enabled,
            onClick = onBuy,
        )
    }
}
