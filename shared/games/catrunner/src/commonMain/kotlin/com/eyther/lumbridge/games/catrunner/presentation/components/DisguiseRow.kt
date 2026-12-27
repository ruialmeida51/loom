package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.DisguiseDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.take_off
import com.eyther.lumbridge.games.catrunner.generated.resources.wear
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.text.descriptionText
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.stringResource

/** One disguise, on whoever runs. */
@Composable
internal fun DisguiseRow(
    disguise: DisguiseDomain,
    progress: CatProgressDomain,
    sheet: PixelSheet,
    onDisguise: () -> Unit,
) {
    val cat = remember(sheet, progress.runner, disguise) {
        CatDrawing(sheet = sheet, runner = progress.runner, worn = disguise)
    }
    val name = stringResource(disguise.nameText)
    val tag = "disguise_${disguise.name}"
    val worn = disguise == progress.worn
    ShopRow(
        title = name,
        text = stringResource(disguise.descriptionText),
        marked = worn,
        picture = { modifier ->
            SpriteImage(modifier = modifier, span = CAT_SPAN) { middle ->
                with(cat) {
                    draw(at = middle + FeetBelow, pose = CatPose.RUN, scale = 1f)
                }
            }
        },
    ) { modifier ->
        if (disguise in progress.disguises) {
            UseButton(
                modifier = modifier,
                name = name,
                label = stringResource(if (worn) Res.string.take_off else Res.string.wear),
                tag = tag,
                onUse = onDisguise,
            )
        } else {
            PriceButton(
                modifier = modifier,
                name = name,
                price = disguise.price,
                fish = progress.fish,
                tag = tag,
                onBuy = onDisguise,
            )
        }
    }
}
