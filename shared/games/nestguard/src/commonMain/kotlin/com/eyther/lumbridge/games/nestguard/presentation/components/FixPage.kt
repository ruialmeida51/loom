package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.common.presentation.sprites.drawSprite
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_other
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_text
import com.eyther.lumbridge.games.nestguard.generated.resources.fix_this
import com.eyther.lumbridge.games.nestguard.presentation.board.sprite
import com.eyther.lumbridge.games.nestguard.presentation.text.cleanText
import com.eyther.lumbridge.games.nestguard.presentation.text.doesText
import com.eyther.lumbridge.games.nestguard.presentation.text.nameText
import org.jetbrains.compose.resources.stringResource

private val FixPicture = 100.dp

/** A room is clean: one of two things gets mended. */
@Composable
internal fun FixPage(
    room: RoomDomain,
    sprites: SpriteSheet,
    onFix: (fix: HouseFixDomain) -> Unit,
) {
    ChoicePage(
        title = stringResource(room.cleanText),
        text = stringResource(Res.string.fix_text),
    ) {
        for (fix in HouseFixDomain.entries) {
            if (fix.room != room) continue
            LoomCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SpriteImage(modifier = Modifier.size(FixPicture), span = 46f) { middle ->
                        drawSprite(
                            sprite = sprites[fix.sprite],
                            at = middle + Offset(x = 0f, y = 2f),
                        )
                    }
                    Text(
                        text = stringResource(fix.nameText),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(fix.doesText),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    LoomButton(
                        modifier = Modifier
                            .padding(top = LoomSpacing.small)
                            .testTag("nest_fix_${fix.name.lowercase()}"),
                        text = stringResource(Res.string.fix_this),
                        onClick = { onFix(fix) },
                    )
                }
            }
        }
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.fix_other),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
