package com.eyther.lumbridge.games.catrunner.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.catrunner.domain.PowerTuning
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.head_start_first
import com.eyther.lumbridge.games.catrunner.generated.resources.head_start_most
import com.eyther.lumbridge.games.catrunner.generated.resources.head_start_now
import com.eyther.lumbridge.games.catrunner.generated.resources.lasts_most
import com.eyther.lumbridge.games.catrunner.generated.resources.lasts_now
import com.eyther.lumbridge.games.catrunner.generated.resources.level_of
import com.eyther.lumbridge.games.catrunner.presentation.board.CatDrawing
import com.eyther.lumbridge.games.catrunner.presentation.board.CatPose
import com.eyther.lumbridge.games.catrunner.presentation.board.spriteName
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.text.oneDecimal
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private const val TENTHS = 10
private const val POWER_SPAN = 34f

/** One upgrade: what it does now, what the next level brings and what that costs. */
@Composable
internal fun UpgradeRow(
    upgrade: UpgradeDomain,
    progress: CatProgressDomain,
    sheet: PixelSheet,
    onBuy: () -> Unit,
) {
    val name = stringResource(upgrade.nameText)
    val level = progress.upgrades[upgrade] ?: 0
    val price = progress.priceOf(upgrade)
    ShopRow(
        title = name,
        text = upgrade.effect(level = level, isLast = price == null),
        picture = { modifier -> UpgradePicture(modifier, upgrade, progress, sheet) },
        more = { Levels(level = level, most = upgrade.prices.size) },
        button = if (price == null) {
            null
        } else {
            { modifier ->
                PriceButton(
                    modifier = modifier,
                    name = name,
                    price = price,
                    fish = progress.fish,
                    tag = "upgrade_${upgrade.name}",
                    onBuy = onBuy,
                )
            }
        },
    )
}

@Composable
private fun UpgradePicture(
    modifier: Modifier,
    upgrade: UpgradeDomain,
    progress: CatProgressDomain,
    sheet: PixelSheet,
) {
    val power = upgrade.power
    if (power != null) {
        SpriteImage(modifier = modifier, span = POWER_SPAN) { middle ->
            drawPixels(sheet = sheet, sprite = sheet[power.spriteName], at = middle, scale = 1f)
        }
        return
    }
    val cat = remember(sheet, progress.runner) {
        CatDrawing(sheet = sheet, runner = progress.runner, worn = null)
    }
    SpriteImage(modifier = modifier, span = CAT_SPAN) { middle ->
        drawPixels(
            sheet = sheet,
            sprite = sheet["flame_0"],
            at = middle - Offset(x = 8f, y = 0f),
            scale = 1f,
        )
        with(cat) { draw(at = middle + FeetBelow, pose = CatPose.RUN, scale = 1f) }
    }
}

@Composable
private fun Levels(level: Int, most: Int) {
    val label = stringResource(Res.string.level_of, level, most)
    Row(
        modifier = Modifier
            .padding(top = 4.dp)
            .semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(most) { index ->
            Row(
                Modifier
                    .width(18.dp)
                    .height(6.dp)
                    .background(
                        color = if (index < level) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    ),
            ) {}
        }
    }
}

@Composable
private fun UpgradeDomain.effect(level: Int, isLast: Boolean): String {
    val power = power ?: return headStart(level = level, isLast = isLast)
    val now = seconds(PowerTuning.lasts(power = power, level = level))
    if (isLast) return stringResource(Res.string.lasts_most, now)
    val next = seconds(PowerTuning.lasts(power = power, level = level + 1))
    return stringResource(Res.string.lasts_now, now, next)
}

@Composable
private fun seconds(value: Float): String {
    val tenths = (value * TENTHS).roundToInt()
    if (tenths % TENTHS == 0) return (tenths / TENTHS).toString()
    return oneDecimal(tenths / TENTHS.toDouble())
}

@Composable
private fun headStart(level: Int, isLast: Boolean): String {
    val now = level * PowerTuning.HEAD_START_METRES
    val next = now + PowerTuning.HEAD_START_METRES
    return when {
        isLast -> stringResource(Res.string.head_start_most, now)
        level == 0 -> stringResource(Res.string.head_start_first, next)
        else -> stringResource(Res.string.head_start_now, now, next)
    }
}
