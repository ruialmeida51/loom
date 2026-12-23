package com.eyther.lumbridge.games.hub.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.common.domain.model.GameDomain
import com.eyther.lumbridge.games.hub.domain.model.GameHighScoresDomain
import com.eyther.lumbridge.games.hub.domain.model.HighScoreDomain
import com.eyther.lumbridge.games.hub.generated.resources.Res
import com.eyther.lumbridge.games.hub.generated.resources.nobody_yet
import com.eyther.lumbridge.games.hub.presentation.mapper.bestText
import com.eyther.lumbridge.games.hub.presentation.mapper.titleText
import org.jetbrains.compose.resources.stringResource

private val PersonSize = 36.dp
private val TrophySize = 20.dp

/** One game, with everybody at home who has a score in it. */
@Composable
internal fun HighScoreCard(highScores: GameHighScoresDomain, modifier: Modifier = Modifier) {
    GroupedSurface(modifier) {
        Text(
            modifier = Modifier
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium)
                .semantics { heading() },
            text = stringResource(highScores.game.titleText),
            style = MaterialTheme.typography.titleMedium,
        )
        if (highScores.scores.isEmpty()) {
            Text(
                modifier = Modifier.padding(
                    start = LoomSpacing.content,
                    end = LoomSpacing.content,
                    bottom = LoomSpacing.content,
                ),
                text = stringResource(Res.string.nobody_yet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        highScores.scores.forEachIndexed { index, score ->
            HighScoreRow(game = highScores.game, score = score, leads = index == 0)
        }
    }
}

@Composable
private fun HighScoreRow(game: GameDomain, score: HighScoreDomain, leads: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.small),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MemberAvatar(
            memberId = score.member.id,
            name = score.member.name,
            picturePath = score.member.avatarPath,
            size = PersonSize,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = score.member.name,
            style = MaterialTheme.typography.bodyLarge,
        )
        if (leads) {
            LoomIcon(
                modifier = Modifier.size(TrophySize),
                glyph = Glyph.TROPHY,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = bestText(game = game, best = score.best),
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
