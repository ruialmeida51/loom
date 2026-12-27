package com.eyther.lumbridge.features.notes.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.DestructiveConfirmation
import com.eyther.lumbridge.core.presentation.components.DrawnEmptyState
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingRows
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SegmentedTab
import com.eyther.lumbridge.core.presentation.components.SegmentedTabs
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.drawing.LoomDrawing
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.activity_empty
import com.eyther.lumbridge.features.notes.generated.resources.notes_empty_text
import com.eyther.lumbridge.features.notes.generated.resources.notes_empty_title
import com.eyther.lumbridge.features.notes.generated.resources.notes_new
import com.eyther.lumbridge.features.notes.generated.resources.notes_tab
import com.eyther.lumbridge.features.notes.generated.resources.notes_whats_new
import com.eyther.lumbridge.features.notes.generated.resources.ui_try_again
import com.eyther.lumbridge.features.notes.presentation.components.HouseActivityRow
import com.eyther.lumbridge.features.notes.presentation.components.HouseNoteCard
import com.eyther.lumbridge.features.notes.presentation.mapper.inCardRows
import com.eyther.lumbridge.features.notes.presentation.mapper.phoneLink
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

private const val NOTES_TAB = 0
private const val NEWS_TAB = 1

/** What the home looks up, and what everybody has been doing. */
@Composable
fun NotesScreen(viewModel: NotesScreenViewModelContract, startOnNews: Boolean) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val clipboard = LocalClipboardManager.current
    val links = LocalUriHandler.current
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRefresh,
        snackbarHost = {
            SuccessSnackbar(message = state.feedback, onDismiss = viewModel::onFeedbackDismissed)
        },
        floatingActionButton = {
            AddFab(
                modifier = Modifier.testTag("add_note"),
                label = stringResource(Res.string.notes_new),
                onClick = viewModel::onAddNote,
            )
        },
    ) {
        InnerNotesScreen(
            startOnNews = startOnNews,
            notes = state.notes,
            news = state.news,
            notesLoading = state.loading,
            newsLoading = state.activityLoading,
            notesError = state.loadError,
            newsError = state.activityError,
            onRetry = viewModel::onRefresh,
            onCopy = { note ->
                clipboard.setText(AnnotatedString(note.value))
                viewModel.onPasswordCopied()
            },
            // A tablet without a dialler has nothing to open the number with.
            onCall = { note -> runCatching { links.openUri(phoneLink(phone = note.value)) } },
            onEdit = viewModel::onEditNote,
        )
    }
    state.deleteConfirmation?.let { confirmation ->
        DestructiveConfirmation(
            confirmation = confirmation,
            busy = state.busy,
            confirmationTag = "confirm_delete_note",
            onConfirm = viewModel::onConfirmDelete,
            onDismiss = viewModel::onDismissDelete,
            error = state.deleteError,
        )
    }
}

@Composable
private fun InnerNotesScreen(
    startOnNews: Boolean,
    notes: ImmutableList<HouseNoteDomain>,
    news: ImmutableList<HouseActivityUi>,
    notesLoading: Boolean,
    newsLoading: Boolean,
    notesError: TextResource?,
    newsError: TextResource?,
    onRetry: () -> Unit,
    onCopy: (note: HouseNoteDomain) -> Unit,
    onCall: (note: HouseNoteDomain) -> Unit,
    onEdit: (note: HouseNoteDomain) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(if (startOnNews) NEWS_TAB else NOTES_TAB) }
    val error = if (tab == NOTES_TAB) notesError else newsError
    val loading = if (tab == NOTES_TAB) notesLoading else newsLoading
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("notes_content"),
        contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        item(key = "tabs") {
            SegmentedTabs(
                tabs = listOf(
                    SegmentedTab(label = stringResource(Res.string.notes_tab), tag = "tab_notes"),
                    SegmentedTab(
                        label = stringResource(Res.string.notes_whats_new),
                        tag = "tab_news",
                    ),
                ),
                selectedIndex = tab,
                onSelect = { tab = it },
            )
        }
        error?.let { message ->
            item(key = "error") {
                RetryNotice(
                    message = message,
                    onRetry = onRetry,
                    retryText = stringResource(Res.string.ui_try_again),
                )
            }
        }
        when {
            loading -> item(key = "loading") { LoadingRows() }
            tab == NEWS_TAB -> newsItems(news = news, failed = newsError != null)
            notes.isEmpty() ->
                if (notesError == null)
                    item(key = "empty") {
                        DrawnEmptyState(
                            drawing = LoomDrawing.NOTEPAD,
                            tone = LoomTone.SKY,
                            title = stringResource(Res.string.notes_empty_title),
                            description = stringResource(Res.string.notes_empty_text),
                        )
                    }
            else ->
                items(items = notes.inCardRows(), key = { row -> row.first().id }) { row ->
                    Row(
                        modifier = Modifier.height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.content),
                    ) {
                        row.forEach { note ->
                            HouseNoteCard(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                note = note,
                                onCopy = { onCopy(note) },
                                onCall = { onCall(note) },
                                onEdit = { onEdit(note) },
                            )
                        }
                    }
                }
        }
    }
}

private fun LazyListScope.newsItems(news: ImmutableList<HouseActivityUi>, failed: Boolean) {
    if (news.isEmpty()) {
        if (!failed)
            item(key = "no_news") {
                Text(
                    text = stringResource(Res.string.activity_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        return
    }
    item(key = "news") {
        GroupedSurface {
            news.forEachIndexed { index, item ->
                if (index > 0) LoomDivider()
                HouseActivityRow(item = item)
            }
        }
    }
}
