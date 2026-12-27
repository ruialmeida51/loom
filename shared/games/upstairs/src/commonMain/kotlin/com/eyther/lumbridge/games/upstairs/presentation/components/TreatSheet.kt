package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.upstairs.domain.climb.canPay
import com.eyther.lumbridge.games.upstairs.domain.climb.canUse
import com.eyther.lumbridge.games.upstairs.domain.climb.treatPlaces
import com.eyther.lumbridge.games.upstairs.domain.climb.treatPrice
import com.eyther.lumbridge.games.upstairs.domain.effect
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.domain.model.TreatEffectDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.charm_spoken
import com.eyther.lumbridge.games.upstairs.generated.resources.no_place
import com.eyther.lumbridge.games.upstairs.generated.resources.parcel_ghosts
import com.eyther.lumbridge.games.upstairs.generated.resources.pick_first
import com.eyther.lumbridge.games.upstairs.generated.resources.pockets_full
import com.eyther.lumbridge.games.upstairs.generated.resources.treat
import com.eyther.lumbridge.games.upstairs.generated.resources.use
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.treatDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.trimDoes
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

/** A treat in a pocket. @param picked how many cards are picked now. */
@Composable
internal fun TreatSheet(
    climb: ClimbDomain,
    treat: TreatDomain,
    picked: Int,
    sprites: PixelSheet,
    onUse: (treat: TreatDomain) -> Unit,
    onClose: () -> Unit,
) {
    val usable = climb.canUse(treat = treat, picked = picked)
    TreatHouseSheet(treat = treat, sprites = sprites, onClose = onClose) {
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("stairs_use"),
            text = when {
                usable -> stringResource(Res.string.use)
                treat.effect.cards > 0 -> stringResource(Res.string.pick_first)
                else -> stringResource(Res.string.no_place)
            },
            enabled = usable,
            onClick = {
                onClose()
                onUse(treat)
            },
        )
    }
}

/** One on the ghost's table. */
@Composable
internal fun TreatForSaleSheet(
    climb: ClimbDomain,
    treat: TreatDomain,
    sprites: PixelSheet,
    onBuy: (treat: TreatDomain) -> Unit,
    onClose: () -> Unit,
) = TreatHouseSheet(treat = treat, sprites = sprites, onClose = onClose) {
    BuyButton(
        price = climb.treatPrice,
        affordable = climb.canPay(climb.treatPrice),
        refusal = if (climb.treats.size < climb.treatPlaces) {
            null
        } else {
            stringResource(Res.string.pockets_full)
        },
        onBuy = {
            onClose()
            onBuy(treat)
        },
    )
}

@Composable
private fun TreatHouseSheet(
    treat: TreatDomain,
    sprites: PixelSheet,
    onClose: () -> Unit,
    buttons: @Composable ColumnScope.() -> Unit,
) = HouseSheet(
    title = stringResource(treat.words.name),
    onClose = onClose,
    picture = {
        TilePicture(
            modifier = Modifier.width(SheetPicture),
            name = treat.picture,
            sprites = sprites,
        )
    },
    label = stringResource(if (treat.isGhostly) Res.string.parcel_ghosts else Res.string.treat),
    labelColour = MaterialTheme.colorScheme.onSurfaceVariant,
    buttons = buttons,
) { TreatWords(treat) }

/** What a treat does, and what becomes of a card it is used on. */
@Composable
internal fun TreatWords(treat: TreatDomain) {
    SheetText(treatDoes(treat))
    when (val effect = treat.effect) {
        is TreatEffectDomain.Trims -> SheetText(
            stringResource(
                Res.string.charm_spoken,
                stringResource(effect.trim.words.name),
                trimDoes(effect.trim),
            ),
        )
        else -> Unit
    }
}
