package com.eyther.lumbridge.games.hub.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.hub.domain.model.HighScoreDomain
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.record_of
import com.eyther.lumbridge.games.hub.generated.resources.record_yours
import com.eyther.lumbridge.games.hub.presentation.mapper.bestText
import org.jetbrains.compose.resources.stringResource

private val PersonSize = 24.dp

/** Under a game's card: whose record it is. */
@Composable
internal fun RecordLine(game: GameDomain, record: HighScoreDomain) {
    val best = bestText(game = game, best = record.best)
    Row(
        modifier = Modifier.padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MemberAvatar(
            memberId = record.member.id,
            name = record.member.name,
            picturePath = record.member.avatarPath,
            size = PersonSize,
        )
        Text(
            text = if (record.mine) {
                stringResource(Res.string.record_yours, best)
            } else {
                stringResource(Res.string.record_of, record.member.name, best)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
