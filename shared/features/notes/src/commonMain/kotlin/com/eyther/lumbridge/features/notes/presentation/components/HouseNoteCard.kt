package com.eyther.lumbridge.features.notes.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.IconTile
import com.eyther.lumbridge.core.presentation.components.LoomCard
import com.eyther.lumbridge.core.presentation.components.PillRowAction
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.notes_call
import com.eyther.lumbridge.features.notes.generated.resources.notes_copy
import com.eyther.lumbridge.features.notes.presentation.mapper.glyph
import com.eyther.lumbridge.features.notes.presentation.mapper.label
import com.eyther.lumbridge.features.notes.presentation.mapper.tone
import kotlinx.coroutines.flow.filter
import org.jetbrains.compose.resources.stringResource

private val NoteTileSize = 40.dp
private const val CARD_BODY_LINES = 8

/** One note, opened to change it. Wi-Fi leads with its password and a contact with a call. */
@Composable
internal fun HouseNoteCard(
    note: HouseNoteDomain,
    onCopy: () -> Unit,
    onCall: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LoomCard(
        modifier = modifier.testTag("note_${note.id}"),
        onClick = onEdit,
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        if (note.kind == HouseNoteKindDomain.WIFI) WifiDetails(note = note, onCopy = onCopy)
        else NoteDetails(note = note, onCall = onCall)
    }
}

@Composable
private fun WifiDetails(note: HouseNoteDomain, onCopy: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
    ) {
        LoomIcon(
            modifier = Modifier.size(22.dp),
            glyph = Glyph.WIFI,
            tint = MaterialTheme.colorScheme.primary,
            decorative = true,
        )
        Text(
            modifier = Modifier.weight(1f),
            text = stringResource(note.kind.label()),
            style = MaterialTheme.typography.titleMedium,
        )
        if (note.value.isNotEmpty())
            PillRowAction(label = stringResource(Res.string.notes_copy), onClick = onCopy)
    }
    Column {
        listOf(note.title, note.value)
            .filter { it.isNotEmpty() }
            .forEach { Text(text = it, style = MaterialTheme.typography.bodyLarge) }
    }
    if (note.body.isNotEmpty()) NoteText(text = note.body)
}

@Composable
private fun NoteDetails(note: HouseNoteDomain, onCall: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconTile(glyph = note.kind.glyph(), size = NoteTileSize, tone = note.kind.tone())
        Spacer(Modifier.weight(1f))
        if (note.kind == HouseNoteKindDomain.CONTACT && note.value.isNotEmpty())
            HeadingAction(
                glyph = Glyph.PHONE,
                label = stringResource(Res.string.notes_call, note.title),
                onClick = onCall,
            )
    }
    Text(text = note.title, style = MaterialTheme.typography.titleMedium)
    Column {
        listOf(note.body, note.value)
            .filter { it.isNotEmpty() }
            .forEach { NoteText(text = it) }
    }
}

@Composable
private fun NoteText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = CARD_BODY_LINES,
        overflow = TextOverflow.Ellipsis,
    )
}
