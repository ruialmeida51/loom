package com.eyther.lumbridge.features.household.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.PageHeading
import com.eyther.lumbridge.core.presentation.components.drawing.SceneBanner
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.household.generated.resources.Res
import com.eyther.lumbridge.features.household.generated.resources.first_home_chores
import com.eyther.lumbridge.features.household.generated.resources.first_home_description
import com.eyther.lumbridge.features.household.generated.resources.first_home_money
import com.eyther.lumbridge.features.household.generated.resources.first_home_promise
import com.eyther.lumbridge.features.household.generated.resources.first_home_shopping
import com.eyther.lumbridge.features.household.generated.resources.first_home_title
import org.jetbrains.compose.resources.stringResource

/** What someone without a home sees: the two ways to get one, and what it is for. */
@Composable
internal fun FirstHomeContent(onCreate: () -> Unit, onJoin: () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .testTag("households_content")
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                SceneBanner()
                Column(
                    modifier = Modifier.padding(LoomSpacing.content),
                    verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
                ) {
                    PageHeading(
                        title = stringResource(Res.string.first_home_title),
                        subtitle = stringResource(Res.string.first_home_description),
                    )
                    HouseholdStartCards(onCreate = onCreate, onJoin = onJoin)
                }
            }
            Column(
                modifier = Modifier.padding(LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
            ) {
                GroupHeading(text = stringResource(Res.string.first_home_promise))
                Promise(
                    glyph = Glyph.SHOPPING,
                    text = stringResource(Res.string.first_home_shopping),
                )
                Promise(glyph = Glyph.MONEY, text = stringResource(Res.string.first_home_money))
                Promise(glyph = Glyph.TASKS, text = stringResource(Res.string.first_home_chores))
            }
        }
    }
}

@Composable
private fun Promise(glyph: Glyph, text: String) {
    Row(
        modifier = Modifier.padding(horizontal = LoomSpacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        LoomIcon(
            modifier = Modifier.size(20.dp),
            glyph = glyph,
            tint = MaterialTheme.colorScheme.primary,
            decorative = true,
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}
