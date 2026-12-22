package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.extensions.shimmer
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_balance
import com.eyther.lumbridge.features.home.generated.resources.home_balance_owed
import com.eyther.lumbridge.features.home.generated.resources.home_balance_owes
import com.eyther.lumbridge.features.home.generated.resources.home_balance_settled
import com.eyther.lumbridge.features.home.generated.resources.home_bill_when
import com.eyther.lumbridge.features.home.generated.resources.home_counterparty_owes_you
import com.eyther.lumbridge.features.home.generated.resources.home_counterparty_you_owe
import com.eyther.lumbridge.features.home.generated.resources.home_former_member
import com.eyther.lumbridge.features.home.generated.resources.home_next_bill
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceStatusUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBillUi
import com.eyther.lumbridge.features.home.presentation.model.HomeCounterpartyUi
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private val TileFooterHeight = 24.dp
private val MemberAvatarSize = 24.dp

/**
 * Money at a glance: where the user stands and the next bill, side by side. A null [balance] is
 * still loading; without a [bill] the balance takes the whole row.
 */
@Composable
internal fun HomeTiles(
    balance: HomeBalanceUi?,
    bill: HomeBillUi?,
    billLoading: Boolean,
    onMoney: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val tile = Modifier.weight(1f).fillMaxHeight()
        if (balance == null) TileLoading(tile)
        else BalanceTile(modifier = tile, balance = balance, onClick = onMoney)
        when {
            billLoading -> TileLoading(tile)
            bill != null -> BillTile(modifier = tile, bill = bill, onClick = onMoney)
        }
    }
}

@Composable
private fun BalanceTile(balance: HomeBalanceUi, onClick: () -> Unit, modifier: Modifier) {
    val settled = balance.status == HomeBalanceStatusUi.SETTLED
    Tile(
        modifier = modifier.testTag("home_balance_card"),
        label = stringResource(
            when (balance.status) {
                HomeBalanceStatusUi.OWED -> Res.string.home_balance_owed
                HomeBalanceStatusUi.OWES -> Res.string.home_balance_owes
                HomeBalanceStatusUi.SETTLED -> Res.string.home_balance
            },
        ),
        value = if (settled) stringResource(Res.string.home_balance_settled) else balance.amount,
        valueColor = when (balance.status) {
            HomeBalanceStatusUi.OWED -> LoomColors.positive
            HomeBalanceStatusUi.OWES -> MaterialTheme.colorScheme.error
            HomeBalanceStatusUi.SETTLED -> MaterialTheme.colorScheme.onSurface
        },
        valueTag = "home_balance_amount",
        onClick = onClick,
        footer = if (balance.counterparties.isEmpty()) {
            null
        } else {
            { Counterparties(people = balance.counterparties) }
        },
    )
}

@Composable
private fun BillTile(bill: HomeBillUi, onClick: () -> Unit, modifier: Modifier) {
    Tile(
        modifier = modifier.testTag("home_bill_card"),
        label = stringResource(Res.string.home_next_bill),
        value = bill.amount,
        valueColor = MaterialTheme.colorScheme.onSurface,
        valueTag = "home_bill_amount",
        onClick = onClick,
    ) {
        Text(
            text = stringResource(
                Res.string.home_bill_when,
                bill.title,
                calendarDateText(day = bill.date.day, month = bill.date.month),
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Tile(
    label: String,
    value: String,
    valueColor: Color,
    valueTag: String,
    onClick: () -> Unit,
    modifier: Modifier,
    footer: (@Composable () -> Unit)?,
) {
    LoomCard(
        modifier = modifier,
        onClick = onClick,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            modifier = Modifier.testTag(valueTag),
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = valueColor,
        )
        if (footer != null)
            Box(
                modifier = Modifier.heightIn(min = TileFooterHeight),
                contentAlignment = Alignment.CenterStart,
            ) {
                footer()
            }
    }
}

/** Avatars say who the balance is with; one person is named, and all of them are read aloud. */
@Composable
private fun Counterparties(people: ImmutableList<HomeCounterpartyUi>) {
    val former = stringResource(Res.string.home_former_member)
    val description = people
        .map { person ->
            stringResource(
                if (person.owesYou) Res.string.home_counterparty_owes_you
                else Res.string.home_counterparty_you_owe,
                person.name ?: former,
                person.amount,
            )
        }
        .joinToString(separator = ", ")
    Row(
        modifier = Modifier.semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        people.forEach { person ->
            MemberAvatar(
                modifier = Modifier.size(MemberAvatarSize),
                memberId = person.memberId,
                name = person.name,
                picturePath = person.avatarPath,
            )
        }
        people.singleOrNull()?.let { person ->
            Text(
                text = person.name ?: former,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TileLoading(modifier: Modifier) {
    LoomCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(80.dp).height(14.dp).shimmer(true, shape = CircleShape))
            Box(
                Modifier
                    .width(104.dp)
                    .height(26.dp)
                    .shimmer(true, shape = MaterialTheme.shapes.small),
            )
            Box(Modifier.width(64.dp).height(20.dp).shimmer(true, shape = CircleShape))
        }
    }
}
