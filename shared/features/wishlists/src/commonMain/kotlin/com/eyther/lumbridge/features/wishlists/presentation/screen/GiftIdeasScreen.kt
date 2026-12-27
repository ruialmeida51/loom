package com.eyther.lumbridge.features.wishlists.presentation.screen

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.TitledGroup
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.joinedText
import com.eyther.lumbridge.core.presentation.resources.monthYearText
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_given_before
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_new_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_only_you_see
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shared_by
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_shared_with
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_show_idea
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_show_idea_text
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_some_shared
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_will_remind
import com.eyther.lumbridge.features.wishlists.presentation.components.WishlistsPage
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource

private const val LONG_NOTICE_DAYS = 14
private const val SHORT_NOTICE_DAYS = 3

/** Ideas for somebody's present, kept to yourself or planned with the others. */
@Composable
fun GiftIdeasScreen(
    viewModel: GiftIdeasScreenViewModelContract,
    onAddIdea: (person: MemberDomain) -> Unit,
    onIdea: (idea: GiftIdeaDomain, person: MemberDomain) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val page = state.page
    val birthday = page.lists.profile(userId = state.personId).birthday?.next(today = page.today)
    WishlistsPage(
        page = page,
        tag = "gift_ideas_content",
        onRefresh = viewModel::onRefresh,
        onDismissError = viewModel::onDismissError,
        onFeedbackDismissed = viewModel::onFeedbackDismissed,
        showsActionError = !state.showsSharing,
        floatingActionButton = {
            state.person?.let { person ->
                AddFab(
                    modifier = Modifier.testTag("add_idea"),
                    label = stringResource(Res.string.wish_new_idea),
                    onClick = { onAddIdea(person) },
                )
            }
        },
    ) {
        giftIdeasItems(
            name = state.person?.name.orEmpty(),
            ideas = state.ideas,
            given = state.given,
            members = page.members,
            coGivers = state.coGivers,
            userId = page.userId,
            reminderOn = birthday?.let {
                reminderDay(
                    birthday = it,
                    reminder = page.myProfile.reminder,
                    today = page.today,
                )
            },
            canOpen = !page.busy && state.person != null,
            onIdea = { idea -> state.person?.let { person -> onIdea(idea, person) } },
            onShare = viewModel::onOpenSharing,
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
    canOpen: Boolean,
    onIdea: (idea: GiftIdeaDomain) -> Unit,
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
                        enabled = canOpen && idea.authorId == userId,
                        onClick = { onIdea(idea) },
                    )
                }
            }
        }
    if (coGivers.isNotEmpty() && ideas.any { it.authorId == userId })
        item(key = "share") {
            GroupedSurface {
                NavigationRow(
                    modifier = Modifier.testTag("share_ideas"),
                    title = stringResource(
                        Res.string.wish_show_idea,
                        joinedText(coGivers.map { it.name }),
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
    if (given.isNotEmpty())
        item(key = "given") {
            GivenCard(given = given, userId = userId, enabled = canOpen, onIdea = onIdea)
        }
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
                    joinedText(coGivers.map { it.name }),
                )
            else -> null
        },
    )
        .joinToString()
        .ifEmpty { null }

@Composable
private fun GivenCard(
    given: ImmutableList<GiftIdeaDomain>,
    userId: String,
    enabled: Boolean,
    onIdea: (idea: GiftIdeaDomain) -> Unit,
) {
    TitledGroup(
        modifier = Modifier.padding(top = LoomSpacing.small),
        title = stringResource(Res.string.wish_given_before),
    ) {
        GroupedSurface {
            given.forEachIndexed { index, idea ->
                if (index > 0) LoomDivider()
                NavigationRow(
                    title = idea.title,
                    value = idea.givenOn?.let { monthYearText(it) },
                    enabled = enabled && idea.authorId == userId,
                    onClick = { onIdea(idea) },
                )
            }
        }
    }
}
