package com.eyther.lumbridge.features.expenses.presentation.components.bottomsheet

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ActionMenu
import com.eyther.lumbridge.core.presentation.components.menu.model.ActionMenuItem
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderHandle
import com.eyther.lumbridge.core.presentation.components.reorder.ReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.rememberReorderState
import com.eyther.lumbridge.core.presentation.components.reorder.reorderItem
import com.eyther.lumbridge.core.presentation.components.reorder.reorderScroll
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.account_accounts
import com.eyther.lumbridge.features.expenses.generated.resources.account_archive
import com.eyther.lumbridge.features.expenses.generated.resources.account_archived
import com.eyther.lumbridge.features.expenses.generated.resources.account_delete
import com.eyther.lumbridge.features.expenses.generated.resources.account_new
import com.eyther.lumbridge.features.expenses.generated.resources.account_order_note
import com.eyther.lumbridge.features.expenses.generated.resources.account_rename
import com.eyther.lumbridge.features.expenses.generated.resources.account_restore
import com.eyther.lumbridge.features.expenses.presentation.mapper.accountLabel
import com.eyther.lumbridge.features.expenses.presentation.mapper.glyph
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import org.jetbrains.compose.resources.stringResource

/** Select immediately; manage each account in place, as in the shopping-list selector. */
@Composable
fun ExpenseAccountsBottomSheet(
    active: ImmutableList<ExpenseAccountDomain>,
    archived: ImmutableList<ExpenseAccountDomain>,
    manageableAccountIds: ImmutableSet<String>,
    selectedId: String?,
    busy: Boolean,
    error: TextResource?,
    onSelect: (accountId: String) -> Unit,
    onCreate: () -> Unit,
    onEdit: (account: ExpenseAccountDomain) -> Unit,
    onArchive: (account: ExpenseAccountDomain) -> Unit,
    onDelete: (account: ExpenseAccountDomain) -> Unit,
    onReorder: (accountIds: List<String>) -> Unit,
    onDismissError: () -> Unit,
) {
    val canReorder = active.size > 1
    val reorder = rememberReorderState(
        ids = remember(active) { active.map { it.id } },
        orientation = Orientation.Vertical,
        onReorder = onReorder,
    )
    FormBottomSheet(
        title = stringResource(Res.string.account_accounts),
        onAction = onCreate,
        actionLabel = stringResource(Res.string.account_new),
        busy = busy,
        subtitle = if (canReorder) stringResource(Res.string.account_order_note) else null,
        scrolling = Modifier.reorderScroll(reorder),
    ) {
        AccountSelectionGroup(
            accounts = active,
            reorder = if (canReorder) reorder else null,
            manageableAccountIds = manageableAccountIds,
            selectedId = selectedId,
            busy = busy,
            onSelect = onSelect,
            onEdit = onEdit,
            onArchive = onArchive,
            onDelete = onDelete,
        )
        if (archived.isNotEmpty()) {
            Text(
                stringResource(Res.string.account_archived),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AccountSelectionGroup(
                accounts = archived,
                reorder = null,
                manageableAccountIds = manageableAccountIds,
                selectedId = selectedId,
                busy = busy,
                onSelect = onSelect,
                onEdit = onEdit,
                onArchive = onArchive,
                onDelete = onDelete,
            )
        }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

/** @param reorder Null when these have no order to give them. */
@Composable
private fun AccountSelectionGroup(
    accounts: ImmutableList<ExpenseAccountDomain>,
    reorder: ReorderState?,
    manageableAccountIds: ImmutableSet<String>,
    selectedId: String?,
    busy: Boolean,
    onSelect: (accountId: String) -> Unit,
    onEdit: (account: ExpenseAccountDomain) -> Unit,
    onArchive: (account: ExpenseAccountDomain) -> Unit,
    onDelete: (account: ExpenseAccountDomain) -> Unit,
) {
    GroupedSurface {
        val shown = reorder?.arrange(items = accounts, id = { it.id }) ?: accounts
        shown.forEachIndexed { index, account ->
            key(account.id) {
                if (index > 0) LoomDivider()
                Row(
                    modifier = reorder?.let {
                        Modifier.reorderItem(
                            state = it,
                            id = account.id,
                            shape = MaterialTheme.shapes.medium,
                        )
                    } ?: Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    reorder?.let {
                        ReorderHandle(
                            modifier = Modifier.testTag("reorder_account_${account.name}"),
                            state = it,
                            id = account.id,
                            name = accountLabel(account),
                            enabled = !busy,
                        )
                    }
                    NavigationRow(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manage_account_${account.id}")
                            .semantics {
                                selected = account.id == selectedId
                            },
                        title = accountLabel(account),
                        glyph = account.glyph(),
                        description = account.currency,
                        trailingGlyph = if (account.id == selectedId) {
                            Glyph.CHECK
                        } else {
                            Glyph.CHEVRON_RIGHT
                        },
                        onClick = { onSelect(account.id) },
                        enabled = !busy && !account.archived,
                    )
                    if (account.id in manageableAccountIds)
                        ActionMenu(
                            modifier = Modifier.testTag("account_actions_${account.name}"),
                            items = listOf(
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.account_rename),
                                    onClick = { onEdit(account) },
                                    enabled = !busy,
                                ),
                                ActionMenuItem(
                                    text = TextResource.Resource(
                                        if (account.archived) Res.string.account_restore
                                        else Res.string.account_archive,
                                    ),
                                    onClick = { onArchive(account) },
                                    enabled = !busy,
                                ),
                                ActionMenuItem(
                                    text = TextResource.Resource(Res.string.account_delete),
                                    onClick = { onDelete(account) },
                                    enabled = !busy,
                                    destructive = true,
                                ),
                            ),
                        )
                }
            }
        }
    }
}
