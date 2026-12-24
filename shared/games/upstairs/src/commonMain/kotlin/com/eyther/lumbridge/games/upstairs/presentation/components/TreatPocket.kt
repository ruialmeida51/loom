package com.eyther.lumbridge.games.upstairs.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteImage
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.upstairs.domain.model.TreatDomain
import com.eyther.lumbridge.games.upstairs.generated.resources.Res
import com.eyther.lumbridge.games.upstairs.generated.resources.treat_place
import com.eyther.lumbridge.games.upstairs.presentation.board.DarkPane
import com.eyther.lumbridge.games.upstairs.presentation.board.drawPicture
import com.eyther.lumbridge.games.upstairs.presentation.board.picture
import com.eyther.lumbridge.games.upstairs.presentation.text.words
import org.jetbrains.compose.resources.stringResource

private val PocketSize = 48.dp
private val PocketShape = RoundedCornerShape(14.dp)

/** One of the places for a treat. @param treat null when it is empty. */
@Composable
internal fun TreatPocket(
    treat: TreatDomain?,
    sprites: SpriteSheet,
    onOpened: (treat: TreatDomain) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (treat == null) {
        val empty = stringResource(Res.string.treat_place)
        Box(
            modifier
                .size(PocketSize)
                .dashedEdge(14.dp)
                .semantics { contentDescription = empty },
        )
    } else {
        val name = stringResource(treat.words.name)
        SpriteImage(
            modifier = modifier
                .size(PocketSize)
                .clip(PocketShape)
                .background(DarkPane)
                .clickable(role = Role.Button) { onOpened(treat) }
                .semantics { contentDescription = name }
                .testTag("stairs_treat_${treat.name.lowercase()}"),
            span = 52f,
        ) { middle -> drawPicture(sprites = sprites, picture = treat.picture, at = middle) }
    }
}
