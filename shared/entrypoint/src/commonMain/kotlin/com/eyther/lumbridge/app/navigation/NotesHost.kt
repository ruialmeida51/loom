package com.eyther.lumbridge.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.sheet.NotesSheetHost
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.features.notes.presentation.screen.NotesScreen
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract
import com.eyther.lumbridge.shared.entrypoint.generated.resources.Res
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_new_note
import com.eyther.lumbridge.shared.entrypoint.generated.resources.toolbar_notes
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** What the home looks up and what everyone did, one tab each. */
@Composable
internal fun NotesHost(startOnNews: Boolean, onBack: () -> Unit) {
    val viewModel: NotesScreenViewModelContract = koinViewModel()
    FlowScaffold(
        title = stringResource(Res.string.toolbar_notes),
        onBack = onBack,
        actions = {
            HeadingAction(
                modifier = Modifier.testTag("add_note"),
                glyph = Glyph.PLUS,
                label = stringResource(Res.string.toolbar_new_note),
                onClick = viewModel::onAddNote,
            )
        },
    ) {
        NotesSheetHost(viewModel = viewModel) {
            NotesScreen(viewModel = viewModel, startOnNews = startOnNews)
        }
    }
}
