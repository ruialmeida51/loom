package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.components.FloatingControl
import com.eyther.lumbridge.games.common.presentation.components.FloatingControlSize
import com.eyther.lumbridge.games.common.presentation.components.FloatingSurface
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.cards_count
import com.eyther.lumbridge.games.upstairs.generated.resources.leave
import com.eyther.lumbridge.games.upstairs.generated.resources.see_cards
import com.eyther.lumbridge.games.upstairs.generated.resources.stairs_now
import com.eyther.lumbridge.games.upstairs.presentation.board.DarkPane
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.floorName
import com.eyther.lumbridge.games.upstairs.presentation.text.nameText
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private const val BAR_HEIGHT = 5

/** Over the doors and over a fight: the way out, how it is going, and the deck. */
@Composable
internal fun ClimbStatus(
    climb: ClimbDomain,
    life: Int,
    sprites: SpriteSheet,
    onPause: () -> Unit,
    onCards: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .widthIn(max = PageWidth)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FloatingControl(
                modifier = Modifier.testTag("stairs_pause"),
                label = stringResource(Res.string.leave),
                onClick = onPause,
            ) {
                LoomIcon(
                    modifier = Modifier.size(22.dp),
                    glyph = Glyph.CHEVRON_LEFT,
                    decorative = true,
                )
            }
            FloatingSurface(modifier = Modifier.weight(1f).height(FloatingControlSize)) {
                Progress(climb = climb, life = life)
            }
            CardCount(cards = climb.deck.size, onCards = onCards)
        }
        Keepsakes(keepsakes = climb.keepsakes, sprites = sprites)
    }
}

@Composable
private fun Progress(climb: ClimbDomain, life: Int) {
    Column(
        modifier = Modifier.padding(horizontal = LoomSpacing.content),
        verticalArrangement = Arrangement.spacedBy(
            space = LoomSpacing.extraSmall,
            alignment = Alignment.CenterVertically,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.weight(1f),
                text = floorName(climb.floor),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = pluralStringResource(Res.plurals.stairs_now, climb.stairs, climb.stairs),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        val part = (life.toFloat() / climb.mostLife).coerceIn(0f, 1f)
        val track = MaterialTheme.colorScheme.outlineVariant
        Box(
            Modifier
                .fillMaxWidth()
                .height(BAR_HEIGHT.dp)
                .clip(CircleShape)
                .drawBehind {
                    drawRect(track)
                    drawRect(
                        color = LifeColour,
                        size = Size(width = size.width * part, height = size.height),
                    )
                },
        )
    }
}

@Composable
private fun CardCount(cards: Int, onCards: () -> Unit) {
    val label = stringResource(Res.string.see_cards, cards)
    Surface(
        modifier = Modifier
            .height(FloatingControlSize)
            .testTag("stairs_cards")
            .semantics { contentDescription = label },
        onClick = onCards,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = LoomSpacing.content),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(Res.string.cards_count, cards),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** What was picked up on the way. The names are on the pause page. */
@Composable
private fun Keepsakes(keepsakes: List<KeepsakeDomain>, sprites: SpriteSheet) {
    if (keepsakes.isEmpty()) return
    val names = keepsakes.map { stringResource(it.nameText) }.joinToString(", ")
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = names },
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        for (keepsake in keepsakes.takeLast(MOST_SHOWN)) {
            SpriteImage(modifier = Modifier.size(36.dp), span = 58f) { middle ->
                drawCircle(color = DarkPane, radius = 29f, center = middle)
                drawPicture(sprites = sprites, picture = keepsake.picture, at = middle)
            }
        }
    }
}

private const val MOST_SHOWN = 8
private val LifeColour = Color(0xFF7FC98B)
