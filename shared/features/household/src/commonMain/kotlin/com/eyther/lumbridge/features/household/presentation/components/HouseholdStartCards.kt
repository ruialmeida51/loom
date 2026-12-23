package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ToneCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.start_create
import com.eyther.lumbridge.features.household.generated.resources.start_create_detail
import com.eyther.lumbridge.features.household.generated.resources.start_join
import com.eyther.lumbridge.features.household.generated.resources.start_join_detail
import org.jetbrains.compose.resources.stringResource

private val TileSize = 48.dp

/** The two ways into a home: start one, or join one with a code. */
@Composable
internal fun HouseholdStartCards(onCreate: () -> Unit, onJoin: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium)) {
        StartCard(
            modifier = Modifier.testTag("open_create_household"),
            tone = LoomTone.MINT,
            glyph = Glyph.HOME,
            title = stringResource(Res.string.start_create),
            detail = stringResource(Res.string.start_create_detail),
            onClick = onCreate,
        )
        StartCard(
            modifier = Modifier.testTag("open_join_household"),
            tone = LoomTone.PEACH,
            glyph = Glyph.KEY,
            title = stringResource(Res.string.start_join),
            detail = stringResource(Res.string.start_join_detail),
            onClick = onJoin,
        )
    }
}

@Composable
private fun StartCard(
    tone: LoomTone,
    glyph: Glyph,
    title: String,
    detail: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ToneCard(modifier = modifier, tone = tone, onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            Surface(
                modifier = Modifier.size(TileSize),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    LoomIcon(
                        glyph = glyph,
                        tint = LoomColors.tone(tone).content,
                        decorative = true,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LoomIcon(
                modifier = Modifier.size(18.dp),
                glyph = Glyph.CHEVRON_RIGHT,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                decorative = true,
            )
        }
    }
}
