package com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.model.DestructiveConfirmationUi
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseActivityDomain
import com.eyther.lumbridge.features.notes.domain.model.HouseNoteDomain
import com.eyther.lumbridge.features.notes.generated.resources.Res
import com.eyther.lumbridge.features.notes.generated.resources.notes_cancel
import com.eyther.lumbridge.features.notes.generated.resources.notes_delete
import com.eyther.lumbridge.features.notes.generated.resources.notes_delete_message
import com.eyther.lumbridge.features.notes.generated.resources.notes_delete_title
import com.eyther.lumbridge.features.notes.presentation.mapper.toUi
import com.eyther.lumbridge.features.notes.presentation.model.HouseActivityUi
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

data class NotesState(
    val userId: String,
    val timeZone: TimeZone,
    val today: LocalDate,
    val notes: ImmutableList<HouseNoteDomain> = persistentListOf(),
    val activity: List<HouseActivityDomain> = emptyList(),
    val members: List<MemberDomain> = emptyList(),
    val loading: Boolean = true,
    val activityLoading: Boolean = true,
    val refreshing: Boolean = false,
    val busy: Boolean = false,
    val form: HouseNoteDomain? = null,
    val deleting: HouseNoteDomain? = null,
    val loadError: TextResource? = null,
    val activityError: TextResource? = null,
    val formError: TextResource? = null,
    val formNotice: TextResource? = null,
    val deleteError: TextResource? = null,
    val feedback: TextResource? = null,
) {
    val news: ImmutableList<HouseActivityUi> = activity
        .map {
            it.toUi(members = members, userId = userId, timeZone = timeZone, today = today)
        }
        .toImmutableList()
    val canSave: Boolean = form != null && form.title.isNotBlank() && !busy
    val deleteConfirmation: DestructiveConfirmationUi? = deleting?.let { note ->
        DestructiveConfirmationUi(
            title = TextResource.Resource(Res.string.notes_delete_title),
            message = TextResource.Resource(
                Res.string.notes_delete_message,
                args = listOf(note.title),
            ),
            confirmText = TextResource.Resource(Res.string.notes_delete),
            cancelText = TextResource.Resource(Res.string.notes_cancel),
        )
    }
}
