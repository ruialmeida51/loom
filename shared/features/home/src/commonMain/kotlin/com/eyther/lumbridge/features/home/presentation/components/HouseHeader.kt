package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.drawing.HouseScene
import com.eyther.lumbridge.core.presentation.components.drawing.restingSky
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.house_details
import com.eyther.lumbridge.features.home.generated.resources.house_invite_someone
import com.eyther.lumbridge.features.home.generated.resources.house_menu
import com.eyther.lumbridge.features.home.generated.resources.house_switch
import org.jetbrains.compose.resources.stringResource

private val SceneHeight = 176.dp

/** The house under a warm sky, reaching the edges of the screen, with its name on top. */
@Composable
internal fun HouseHeader(
    name: String,
    canInvite: Boolean,
    onSwitch: () -> Unit,
    onDetails: () -> Unit,
    onInvite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sky = restingSky()
    val switchLabel = stringResource(Res.string.house_switch, name)
    Box(modifier = modifier.fillMaxWidth()) {
        HouseScene(modifier = Modifier.matchParentSize(), sky = sky, centered = true)
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(SceneHeight)
                .padding(LoomSpacing.small),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(role = Role.Button, onClick = onSwitch)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = LoomSpacing.small)
                    .testTag("house_switch")
                    .semantics { contentDescription = switchLabel },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                Text(
                    modifier = Modifier.weight(1f, fill = false),
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = sky.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                LoomIcon(
                    modifier = Modifier.size(20.dp),
                    glyph = Glyph.CHEVRON_DOWN,
                    tint = sky.ink,
                    decorative = true,
                )
            }
            HouseMenu(canInvite = canInvite, onDetails = onDetails, onInvite = onInvite)
        }
    }
}

@Composable
private fun HouseMenu(canInvite: Boolean, onDetails: () -> Unit, onInvite: () -> Unit) {
    val details = ActionMenuItem(
        text = TextResource.Resource(Res.string.house_details),
        onClick = onDetails,
    )
    val invite = ActionMenuItem(
        text = TextResource.Resource(Res.string.house_invite_someone),
        onClick = onInvite,
    )
    ActionMenu(
        modifier = Modifier.testTag("house_menu"),
        heading = true,
        contentDescription = stringResource(Res.string.house_menu),
        items = if (canInvite) listOf(details, invite) else listOf(details),
    )
}
