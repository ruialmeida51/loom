package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.board.BoardPicture
import com.eyther.lumbridge.games.common.presentation.board.PlayArea
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMap
import com.eyther.lumbridge.games.nestguard.domain.battle.NestMaps
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.PlaceDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.level_closed
import com.eyther.lumbridge.games.nestguard.generated.resources.level_label
import com.eyther.lumbridge.games.nestguard.presentation.board.BoardView
import com.eyther.lumbridge.games.nestguard.presentation.board.InkColour
import com.eyther.lumbridge.games.nestguard.presentation.board.RoadDrawing
import com.eyther.lumbridge.games.nestguard.presentation.board.colours
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val TileShape = RoundedCornerShape(16.dp)
private const val CLOSED_ALPHA = 0.45f
private val WholeRoom = PlayArea(top = 0f, bottom = NestMap.HEIGHT)
private val NumberSize = 26.dp

/** A level as a small picture of its path. */
@Composable
internal fun LevelTile(
    level: LevelDomain,
    stars: Int,
    open: Boolean,
    next: Boolean,
    sprites: SpriteSheet,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val number = level.ordinal + 1
    val label = if (open) {
        stringResource(Res.string.level_label, number, stringResource(level.nameText), stars)
    } else {
        stringResource(Res.string.level_closed, number)
    }
    val colours = level.room.colours
    Column(
        modifier = modifier
            .testTag("nest_level_$number")
            .clip(TileShape)
            .clickable(enabled = open, role = Role.Button, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                if (open) this.onClick { onClick(); true } else disabled()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        Box(contentAlignment = Alignment.Center) {
            LevelMap(
                modifier = Modifier
                    .alpha(if (open) 1f else CLOSED_ALPHA)
                    .clip(TileShape)
                    .border(
                        width = if (next) 3.dp else 1.dp,
                        color = if (next) MaterialTheme.colorScheme.primary else colours.edge,
                        shape = TileShape,
                    ),
                level = level,
            )
            Box(
                modifier = Modifier
                    .size(NumberSize)
                    .background(color = InkColour, shape = CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (open) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                    )
                } else {
                    LoomIcon(
                        modifier = Modifier.size(14.dp),
                        glyph = Glyph.LOCK,
                        tint = Color.White,
                        decorative = true,
                    )
                }
            }
        }
        StarRow(stars = stars, sprites = sprites)
    }
}

@Composable
private fun LevelMap(level: LevelDomain, modifier: Modifier = Modifier) {
    val road = remember(level) {
        RoadDrawing(
            map = NestMaps.of(PlaceDomain.Level(level)),
            view = BoardView(sideways = false),
            colours = level.room.colours,
        )
    }
    BoardPicture(
        modifier = modifier.fillMaxWidth().aspectRatio(NestMap.WIDTH / NestMap.HEIGHT),
        playArea = WholeRoom,
    ) { area ->
        drawRect(color = level.room.colours.floor, topLeft = area.topLeft, size = area.size)
        with(road) { draw() }
    }
}
