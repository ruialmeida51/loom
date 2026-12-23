package com.eyther.lumbridge.games.nestguard.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.games.common.presentation.sprites.SpriteSheet
import com.eyther.lumbridge.games.nestguard.domain.model.AwayDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.away_hours
import com.eyther.lumbridge.games.nestguard.generated.resources.away_minutes
import com.eyther.lumbridge.games.nestguard.generated.resources.away_note
import com.eyther.lumbridge.games.nestguard.generated.resources.collect
import com.eyther.lumbridge.games.nestguard.generated.resources.diary
import com.eyther.lumbridge.games.nestguard.generated.resources.diary_1
import com.eyther.lumbridge.games.nestguard.generated.resources.diary_2
import com.eyther.lumbridge.games.nestguard.generated.resources.diary_3
import com.eyther.lumbridge.games.nestguard.generated.resources.diary_4
import com.eyther.lumbridge.games.nestguard.generated.resources.diary_5
import com.eyther.lumbridge.games.nestguard.generated.resources.welcome_back
import com.eyther.lumbridge.games.nestguard.presentation.text.text
import org.jetbrains.compose.resources.stringResource

private const val MINUTES_PER_HOUR = 60
private val HeroHeight = 92.dp
private val Diary = listOf(
    Res.string.diary_1,
    Res.string.diary_2,
    Res.string.diary_3,
    Res.string.diary_4,
    Res.string.diary_5,
)

/** What the heroes collected while the phone was put away. */
@Composable
internal fun AwayPage(
    away: AwayDomain,
    progress: NestProgressDomain,
    sprites: SpriteSheet,
    onCollect: () -> Unit,
) {
    val hours = (away.minutes / MINUTES_PER_HOUR).toInt()
    val minutes = (away.minutes % MINUTES_PER_HOUR).toInt()
    ChoicePage(
        title = stringResource(Res.string.welcome_back),
        text = if (hours > 0) {
            stringResource(Res.string.away_hours, hours, minutes)
        } else {
            stringResource(Res.string.away_minutes, minutes)
        },
    ) {
        Row(Modifier.fillMaxWidth()) {
            for (hero in progress.team) {
                HeroPicture(
                    modifier = Modifier.weight(1f).height(HeroHeight),
                    sprites = sprites,
                    hero = hero,
                    gear = progress.hero(hero).gear,
                    span = 64f,
                )
            }
        }
        LoomCard {
            ButtonCount(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                sprites = sprites,
                buttons = away.buttons,
                size = 40.dp,
                style = MaterialTheme.typography.displaySmall,
            )
        }
        DiaryNote(stringResource(Diary[(progress.wave + progress.room.ordinal) % Diary.size]))
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("nest_collect"),
            text = stringResource(Res.string.collect),
            onClick = onCollect,
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Res.string.away_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DiaryNote(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = LoomColors.tone(LoomTone.BUTTER).container,
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(
                text = stringResource(Res.string.diary),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = text, style = MaterialTheme.typography.titleMedium)
        }
    }
}
