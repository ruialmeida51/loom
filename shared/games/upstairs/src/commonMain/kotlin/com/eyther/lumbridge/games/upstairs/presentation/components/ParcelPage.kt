package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.PixelPicture
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_choose_last
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_choose_one
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_choose_two
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_leave
import com.eyther.lumbridge.games.upstairs.generated.resources.practise_tag
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_HEIGHT
import com.eyther.lumbridge.games.upstairs.presentation.board.CHARM_WIDTH
import com.eyther.lumbridge.games.upstairs.presentation.board.LESSON_PICTURE
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.cardName
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

/** What was in a parcel, to choose from. */
@Composable
internal fun ParcelPage(
    climb: ClimbDomain,
    page: StairsPageDomain.Parcel,
    bySuit: Boolean,
    picked: Set<Int>,
    sprites: PixelSheet,
    actions: ClimbActions,
    onOpened: (opened: Opened) -> Unit,
) {
    val parcel = page.parcel
    HousePage(
        modifier = Modifier.testTag("stairs_parcel"),
        sprites = sprites,
        actions = {
            LoomSecondaryButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_leave_parcel"),
                text = stringResource(Res.string.parcel_leave),
                onClick = actions.onLeaveParcel,
            )
        },
    ) {
        PixelPicture(
            modifier = Modifier.size(96.dp),
            name = parcel.picture,
            sprites = sprites,
        )
        HouseTitle(
            title = stringResource(parcel.kind.words.name),
            text = stringResource(parcel.kind.words.does),
        )
        HouseHeading(
            stringResource(
                when {
                    page.left > 1 -> Res.string.parcel_choose_two
                    parcel.size.kept > 1 -> Res.string.parcel_choose_last
                    else -> Res.string.parcel_choose_one
                },
            ),
        )
        ParcelItems(
            climb = climb,
            items = page.items,
            sprites = sprites,
            onOpened = { onOpened(Opened.Item(it)) },
        )
        if (climb.hand.isNotEmpty()) {
            HeldCards(
                climb = climb,
                bySuit = bySuit,
                picked = picked,
                suggested = emptySet(),
                sprites = sprites,
                onPicked = actions.onCard,
                onExplained = { onOpened(Opened.Card(it)) },
            )
        }
        Belongings(climb = climb, sprites = sprites, actions = actions, onOpened = onOpened)
    }
}

@Composable
private fun ParcelItems(
    climb: ClimbDomain,
    items: List<ParcelItemDomain>,
    sprites: PixelSheet,
    onOpened: (item: ParcelItemDomain) -> Unit,
) = Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(
        space = LoomSpacing.small,
        alignment = Alignment.CenterHorizontally,
    ),
) {
    items.forEachIndexed { index, item ->
        val name = itemName(climb = climb, item = item)
        PictureTile(
            modifier = Modifier
                .weight(weight = 1f, fill = false)
                .testTag("stairs_item_$index"),
            tag = name,
            spoken = name,
            onClick = { onOpened(item) },
        ) { ItemPicture(item = item, sprites = sprites) }
    }
}

/** Something that was in a parcel, as the card it is. */
@Composable
internal fun ItemPicture(
    item: ParcelItemDomain,
    sprites: PixelSheet,
    modifier: Modifier = Modifier,
) = when (item) {
    is ParcelItemDomain.Card -> BoxWithConstraints(modifier.fillMaxWidth()) {
        CardFace(card = item.card, width = maxWidth, sprites = sprites)
    }
    is ParcelItemDomain.Charm -> CharmPicture(
        modifier = modifier,
        charm = item.offer.charm,
        finish = item.offer.finish,
        stickers = item.offer.stickers,
        sprites = sprites,
    )
    is ParcelItemDomain.Lesson ->
        TilePicture(modifier = modifier, name = LESSON_PICTURE, sprites = sprites)
    is ParcelItemDomain.Treat ->
        TilePicture(modifier = modifier, name = item.treat.picture, sprites = sprites)
}

/** A drawing that is a card already, as wide as it can get. */
@Composable
internal fun TilePicture(name: String, sprites: PixelSheet, modifier: Modifier = Modifier) =
    PixelPicture(
        modifier = modifier.fillMaxWidth().aspectRatio(CHARM_WIDTH / CHARM_HEIGHT),
        name = name,
        sprites = sprites,
    )

@Composable
internal fun itemName(climb: ClimbDomain, item: ParcelItemDomain): String = when (item) {
    is ParcelItemDomain.Card -> cardName(item.card)
    is ParcelItemDomain.Charm -> stringResource(item.offer.charm.words.name)
    is ParcelItemDomain.Lesson -> stringResource(
        Res.string.practise_tag,
        stringResource(item.kind.nameText),
        climb.level(item.kind) + 1,
    )
    is ParcelItemDomain.Treat -> stringResource(item.treat.words.name)
}
