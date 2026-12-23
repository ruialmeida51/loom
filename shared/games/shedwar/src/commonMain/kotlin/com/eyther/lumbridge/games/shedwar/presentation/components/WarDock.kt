package com.eyther.lumbridge.games.shedwar.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.shedwar.domain.model.ShelfDomain
import com.eyther.lumbridge.games.shedwar.generated.resources.Res
import com.eyther.lumbridge.games.shedwar.generated.resources.age_part
import com.eyther.lumbridge.games.shedwar.generated.resources.buy
import com.eyther.lumbridge.games.shedwar.generated.resources.last_age
import com.eyther.lumbridge.games.shedwar.generated.resources.next_age
import com.eyther.lumbridge.games.shedwar.generated.resources.place
import com.eyther.lumbridge.games.shedwar.generated.resources.send
import com.eyther.lumbridge.games.shedwar.generated.resources.shelf_full
import com.eyther.lumbridge.games.shedwar.generated.resources.special_ready
import com.eyther.lumbridge.games.shedwar.generated.resources.special_waiting
import com.eyther.lumbridge.games.shedwar.generated.resources.turret
import com.eyther.lumbridge.games.shedwar.presentation.board.shed
import com.eyther.lumbridge.games.shedwar.presentation.board.sprite
import com.eyther.lumbridge.games.shedwar.presentation.board.turret
import com.eyther.lumbridge.games.shedwar.presentation.text.nameText
import com.eyther.lumbridge.games.shedwar.presentation.text.text
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.FighterOffer
import com.eyther.lumbridge.games.shedwar.presentation.viewmodel.contracts.WarGlance
import org.jetbrains.compose.resources.stringResource

// Everything here without the safe area below it. The garden keeps clear of it.
internal val WarDockHeight = 214.dp
private val FighterHeight = 108.dp
private val ControlHeight = 78.dp
private const val FIGHTER_SPAN = 74f
private const val TURRET_SPAN = 50f
private const val SHED_SPAN = 124f
private const val PERCENT = 100

/** Who can be sent, and what can be done to the shed. */
@Composable
internal fun WarDock(
    glance: WarGlance,
    sprites: SpriteSheet,
    actions: WarActions,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .height(WarDockHeight)
                .padding(LoomSpacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        ) {
            DockRow {
                for (offer in glance.offers) {
                    FighterControl(
                        modifier = Modifier.weight(1f).height(FighterHeight),
                        offer = offer,
                        sprites = sprites,
                        onSent = { actions.onSent(offer.fighter.role) },
                    )
                }
            }
            DockRow {
                val controls = Modifier.weight(1f).height(ControlHeight)
                ShelfControl(
                    modifier = controls,
                    glance = glance,
                    sprites = sprites,
                    onBought = actions.onShelfBought,
                )
                SpecialControl(
                    modifier = controls,
                    glance = glance,
                    onUnleashed = actions.onUnleashed,
                )
                AgeControl(
                    modifier = controls,
                    glance = glance,
                    sprites = sprites,
                    onAgedUp = actions.onAgedUp,
                )
            }
        }
    }
}

@Composable
private fun DockRow(content: @Composable RowScope.() -> Unit) = Row(
    modifier = Modifier.widthIn(max = MaxWidth).fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    content = content,
)

@Composable
private fun FighterControl(
    offer: FighterOffer,
    sprites: SpriteSheet,
    onSent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(offer.fighter.nameText)
    DockControl(
        modifier = modifier.testTag("shed_send_${offer.fighter.role.name.lowercase()}"),
        label = stringResource(
            Res.string.send,
            name,
            offer.cost,
            stringResource(offer.fighter.role.text),
        ),
        lit = offer.affordable || offer.waiting > 0,
        part = offer.trainedPart,
        onClick = onSent,
    ) {
        Box {
            DockPicture(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                sprites = sprites,
                sprite = offer.fighter.sprite,
                span = FIGHTER_SPAN,
            )
            if (offer.waiting > 0) {
                Text(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(LoomColors.action)
                        .padding(horizontal = LoomSpacing.small),
                    text = offer.waiting.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = LoomColors.onAction,
                )
            }
        }
        DockName(name)
        CoinCount(
            coins = offer.cost,
            sprites = sprites,
            size = 15.dp,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun ShelfControl(
    glance: WarGlance,
    sprites: SpriteSheet,
    onBought: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shelf = glance.shelf
    val cost = when (shelf) {
        is ShelfDomain.Turret -> shelf.cost
        is ShelfDomain.Place -> shelf.cost
        is ShelfDomain.Full -> null
    }
    val name = stringResource(
        when (shelf) {
            is ShelfDomain.Turret -> Res.string.turret
            is ShelfDomain.Place -> Res.string.place
            is ShelfDomain.Full -> Res.string.shelf_full
        },
    )
    DockControl(
        modifier = modifier.testTag("shed_shelf"),
        label = if (cost != null) stringResource(Res.string.buy, name, cost) else name,
        lit = glance.shelfAffordable,
        onClick = onBought,
    ) {
        DockPicture(
            modifier = Modifier.size(34.dp),
            sprites = sprites,
            sprite = glance.age.turret,
            span = TURRET_SPAN,
        )
        DockName(name)
        if (cost != null) {
            CoinCount(
                coins = cost,
                sprites = sprites,
                size = 14.dp,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun SpecialControl(
    glance: WarGlance,
    onUnleashed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(glance.age.special.nameText)
    val ready = glance.specialPart >= 1
    DockControl(
        modifier = modifier.testTag("shed_special"),
        label = stringResource(
            if (ready) Res.string.special_ready else Res.string.special_waiting,
            name,
        ),
        lit = ready,
        part = if (ready) 0f else glance.specialPart,
        accent = ready,
        onClick = onUnleashed,
    ) {
        LoomIcon(
            modifier = Modifier.size(28.dp),
            glyph = Glyph.BOLT,
            tint = LocalContentColor.current,
            decorative = true,
        )
        DockName(name)
    }
}

@Composable
private fun AgeControl(
    glance: WarGlance,
    sprites: SpriteSheet,
    onAgedUp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val next = glance.age.next
    val part = glance.agePart ?: 0f
    val ready = next != null && part >= 1
    val name = stringResource(if (next != null) Res.string.next_age else Res.string.last_age)
    DockControl(
        modifier = modifier.testTag("shed_age"),
        label = if (next != null) {
            stringResource(
                Res.string.age_part,
                stringResource(next.nameText),
                (part * PERCENT).toInt(),
            )
        } else {
            name
        },
        lit = ready,
        part = if (ready) 0f else part,
        accent = ready,
        onClick = onAgedUp,
    ) {
        DockPicture(
            modifier = Modifier.size(40.dp),
            sprites = sprites,
            sprite = (next ?: glance.age).shed,
            span = SHED_SPAN,
        )
        DockName(name)
    }
}

@Composable
private fun DockName(name: String) = Text(
    text = name,
    style = MaterialTheme.typography.labelMedium,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
)
