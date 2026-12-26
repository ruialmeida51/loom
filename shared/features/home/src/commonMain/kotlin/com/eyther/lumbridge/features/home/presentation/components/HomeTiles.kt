package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoadingLine
import com.eyther.lumbridge.core.presentation.components.ToneCard
import com.eyther.lumbridge.core.presentation.components.ToneIconButton
import com.eyther.lumbridge.core.presentation.components.drawing.Drawing
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_add_expense
import com.eyther.lumbridge.features.home.generated.resources.home_add_item
import com.eyther.lumbridge.features.home.generated.resources.home_balance_owed
import com.eyther.lumbridge.features.home.generated.resources.home_balance_owes
import com.eyther.lumbridge.features.home.generated.resources.home_balance_settled
import com.eyther.lumbridge.features.home.generated.resources.home_balance_settled_detail
import com.eyther.lumbridge.features.home.generated.resources.home_former_member
import com.eyther.lumbridge.features.home.generated.resources.home_owe_you_two
import com.eyther.lumbridge.features.home.generated.resources.home_owes_you_one
import com.eyther.lumbridge.features.home.generated.resources.home_tile_unavailable
import com.eyther.lumbridge.features.home.generated.resources.home_to_buy
import com.eyther.lumbridge.features.home.generated.resources.home_to_buy_none
import com.eyther.lumbridge.features.home.generated.resources.home_you_owe_one
import com.eyther.lumbridge.features.home.generated.resources.home_you_owe_two
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceStatusUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val TileDrawingWidth = 54.dp
private val TileDrawingHeight = 42.dp

/** Shopping and Money side by side: how things stand, and a plus that adds without leaving Home. */
@Composable
internal fun HomeTiles(
    toBuyCount: Int?,
    toBuyNames: String,
    shoppingLoading: Boolean,
    balance: HomeBalanceUi?,
    balanceLoading: Boolean,
    onShopping: () -> Unit,
    onAddItem: () -> Unit,
    onMoney: () -> Unit,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        Tile(
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_shopping_card"),
            tone = LoomTone.PEACH,
            drawing = LoomDrawing.BASKET,
            value = toBuyCount?.let { toBuyText(it) },
            detail = toBuyNames,
            loading = shoppingLoading,
            valueColor = MaterialTheme.colorScheme.onSurface,
            valueTag = "home_to_buy",
            addLabel = stringResource(Res.string.home_add_item),
            addTag = "home_add_item",
            onClick = onShopping,
            onAdd = onAddItem,
        )
        Tile(
            modifier = Modifier.weight(1f).fillMaxHeight().testTag("home_balance_card"),
            tone = LoomTone.MINT,
            drawing = LoomDrawing.PIGGY,
            value = balance?.let { balanceText(it) },
            detail = balance?.let { balanceDetailText(it) }.orEmpty(),
            loading = balanceLoading,
            valueColor = when (balance?.status) {
                HomeBalanceStatusUi.OWED -> LoomColors.positive
                HomeBalanceStatusUi.OWES -> MaterialTheme.colorScheme.error
                HomeBalanceStatusUi.SETTLED, null -> MaterialTheme.colorScheme.onSurface
            },
            valueTag = "home_balance_amount",
            addLabel = stringResource(Res.string.home_add_expense),
            addTag = "home_add_expense",
            onClick = onMoney,
            onAdd = onAddExpense,
        )
    }
}

/** A null [value] was never read; the drawing and the plus are there from the start. */
@Composable
private fun Tile(
    tone: LoomTone,
    drawing: LoomDrawing,
    value: String?,
    detail: String,
    loading: Boolean,
    valueColor: Color,
    valueTag: String,
    addLabel: String,
    addTag: String,
    onClick: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier,
) {
    ToneCard(
        modifier = modifier,
        tone = tone,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Drawing(
                modifier = Modifier.size(width = TileDrawingWidth, height = TileDrawingHeight),
                drawing = drawing,
            )
            ToneIconButton(
                modifier = Modifier.testTag(addTag),
                tone = tone,
                glyph = Glyph.PLUS,
                label = addLabel,
                onClick = onAdd,
            )
        }
        if (loading) {
            LoadingLine(
                modifier = Modifier.testTag("loading_rows"),
                widthFraction = 0.7f,
                style = MaterialTheme.typography.titleLarge,
            )
            LoadingLine(widthFraction = 0.9f, style = MaterialTheme.typography.bodySmall)
        } else {
            Column {
                if (value != null)
                    Text(
                        modifier = Modifier.testTag(valueTag),
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        color = valueColor,
                    )
                Text(
                    text = if (value != null) {
                        detail
                    } else {
                        stringResource(Res.string.home_tile_unavailable)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = if (value == null) 2 else 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun toBuyText(count: Int): String =
    if (count == 0) stringResource(Res.string.home_to_buy_none)
    else pluralStringResource(Res.plurals.home_to_buy, count, count)

@Composable
private fun balanceText(balance: HomeBalanceUi): String =
    if (balance.status == HomeBalanceStatusUi.SETTLED) {
        stringResource(Res.string.home_balance_settled)
    } else {
        balance.amount
    }

/** Says which way the money goes and with whom, so the colour is never the only clue. */
@Composable
private fun balanceDetailText(balance: HomeBalanceUi): String {
    val former = stringResource(Res.string.home_former_member)
    val names = balance.people.map { it ?: former }
    val owed = balance.status == HomeBalanceStatusUi.OWED
    return when {
        balance.status == HomeBalanceStatusUi.SETTLED ->
            stringResource(Res.string.home_balance_settled_detail)
        names.size == 1 -> stringResource(
            if (owed) Res.string.home_owes_you_one else Res.string.home_you_owe_one,
            names[0],
        )
        names.size == 2 -> stringResource(
            if (owed) Res.string.home_owe_you_two else Res.string.home_you_owe_two,
            names[0],
            names[1],
        )
        owed -> stringResource(Res.string.home_balance_owed)
        else -> stringResource(Res.string.home_balance_owes)
    }
}
