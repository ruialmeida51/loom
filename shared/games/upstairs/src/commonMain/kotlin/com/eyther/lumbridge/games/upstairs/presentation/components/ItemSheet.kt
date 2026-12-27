package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.canKeep
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ParcelItemDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_owned
import com.eyther.lumbridge.games.upstairs.generated.resources.no_place
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_take
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_use
import com.eyther.lumbridge.games.upstairs.generated.resources.pick_first
import com.eyther.lumbridge.games.upstairs.generated.resources.places_full
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Something in the open parcel, and whether to keep it. */
@Composable
internal fun ItemSheet(
    climb: ClimbDomain,
    item: ParcelItemDomain,
    picked: Int,
    sprites: PixelSheet,
    onKeep: (item: ParcelItemDomain) -> Unit,
    onClose: () -> Unit,
) {
    val possible = climb.canKeep(item = item, picked = picked)
    HouseSheet(
        title = itemName(climb = climb, item = item),
        onClose = onClose,
        picture = {
            ItemPicture(modifier = Modifier.width(SheetPicture), item = item, sprites = sprites)
        },
        buttons = {
            LoomButton(
                modifier = Modifier.fillMaxWidth().testTag("stairs_keep"),
                text = stringResource(keepText(climb = climb, item = item, possible = possible)),
                enabled = possible,
                onClick = {
                    onClose()
                    onKeep(item)
                },
            )
        },
    ) {
        when (item) {
            is ParcelItemDomain.Card -> CardWords(item.card)
            is ParcelItemDomain.Charm -> CharmWords(
                charm = item.offer.charm,
                finish = item.offer.finish,
                stickers = item.offer.stickers,
            )
            is ParcelItemDomain.Lesson -> LessonWords(
                climb = climb,
                kind = item.kind,
                sprites = sprites,
            )
            is ParcelItemDomain.Treat -> TreatWords(item.treat)
        }
    }
}

private fun keepText(
    climb: ClimbDomain,
    item: ParcelItemDomain,
    possible: Boolean,
): StringResource = when (item) {
    is ParcelItemDomain.Treat -> when {
        possible -> Res.string.parcel_use
        item.treat.effect.cards > 0 -> Res.string.pick_first
        else -> Res.string.no_place
    }
    is ParcelItemDomain.Charm -> when {
        possible -> Res.string.parcel_take
        climb.has(item.offer.charm) -> Res.string.charm_owned
        else -> Res.string.places_full
    }
    is ParcelItemDomain.Card, is ParcelItemDomain.Lesson -> Res.string.parcel_take
}
