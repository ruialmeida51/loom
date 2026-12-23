package com.eyther.lumbridge.features.wishlists.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LabelledTextField
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.HeadingAction
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_given_before
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_idea_hint
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_new_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_only_you_see
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shared_by
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shared_with
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_show_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_show_idea_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_some_shared
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_will_remind
import com.eyther.lumbridge.features.wishlists.presentation.components.WishlistsPage
import com.eyther.lumbridge.features.wishlists.presentation.mapper.namesText
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource

private const val LONG_NOTICE_DAYS = 14
private const val SHORT_NOTICE_DAYS = 3

/** Ideas for somebody's present, kept to yourself or planned with the others. */
@Composable
fun GiftIdeasScreen(viewModel: WishlistsScreenViewModelContract, personId: String) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val birthday = state.lists.profile(userId = personId).birthday?.next(today = state.today)
    WishlistsPage(state = state, viewModel = viewModel, tag = "gift_ideas_content") {
        giftIdeasItems(
            name = state.member(id = personId)?.name.orEmpty(),
            ideas = state.lists.openIdeas(forUserId = personId).toImmutableList(),
            given = state.lists.givenIdeas(forUserId = personId).toImmutableList(),
            members = state.members,
            coGivers = state.othersThan(id = personId).toImmutableList(),
            userId = state.userId,
            reminderOn = birthday?.let {
                reminderDay(
                    birthday = it,
                    reminder = state.myProfile.reminder,
                    today = state.today,
                )
            },
            busy = state.busy,
            onIdea = { viewModel.onSheet(WishlistSheetUi.Idea(idea = it)) },
            onQuickIdea = { title ->
                viewModel.onQuickIdea(forUserId = personId, title = title)
            },
            onShare = { viewModel.onSheet(WishlistSheetUi.SharedIdeas(forUserId = personId)) },
        )
    }
}

/** The next time Loom speaks up before [birthday], or null when it won't. */
private fun reminderDay(
    birthday: LocalDate,
    reminder: BirthdayReminderDomain,
    today: LocalDate,
): LocalDate? {
    val notices = when (reminder) {
        BirthdayReminderDomain.BOTH -> listOf(LONG_NOTICE_DAYS, SHORT_NOTICE_DAYS)
        BirthdayReminderDomain.TWO_WEEKS -> listOf(LONG_NOTICE_DAYS)
        BirthdayReminderDomain.THREE_DAYS -> listOf(SHORT_NOTICE_DAYS)
        BirthdayReminderDomain.OFF -> emptyList()
    }
    return notices
        .map { birthday.minus(it, DateTimeUnit.DAY) }
        .firstOrNull { it > today }
}

private fun LazyListScope.giftIdeasItems(
    name: String,
    ideas: ImmutableList<GiftIdeaDomain>,
    given: ImmutableList<GiftIdeaDomain>,
    members: ImmutableList<MemberDomain>,
    coGivers: ImmutableList<MemberDomain>,
    userId: String,
    reminderOn: LocalDate?,
    busy: Boolean,
    onIdea: (idea: GiftIdeaDomain) -> Unit,
    onQuickIdea: (title: String) -> Unit,
    onShare: () -> Unit,
) {
    item(key = "secret") {
        QuietNote(
            glyph = Glyph.LOCK,
            text = if (ideas.any { it.shared }) stringResource(Res.string.wish_some_shared, name)
            else stringResource(Res.string.wish_only_you_see),
        )
    }
    if (ideas.isNotEmpty())
        item(key = "ideas") {
            GroupedSurface {
                ideas.forEachIndexed { index, idea ->
                    if (index > 0) LoomDivider()
                    NavigationRow(
                        modifier = Modifier.testTag("idea_${idea.title}"),
                        title = idea.title,
                        description = ideaDetailText(
                            idea = idea,
                            members = members,
                            coGivers = coGivers,
                            userId = userId,
                        ),
                        glyph = Glyph.GIFT,
                        glyphTone = LoomTone.LILAC,
                        // Only its author can change an idea someone shared.
                        enabled = !busy && idea.authorId == userId,
                        onClick = { onIdea(idea) },
                    )
                }
            }
        }
    item(key = "new_idea") { QuickIdeaField(name = name, enabled = !busy, onIdea = onQuickIdea) }
    if (coGivers.isNotEmpty() && ideas.any { it.authorId == userId })
        item(key = "share") {
            GroupedSurface {
                NavigationRow(
                    modifier = Modifier.testTag("share_ideas"),
                    title = stringResource(
                        Res.string.wish_show_idea,
                        namesText(coGivers.map { it.name }),
                    ),
                    description = stringResource(Res.string.wish_show_idea_text, name),
                    glyph = Glyph.HOUSEHOLD,
                    glyphTone = LoomTone.MINT,
                    onClick = onShare,
                )
            }
        }
    reminderOn?.let { day ->
        item(key = "reminder") {
            QuietNote(
                glyph = Glyph.BELL,
                text = stringResource(
                    Res.string.wish_will_remind,
                    calendarDateText(day = day.day, month = day.month),
                ),
            )
        }
    }
    if (given.isNotEmpty()) item(key = "given") { GivenCard(given = given, onIdea = onIdea) }
}

@Composable
private fun ideaDetailText(
    idea: GiftIdeaDomain,
    members: ImmutableList<MemberDomain>,
    coGivers: ImmutableList<MemberDomain>,
    userId: String,
): String? =
    listOfNotNull(
        idea.detail.ifEmpty { null },
        when {
            idea.authorId != userId ->
                stringResource(
                    Res.string.wish_shared_by,
                    members.firstOrNull { it.id == idea.authorId }?.name.orEmpty(),
                )
            idea.shared && coGivers.isNotEmpty() ->
                stringResource(
                    Res.string.wish_shared_with,
                    namesText(coGivers.map { it.name }),
                )
            else -> null
        },
    )
        .joinToString()
        .ifEmpty { null }

/** Catches an idea the moment somebody says it, without opening a form. */
@Composable
private fun QuickIdeaField(name: String, enabled: Boolean, onIdea: (title: String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val add = {
        onIdea(text)
        text = ""
    }
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall)) {
        LabelledTextField(
            modifier = Modifier.testTag("quick_idea"),
            label = stringResource(Res.string.wish_new_idea),
            value = text,
            enabled = enabled,
            supportingText = if (text.isEmpty()) stringResource(Res.string.wish_idea_hint, name)
            else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { add() }),
            trailingIcon = if (text.isBlank()) null
            else {
                {
                    HeadingAction(
                        modifier = Modifier.testTag("save_quick_idea"),
                        glyph = Glyph.CHECK,
                        label = stringResource(Res.string.wish_new_idea),
                        onClick = add,
                    )
                }
            },
            onValueChange = { text = it.take(WishDomain.MAX_TITLE_LENGTH) },
        )
    }
}

@Composable
private fun GivenCard(
    given: ImmutableList<GiftIdeaDomain>,
    onIdea: (idea: GiftIdeaDomain) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        GroupLabel(text = stringResource(Res.string.wish_given_before))
        GroupedSurface {
            given.forEachIndexed { index, idea ->
                if (index > 0) LoomDivider()
                NavigationRow(
                    title = idea.title,
                    value = idea.givenOn?.let { monthYearText(it) },
                    onClick = { onIdea(idea) },
                )
            }
        }
    }
}
