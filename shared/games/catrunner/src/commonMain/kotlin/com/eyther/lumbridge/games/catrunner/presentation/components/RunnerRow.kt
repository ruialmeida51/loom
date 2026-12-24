package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.RunnerDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.runs_now
import com.eyther.lumbridge.games.catrunner.generated.resources.send_out
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.board.look
import com.eyther.lumbridge.games.catrunner.presentation.text.descriptionText
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import org.jetbrains.compose.resources.stringResource

/** One of the cats: bought once, and sent out from then on. */
@Composable
internal fun RunnerRow(
    runner: RunnerDomain,
    progress: CatProgressDomain,
    sprites: SpriteSheet,
    onRunner: () -> Unit,
) {
    val cat = remember(sprites) { CatDrawing(sprites) }
    val name = stringResource(runner.nameText)
    val tag = "runner_${runner.name}"
    val runs = runner == progress.runner
    ShopRow(
        title = name,
        text = stringResource(runner.descriptionText),
        marked = runs,
        picture = { modifier ->
            // The long one has to fit as well.
            val scale = 1.02f - runner.look.longer * 0.008f
            SpriteImage(modifier = modifier, span = 76f) { middle ->
                with(cat) {
                    draw(
                        at = middle + Offset(x = 4f, y = 24f),
                        scale = scale,
                        pose = CatPose(stride = 1f, look = runner.look),
                    )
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
