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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.catrunner.domain.model.CatProgressDomain
import com.eyther.lumbridge.games.catrunner.domain.model.PowerDomain
import com.eyther.lumbridge.games.catrunner.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.bubble_effect
import com.eyther.lumbridge.games.catrunner.generated.resources.close_most
import com.eyther.lumbridge.games.catrunner.generated.resources.close_now
import com.eyther.lumbridge.games.catrunner.generated.resources.lasts_most
import com.eyther.lumbridge.games.catrunner.generated.resources.lasts_now
import com.eyther.lumbridge.games.catrunner.generated.resources.level_of
import com.eyther.lumbridge.games.catrunner.generated.resources.pockets_most
import com.eyther.lumbridge.games.catrunner.generated.resources.pockets_now
import com.eyther.lumbridge.games.catrunner.presentation.board.spriteName
import com.eyther.lumbridge.games.catrunner.presentation.text.nameText
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.drawPixels
import com.eyther.lumbridge.games.common.presentation.text.oneDecimal
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private const val TENTHS = 10
private const val PICTURE_SPAN = 34f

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
        picture = { modifier -> UpgradePicture(modifier, upgrade, sheet) },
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
private fun UpgradePicture(modifier: Modifier, upgrade: UpgradeDomain, sheet: PixelSheet) =
    SpriteImage(modifier = modifier, span = PICTURE_SPAN) { middle ->
        val sprite = sheet[upgrade.spriteName]
        val centre = Offset(
            x = sprite.anchor.x - sprite.size.width / 2f,
            y = sprite.anchor.y - sprite.size.height / 2f,
        )
        drawPixels(sheet = sheet, sprite = sprite, at = middle + centre, scale = 1f)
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
    val now = number(at(level))
    val next = number(at(level + 1))
    return when (this) {
        UpgradeDomain.MAGNET, UpgradeDomain.SPRINGS -> if (isLast) {
            stringResource(Res.string.lasts_most, now)
        } else {
            stringResource(Res.string.lasts_now, now, next)
        }
        UpgradeDomain.HEAD_START -> if (isLast) {
            stringResource(Res.string.close_most, now)
        } else {
            stringResource(Res.string.close_now, now, next)
        }
        UpgradeDomain.POCKETS -> when {
            isLast -> stringResource(Res.string.pockets_most, now)
            level == 0 -> stringResource(Res.string.pockets_most, next)
            else -> stringResource(Res.string.pockets_now, now, next)
        }
        UpgradeDomain.BUBBLE -> stringResource(Res.string.bubble_effect)
    }
}

@Composable
private fun number(value: Float): String {
    val tenths = (value * TENTHS).roundToInt()
    if (tenths % TENTHS == 0) return (tenths / TENTHS).toString()
    return oneDecimal(tenths / TENTHS.toDouble())
}

private val UpgradeDomain.spriteName: String
    get() = when (this) {
        UpgradeDomain.MAGNET -> PowerDomain.MAGNET.spriteName
        UpgradeDomain.SPRINGS -> PowerDomain.SPRINGS.spriteName
        UpgradeDomain.HEAD_START -> "warn"
        UpgradeDomain.POCKETS -> "fish_0"
        UpgradeDomain.BUBBLE -> PowerDomain.SHIELD.spriteName
    }
