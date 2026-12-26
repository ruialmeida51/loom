package com.eyther.lumbridge.features.shopping.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.favorites_title
import com.eyther.lumbridge.features.shopping.generated.resources.share_list
import com.eyther.lumbridge.features.shopping.generated.resources.shopping_title
import com.eyther.lumbridge.features.shopping.generated.resources.ui_shopping_lists
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

/** The screen's title and actions, and the lists to pick from. */
@Composable
internal fun ShoppingListHeader(
    lists: ImmutableList<ShoppingListDomain>,
    selectedListId: String,
    actionsEnabled: Boolean,
    onSelect: (listId: String) -> Unit,
    onReorder: (listIds: List<String>) -> Unit,
    onManage: () -> Unit,
    onCreate: () -> Unit,
    onFavorites: () -> Unit,
    onShare: () -> Unit,
    accountAction: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        RootHeading(title = stringResource(Res.string.shopping_title)) {
            HeadingAction(
                modifier = Modifier.testTag("shopping_favorites"),
                glyph = Glyph.STAR,
                label = stringResource(Res.string.favorites_title),
                onClick = onFavorites,
                enabled = actionsEnabled,
            )
            ActionMenu(
                modifier = Modifier.testTag("shopping_actions"),
                heading = true,
                items = listOf(
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.share_list),
                        onClick = onShare,
                        enabled = actionsEnabled,
                    ),
                    ActionMenuItem(
                        text = TextResource.Resource(Res.string.ui_shopping_lists),
                        onClick = onManage,
                    ),
                ),
            )
            accountAction()
        }
        ShoppingListChips(
            lists = lists,
            selectedListId = selectedListId,
            onSelect = onSelect,
            onReorder = onReorder,
            onCreate = onCreate,
        )
    }
}
