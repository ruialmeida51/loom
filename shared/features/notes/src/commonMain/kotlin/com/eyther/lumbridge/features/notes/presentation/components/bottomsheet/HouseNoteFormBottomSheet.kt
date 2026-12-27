package com.eyther.lumbridge.features.notes.presentation.components.bottomsheet

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteKindDomain
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.notes_edit_title
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_details
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_kind
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_name
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_network
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_password
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_phone
import com.eyther.lumbridge.features.notes.generated.resources.notes_field_who
import com.eyther.lumbridge.features.notes.generated.resources.notes_new
import com.eyther.lumbridge.features.notes.generated.resources.notes_shared
import com.eyther.lumbridge.features.notes.presentation.mapper.glyph
import com.eyther.lumbridge.features.notes.presentation.mapper.label
import org.jetbrains.compose.resources.stringResource

@Composable
fun HouseNoteFormBottomSheet(
    note: HouseNoteDomain,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    notice: TextResource?,
    onKind: (kind: HouseNoteKindDomain) -> Unit,
    onTitle: (value: String) -> Unit,
    onBody: (value: String) -> Unit,
    onValue: (value: String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
    menu: (@Composable () -> Unit)?,
) {
    FormBottomSheet(
        title = stringResource(
            if (note.isNew) Res.string.notes_new else Res.string.notes_edit_title,
        ),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = canSave,
        busy = busy,
        menu = menu,
        actionModifier = Modifier.testTag("save_note"),
    ) {
        GroupedSurface {
            ChoiceRow(
                title = stringResource(Res.string.notes_field_kind),
                tag = "note_kind",
                glyph = note.kind.glyph(),
                choices = HouseNoteKindDomain.entries,
                selected = note.kind,
                label = { kind -> stringResource(kind.label()) },
                enabled = !busy,
                onSelected = onKind,
            )
        }
        LabelledTextField(
            modifier = Modifier.testTag("note_title"),
            label = stringResource(
                when (note.kind) {
                    HouseNoteKindDomain.WIFI -> Res.string.notes_field_network
                    HouseNoteKindDomain.CONTACT -> Res.string.notes_field_who
                    HouseNoteKindDomain.KEY,
                    HouseNoteKindDomain.BINS,
                    HouseNoteKindDomain.OTHER,
                    -> Res.string.notes_field_name
                },
            ),
            value = note.title,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(
                // Network names are case sensitive.
                capitalization = if (note.kind == HouseNoteKindDomain.WIFI) {
                    KeyboardCapitalization.None
                } else {
                    KeyboardCapitalization.Sentences
                },
            ),
            onValueChange = onTitle,
        )
        when (note.kind) {
            HouseNoteKindDomain.WIFI ->
                LabelledTextField(
                    modifier = Modifier.testTag("note_value"),
                    label = stringResource(Res.string.notes_field_password),
                    value = note.value,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false,
                    ),
                    onValueChange = onValue,
                )
            HouseNoteKindDomain.CONTACT ->
                LabelledTextField(
                    modifier = Modifier.testTag("note_value"),
                    label = stringResource(Res.string.notes_field_phone),
                    value = note.value,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    onValueChange = onValue,
                )
            HouseNoteKindDomain.KEY,
            HouseNoteKindDomain.BINS,
            HouseNoteKindDomain.OTHER,
            -> Unit
        }
        LabelledTextField(
            modifier = Modifier.testTag("note_body"),
            label = stringResource(Res.string.notes_field_details),
            value = note.body,
            enabled = !busy,
            maxLines = MAX_VISIBLE_LINES,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onValueChange = onBody,
        )
        QuietNote(glyph = Glyph.HOUSEHOLD, text = stringResource(Res.string.notes_shared))
        notice?.let { DraftNotice(message = it) }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
    }
}

private const val MAX_VISIBLE_LINES = 6
