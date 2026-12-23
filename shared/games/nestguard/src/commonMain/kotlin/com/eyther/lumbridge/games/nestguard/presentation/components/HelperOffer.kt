package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_helper_climb
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_helper_room
import com.eyther.lumbridge.games.nestguard.generated.resources.later
import com.eyther.lumbridge.games.nestguard.generated.resources.pick_helper_text
import com.eyther.lumbridge.games.nestguard.presentation.text.doesText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val OfferPicture = 50.dp
private val OfferHeight = 150.dp

/** Three helpers to choose from. The heroes keep fighting meanwhile. */
@Composable
internal fun HelperOffer(
    helpers: List<HelperDomain>,
    climbing: Boolean,
    sprites: SpriteSheet,
    onHelper: (helper: HelperDomain) -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("nest_helpers"),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.padding(LoomSpacing.medium),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (climbing) {
                                Res.string.goal_helper_climb
                            } else {
                                Res.string.goal_helper_room
                            },
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(Res.string.pick_helper_text),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LoomSecondaryButton(
                    modifier = Modifier,
                    text = stringResource(Res.string.later),
                    onClick = onLater,
                    compact = true,
                )
            }
            Row(
                modifier = Modifier.height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                for (helper in helpers) {
                    OfferCard(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        helper = helper,
                        sprites = sprites,
                        onClick = { onHelper(helper) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OfferCard(
    helper: HelperDomain,
    sprites: SpriteSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = OfferHeight)
            .testTag("nest_helper_${helper.name.lowercase()}"),
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            HelperPicture(
                modifier = Modifier.size(OfferPicture),
                helper = helper,
                sprites = sprites,
            )
            Text(
                text = stringResource(helper.nameText),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(helper.doesText),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** The hero it helps, or a thing from around the house when it helps everyone. */
@Composable
private fun HelperPicture(
    helper: HelperDomain,
    sprites: SpriteSheet,
    modifier: Modifier = Modifier,
) {
    val hero = helper.hero
    if (hero != null) {
        HeroPicture(modifier = modifier, sprites = sprites, hero = hero, gear = emptyMap())
        return
    }
    IconTile(
        modifier = modifier,
        glyph = when (helper) {
            HelperDomain.LUNCH -> Glyph.CUP
            HelperDomain.MUSIC -> Glyph.BOLT
            HelperDomain.POCKET -> Glyph.MONEY
            HelperDomain.WIND -> Glyph.REPEAT
            HelperDomain.MAT -> Glyph.PAW
            else -> Glyph.DOCUMENT
        },
        size = OfferPicture,
        tone = if (helper == HelperDomain.MAT) LoomTone.SAGE else LoomTone.BUTTER,
    )
}
