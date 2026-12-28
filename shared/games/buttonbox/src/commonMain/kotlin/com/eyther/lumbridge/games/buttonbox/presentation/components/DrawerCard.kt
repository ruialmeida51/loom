package com.eyther.lumbridge.games.buttonbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxSaveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ShopPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.play.BoxDrawers
import com.eyther.lumbridge.games.buttonbox.generated.resources.Res
import com.eyther.lumbridge.games.buttonbox.generated.resources.carry_on
import com.eyther.lumbridge.games.buttonbox.generated.resources.drawer
import com.eyther.lumbridge.games.buttonbox.generated.resources.how_to
import com.eyther.lumbridge.games.buttonbox.generated.resources.limited_to
import com.eyther.lumbridge.games.buttonbox.generated.resources.open_drawer
import com.eyther.lumbridge.games.buttonbox.generated.resources.shop_next
import com.eyther.lumbridge.games.buttonbox.generated.resources.spools
import com.eyther.lumbridge.games.buttonbox.presentation.text.nameText
import com.eyther.lumbridge.games.buttonbox.presentation.text.text
import com.eyther.lumbridge.games.common.presentation.sprites.PixelSheet
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/** The next drawer and what it asks for. */
@Composable
internal fun DrawerCard(save: BoxSaveDomain, sprites: PixelSheet, onDrawer: () -> Unit) {
    val drawer = remember(save) { save.round?.drawer ?: BoxDrawers.drawer(save.drawer) }
    LoomCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                text = stringResource(Res.string.drawer, drawer.number),
                style = MaterialTheme.typography.titleLarge,
            )
            if (save.spools.isNotEmpty()) {
                Text(
                    text = pluralStringResource(
                        Res.plurals.spools,
                        save.spools.values.sum(),
                        save.spools.values.sum(),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (drawer.number == 1) {
            Text(
                text = stringResource(Res.string.how_to),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        drawer.limit?.let { limit ->
            Text(
                text = pluralStringResource(Res.plurals.limited_to, limit, limit),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // One that was finished before has given its thing already.
        val next = ShopPieceDomain.entries.getOrNull(save.shop.size)
        if (next != null && drawer.number == save.drawer) {
            Text(
                text = stringResource(Res.string.shop_next, stringResource(next.nameText)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        GoalPills(
            goals = drawer.goals,
            left = save.round?.left ?: drawer.goals.map(BoxGoalDomain::count),
            theme = drawer.theme,
            sprites = sprites,
        )
        LoomButton(
            modifier = Modifier.fillMaxWidth().testTag("box_open_drawer"),
            text = stringResource(
                if (save.round == null) Res.string.open_drawer else Res.string.carry_on,
            ),
            onClick = onDrawer,
        )
    }
}
