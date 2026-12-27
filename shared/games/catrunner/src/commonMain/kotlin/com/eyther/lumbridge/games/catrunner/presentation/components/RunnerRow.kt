package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.runs_now
import com.eyther.lumbridge.games.catrunner.generated.resources.send_out
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.text.descriptionText
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.stringResource

/** One of the cats: bought once, and sent out from then on. */
@Composable
internal fun RunnerRow(
    runner: RunnerDomain,
    progress: CatProgressDomain,
    sheet: PixelSheet,
    onRunner: () -> Unit,
) {
    val cat = remember(sheet, runner) { CatDrawing(sheet = sheet, runner = runner, worn = null) }
    val name = stringResource(runner.nameText)
    val tag = "runner_${runner.name}"
    val runs = runner == progress.runner
    ShopRow(
        title = name,
        text = stringResource(runner.descriptionText),
        marked = runs,
        picture = { modifier ->
            SpriteImage(modifier = modifier, span = CAT_SPAN) { middle ->
                with(cat) {
                    draw(at = middle + FeetBelow, pose = CatPose.RUN, scale = 1f)
                }
            }
        },
    ) { modifier ->
        when {
            runs -> Text(
                modifier = modifier.testTag(tag),
                text = stringResource(Res.string.runs_now),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            runner in progress.runners -> UseButton(
                modifier = modifier,
                name = name,
                label = stringResource(Res.string.send_out),
                tag = tag,
                onUse = onRunner,
            )
            else -> PriceButton(
                modifier = modifier,
                name = name,
                price = runner.price,
                fish = progress.fish,
                tag = tag,
                onBuy = onRunner,
            )
        }
    }
}
