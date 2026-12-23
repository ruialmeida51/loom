package com.eyther.lumbridge.features.wishlists.presentation.components.bottomsheet

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.presentation.components.DestructiveButton
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.bottomsheet.FormBottomSheet
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_delete
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_edit_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_field_idea_detail
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_field_title
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_given
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_given_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_new_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shared_with
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_some_shared
import com.eyther.lumbridge.features.wishlists.presentation.mapper.namesText
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun GiftIdeaBottomSheet(
    idea: GiftIdeaDomain,
    coGivers: ImmutableList<MemberDomain>,
    ownerName: String,
    today: LocalDate,
    busy: Boolean,
    error: TextResource?,
    onChange: (idea: GiftIdeaDomain) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    onDismissError: () -> Unit,
) {
    val isNew = idea.version == 0L
    FormBottomSheet(
        title = stringResource(if (isNew) Res.string.wish_new_idea else Res.string.wish_edit_idea),
        onAction = onSave,
        onDismiss = onClose,
        actionEnabled = idea.title.isNotBlank(),
        busy = busy,
        actionModifier = Modifier.testTag("save_idea"),
    ) {
        LabelledTextField(
            modifier = Modifier.testTag("idea_title"),
            label = stringResource(Res.string.wish_field_title),
            value = idea.title,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onValueChange = { onChange(idea.copy(title = it)) },
        )
        LabelledTextField(
            modifier = Modifier.testTag("idea_detail"),
            label = stringResource(Res.string.wish_field_idea_detail),
            value = idea.detail,
            enabled = !busy,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onValueChange = { onChange(idea.copy(detail = it)) },
        )
        GroupedSurface {
            if (coGivers.isNotEmpty()) {
                SwitchRow(
                    modifier = Modifier.testTag("idea_shared"),
                    title = stringResource(
                        Res.string.wish_shared_with,
                        namesText(coGivers.map { it.name }),
                    ),
                    description = stringResource(Res.string.wish_some_shared, ownerName),
                    glyph = Glyph.HOUSEHOLD,
                    checked = idea.shared,
                    enabled = !busy,
                    onCheckedChange = { onChange(idea.copy(shared = it)) },
                )
                LoomDivider()
            }
            SwitchRow(
                modifier = Modifier.testTag("idea_given"),
                title = stringResource(Res.string.wish_given),
                description = stringResource(Res.string.wish_given_text),
                glyph = Glyph.CHECK,
                checked = idea.givenOn != null,
                enabled = !busy,
                onCheckedChange = { given ->
                    onChange(idea.copy(givenOn = if (given) today else null))
                },
            )
        }
        error?.let { ErrorNotice(message = it, onDismiss = onDismissError) }
        if (!isNew)
            DestructiveButton(
                modifier = Modifier.fillMaxWidth().testTag("delete_idea"),
                text = stringResource(Res.string.wish_delete),
                enabled = !busy,
                onClick = onDelete,
            )
    }
}
