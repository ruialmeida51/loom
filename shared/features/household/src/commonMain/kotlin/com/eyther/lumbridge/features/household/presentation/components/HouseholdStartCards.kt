package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.ToneNavigationCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.start_create
import com.eyther.lumbridge.features.household.generated.resources.start_create_detail
import com.eyther.lumbridge.features.household.generated.resources.start_join
import com.eyther.lumbridge.features.household.generated.resources.start_join_detail
import org.jetbrains.compose.resources.stringResource

/** The two ways into a home: start one, or join one with a code. */
@Composable
internal fun HouseholdStartCards(onCreate: () -> Unit, onJoin: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
        ToneNavigationCard(
            modifier = Modifier.testTag("open_create_household"),
            tone = LoomTone.MINT,
            glyph = Glyph.HOME,
            title = stringResource(Res.string.start_create),
            description = stringResource(Res.string.start_create_detail),
            onClick = onCreate,
        )
        ToneNavigationCard(
            modifier = Modifier.testTag("open_join_household"),
            tone = LoomTone.PEACH,
            glyph = Glyph.KEY,
            title = stringResource(Res.string.start_join),
            description = stringResource(Res.string.start_join_detail),
            onClick = onJoin,
        )
    }
}
