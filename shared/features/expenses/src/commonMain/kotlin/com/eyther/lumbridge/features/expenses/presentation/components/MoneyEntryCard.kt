package com.eyther.lumbridge.features.expenses.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.model.MoneyDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.form_amount_label
import org.jetbrains.compose.resources.stringResource

private const val AMOUNT_PLACEHOLDER = "0.00"

// Up to 9999.99; longer sums step down a size to fit.
private const val LARGE_AMOUNT_LENGTH = 7
private val FieldHeight = 48.dp
private val CursorRoom = 4.dp

/**
 * The coloured card a money form starts with: the amount large in the middle, with [header] above
 * it and whatever else belongs to the sum below. [currencyAction] sits right after the amount, and
 * [corner] in the top corner beside it.
 */
@Composable
fun MoneyEntryCard(
    tone: LoomTone,
    amount: String,
    currency: String?,
    enabled: Boolean,
    imeAction: ImeAction,
    onAmount: (amount: String) -> Unit,
    amountModifier: Modifier,
    modifier: Modifier = Modifier,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    currencyAction: (@Composable () -> Unit)? = null,
    corner: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = LoomColors.tone(tone).container,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier.padding(LoomSpacing.content),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            header?.invoke(this)
            CentredBesideCorner(corner = corner) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
                ) {
                    val symbolFollows = MoneyDomain.symbolFollowsAmount()
                    if (currency != null && !symbolFollows) CurrencySymbol(currency = currency)
                    AmountField(
                        modifier = amountModifier.weight(1f, fill = false),
                        amount = amount,
                        enabled = enabled,
                        imeAction = imeAction,
                        onAmount = onAmount,
                    )
                    if (currency != null && symbolFollows) CurrencySymbol(currency = currency)
                    currencyAction?.invoke()
                }
            }
            content()
        }
    }
}

/** Keeps [content] in the middle of the card, until it is so long that it meets [corner]. */
@Composable
private fun CentredBesideCorner(
    corner: (@Composable () -> Unit)?,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = Modifier.fillMaxWidth(),
        contents = listOf(content, corner ?: {}),
    ) { (contentMeasurables, cornerMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0)
        val cornerPlaceable = cornerMeasurables.firstOrNull()?.measure(loose)
        val cornerWidth = cornerPlaceable?.width ?: 0
        val room = constraints.maxWidth - cornerWidth
        val placeable = contentMeasurables.first().measure(loose.copy(maxWidth = room))
        val height = maxOf(placeable.height, cornerPlaceable?.height ?: 0)
        layout(width = constraints.maxWidth, height = height) {
            placeable.placeRelative(
                x = minOf((constraints.maxWidth - placeable.width) / 2, room - placeable.width),
                y = (height - placeable.height) / 2,
            )
            cornerPlaceable?.placeRelative(x = room, y = 0)
        }
    }
}

@Composable
private fun CurrencySymbol(currency: String) {
    Text(
        text = MoneyDomain.symbol(currency),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun AmountField(
    amount: String,
    enabled: Boolean,
    imeAction: ImeAction,
    onAmount: (amount: String) -> Unit,
    modifier: Modifier,
) {
    val focusManager = LocalFocusManager.current
    val typography = MaterialTheme.typography
    val style = if (amount.length <= LARGE_AMOUNT_LENGTH) {
        typography.displayLarge
    } else {
        typography.headlineMedium
    }
        .copy(fontFeatureSettings = "tnum")
    // The field is as wide as its text, so the currency always sits right beside the number.
    val measured = rememberTextMeasurer().measure(
        text = amount.ifEmpty { AMOUNT_PLACEHOLDER },
        style = style,
        maxLines = 1,
        softWrap = false,
    )
    val textWidth = with(LocalDensity.current) { measured.size.width.toDp() }
    CardTextField(
        modifier = modifier.width(maxOf(textWidth + CursorRoom, FieldHeight)),
        value = amount,
        label = stringResource(Res.string.form_amount_label),
        placeholder = AMOUNT_PLACEHOLDER,
        style = style,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(
            onNext = { focusManager.moveFocus(FocusDirection.Next) },
            onDone = { focusManager.clearFocus() },
        ),
        onValue = onAmount,
    )
}

/** A field with no box of its own, for text entered straight onto a coloured card. */
@Composable
internal fun CardTextField(
    value: String,
    label: String,
    placeholder: String,
    style: TextStyle,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    onValue: (value: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        modifier = modifier
            .heightIn(min = FieldHeight)
            .semantics { contentDescription = label },
        value = value,
        onValueChange = onValue,
        enabled = enabled,
        singleLine = true,
        textStyle = style.copy(
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        decorationBox = { field ->
            Box(contentAlignment = Alignment.Center) {
                if (value.isEmpty())
                    Text(
                        text = placeholder,
                        style = style,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                field()
            }
        },
    )
}
