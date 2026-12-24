package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.UpgradeDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_buy
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_done
import com.eyther.lumbridge.games.nestguard.presentation.board.StarColour
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.text.doesText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val PictureSize = 48.dp
private const val MISSING_ALPHA = 0.2f

/** @param price null once it cannot get any better. */
@Composable
internal fun UpgradeRow(
    upgrade: UpgradeDomain,
    rank: Int,
    price: Int?,
    affordable: Boolean,
    sprites: SpriteSheet,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(upgrade.nameText)
    val label = if (price == null) {
        stringResource(Res.string.fix_done, name)
    } else {
        pluralStringResource(Res.plurals.fix_buy, price, name, rank, price)
    }
    LoomCard(modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SpriteImage(modifier = Modifier.size(PictureSize), span = 50f) { middle ->
                drawSprite(sprite = sprites[upgrade.picture], at = middle)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
            ) {
                Text(text = name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(upgrade.doesText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                RankDots(rank)
            }
            if (price == null) {
                LoomIcon(
                    modifier = Modifier.semantics { contentDescription = label },
                    glyph = Glyph.CHECK,
                    tint = MaterialTheme.colorScheme.primary,
                    decorative = true,
                )
            } else {
                LoomButton(
                    modifier = Modifier
                        .testTag("nest_buy_${upgrade.name.lowercase()}")
                        .semantics { contentDescription = label },
                    text = price.toString(),
                    onClick = onBuy,
                    enabled = affordable,
                    glyph = Glyph.STAR,
                    compact = true,
                )
            }
        }
    }
}

@Composable
private fun RankDots(rank: Int) = Row(
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
) {
    repeat(NestTuning.HIGHEST_RANK) { index ->
        Box(
            Modifier
                .size(width = 20.dp, height = 6.dp)
                .background(
                    color = if (index < rank) {
                        StarColour
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = MISSING_ALPHA)
                    },
                    shape = CircleShape,
                ),
        )
    }
}

private val UpgradeDomain.picture: String
    get() = when (this) {
        UpgradeDomain.SPINES -> HelperDomain.MOSS.sprite
        UpgradeDomain.KETTLE -> HelperDomain.PIP.sprite
        UpgradeDomain.BULB -> HelperDomain.WICK.sprite
        UpgradeDomain.BRISTLES -> HelperDomain.BRAM.sprite
        UpgradeDomain.WHISTLE -> "fix_whistle"
        UpgradeDomain.JAR -> "fix_jar"
    }
