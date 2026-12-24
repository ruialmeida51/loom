package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.LevelDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.presentation.board.calmSprite
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val BossSize = 48.dp

/** The four levels of one room, under the one who lives there. */
@Composable
internal fun RoomSection(
    room: RoomDomain,
    boss: DustDomain,
    progress: NestProgressDomain,
    sprites: SpriteSheet,
    onLevel: (level: LevelDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    val levels = LevelDomain.inRoom(room)
    val beaten = levels.last() in progress.stars
    LoomCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                modifier = Modifier.weight(1f).semantics { heading() },
                text = stringResource(room.nameText),
                style = MaterialTheme.typography.titleLarge,
            )
            SpriteImage(modifier = Modifier.size(BossSize), span = 62f) { middle ->
                drawSprite(
                    sprite = sprites[if (beaten) boss.calmSprite else boss.sprite],
                    at = middle,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
            for (level in levels) {
                LevelTile(
                    modifier = Modifier.weight(1f),
                    level = level,
                    stars = progress.stars[level] ?: 0,
                    open = progress.isOpen(level),
                    next = level == progress.furthest && level !in progress.stars,
                    sprites = sprites,
                    onClick = { onLevel(level) },
                )
            }
        }
    }
}
