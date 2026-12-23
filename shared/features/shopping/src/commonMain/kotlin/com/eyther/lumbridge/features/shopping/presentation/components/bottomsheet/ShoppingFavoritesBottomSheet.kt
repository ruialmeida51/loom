package com.eyther.lumbridge.features.shopping.presentation.components.bottomsheet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.generated.resources.Res
import com.eyther.lumbridge.features.shopping.generated.resources.favorites_empty
import com.eyther.lumbridge.features.shopping.generated.resources.favorites_on_list
import com.eyther.lumbridge.features.shopping.generated.resources.favorites_title
import com.eyther.lumbridge.features.shopping.generated.resources.ui_favorite_remove
import com.eyther.lumbridge.features.shopping.presentation.model.ShoppingFavoriteUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
fun ShoppingFavoritesBottomSheet(
    favorites: ImmutableList<ShoppingFavoriteUi>,
    busy: Boolean,
    error: TextResource?,
    onReuse: (item: ShoppingItemDomain) -> Unit,
    onRemoveFavorite: (item: ShoppingItemDomain) -> Unit,
    onDismissError: () -> Unit,
) {
    FormBottomSheet(title = stringResource(Res.string.favorites_title)) {
        if (favorites.isEmpty()) Text(stringResource(Res.string.favorites_empty))
        else
            GroupedSurface {
                favorites.forEachIndexed { index, favorite ->
                    key(favorite.item.id) {
                        if (index > 0)
                            LoomDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NavigationRow(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("favorite_${favorite.item.name}"),
                                title = favorite.item.name,
                                glyph = Glyph.STAR,
                                glyphTone = LoomTone.BUTTER,
                                description = if (favorite.alreadyOnList) {
                                    stringResource(Res.string.favorites_on_list)
                                } else {
                                    favorite.item.quantity.ifBlank { null }
                                },
                                trailingContent = {
                                    FavoriteStatus(alreadyOnList = favorite.alreadyOnList)
                                },
                                enabled = !busy && !favorite.alreadyOnList,
                                onClick = { onReuse(favorite.item) },
                            )
                            ActionMenu(
                                items = listOf(
                                    ActionMenuItem(
                                        text = TextResource.Resource(
                                            Res.string.ui_favorite_remove,
                                        ),
                                        onClick = { onRemoveFavorite(favorite.item) },
                                        enabled = !busy,
                                    ),
                                ),
                            )
                        }
                    }
                }
            }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

private val AddCircleSize = 44.dp
private val FavoriteCheckPadding = 12.dp // Lines up with the circles around it.

/** The whole row adds the item; this only shows that it will, or that it is there already. */
@Composable
private fun FavoriteStatus(alreadyOnList: Boolean) {
    if (alreadyOnList)
        LoomIcon(
            modifier = Modifier.padding(FavoriteCheckPadding).size(20.dp),
            glyph = Glyph.CHECK,
            tint = MaterialTheme.colorScheme.primary,
            decorative = true,
        )
    else
        Box(
            modifier = Modifier
                .size(AddCircleSize)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            LoomIcon(
                modifier = Modifier.size(22.dp),
                glyph = Glyph.PLUS,
                tint = MaterialTheme.colorScheme.primary,
                decorative = true,
            )
        }
}
