package com.eyther.lumbridge.features.wishlists.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupLabel
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.MemberAvatar
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.QuietNote
import com.eyther.lumbridge.core.presentation.components.SwitchRow
import com.eyther.lumbridge.core.presentation.components.ToneCard
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.icon.LoomIcon
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenu
import com.eyther.lumbridge.core.presentation.components.menu.LoomMenuItem
import com.eyther.lumbridge.core.presentation.components.menu.rememberActionMenuState
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.calendarDateText
import com.eyther.lumbridge.core.presentation.resources.calendarMonthText
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.core.presentation.theme.LoomColors
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.generated.resources.Res
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_in
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_in_days
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthday_today
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_birthdays
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_count
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_for
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_list_private
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_mine
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_my_birthday
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_my_birthday_off
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_my_birthday_on
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_my_ideas
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_new_count
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_no_ideas
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_no_wishes
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_only_you
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_overview_empty
import com.eyther.lumbridge.features.wishlists.generated.resources.wish_remind_me
import com.eyther.lumbridge.features.wishlists.presentation.components.WishlistsPage
import com.eyther.lumbridge.features.wishlists.presentation.mapper.text
import com.eyther.lumbridge.features.wishlists.presentation.model.WishlistSheetUi
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val BirthdayAvatarSize = 52.dp
private val PersonAvatarSize = 44.dp
private const val BIRTHDAY_CARD_DAYS = 60

/** Everyone's wishes, the ideas kept for them, and the birthdays to come. */
@Composable
fun WishlistsScreen(
    viewModel: WishlistsScreenViewModelContract,
    onPerson: (memberId: String) -> Unit,
    onMine: () -> Unit,
    onIdeas: (memberId: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    WishlistsPage(state = state, viewModel = viewModel, tag = "wishlists_content") {
        wishlistsItems(
            lists = state.lists,
            others = state.others,
            me = state.member(id = state.userId),
            userId = state.userId,
            today = state.today,
            nextBirthday = state.nextBirthday,
            reminder = state.myProfile.reminder,
            myBirthday = state.myProfile.birthday,
            busy = state.busy,
            onPerson = onPerson,
            onMine = onMine,
            onIdeas = onIdeas,
            onReminder = viewModel::onReminder,
            onBirthday = { on ->
                if (on)
                    viewModel.onSheet(
                        sheet = WishlistSheetUi.Birthday(
                            birthday = BirthdayDomain(
                                month = state.today.month.number,
                                day = state.today.day,
                            ),
                        ),
                    )
                else viewModel.onBirthdayRemoved()
            },
        )
    }
}

private fun LazyListScope.wishlistsItems(
    lists: WishlistsDomain,
    others: ImmutableList<MemberDomain>,
    me: MemberDomain?,
    userId: String,
    today: LocalDate,
    nextBirthday: Pair<MemberDomain, LocalDate>?,
    reminder: BirthdayReminderDomain,
    myBirthday: BirthdayDomain?,
    busy: Boolean,
    onPerson: (memberId: String) -> Unit,
    onMine: () -> Unit,
    onIdeas: (memberId: String) -> Unit,
    onReminder: (reminder: BirthdayReminderDomain) -> Unit,
    onBirthday: (on: Boolean) -> Unit,
) {
    nextBirthday?.let { (person, day) ->
        val daysLeft = today.daysUntil(day)
        if (daysLeft <= BIRTHDAY_CARD_DAYS)
            item(key = "birthday") {
                BirthdayCard(
                    person = person,
                    day = day,
                    daysLeft = daysLeft,
                    listVisible = lists.profile(userId = person.id).visible,
                    onClick = { onPerson(person.id) },
                )
            }
    }
    item(key = "people") {
        GroupedSurface {
            others.forEach { person ->
                PersonRow(
                    person = person,
                    title = person.name,
                    description = listSummaryText(
                        lists = lists,
                        personId = person.id,
                        today = today,
                    ),
                    enabled = lists.profile(userId = person.id).visible,
                    onClick = { onPerson(person.id) },
                )
                LoomDivider()
            }
            PersonRow(
                person = me,
                title = stringResource(Res.string.wish_mine),
                description = countText(count = lists.openWishes(ownerId = userId).size),
                enabled = true,
                onClick = onMine,
            )
        }
    }
    if (others.isEmpty())
        item(key = "alone") {
            QuietNote(
                glyph = Glyph.HOUSEHOLD,
                text = stringResource(Res.string.wish_overview_empty),
            )
        }
    else
        item(key = "ideas") { IdeasSection(lists = lists, others = others, onIdeas = onIdeas) }
    item(key = "birthdays") {
        BirthdaysSection(
            reminder = reminder,
            birthday = myBirthday,
            busy = busy,
            onReminder = onReminder,
            onBirthday = onBirthday,
        )
    }
}

@Composable
private fun BirthdayCard(
    person: MemberDomain,
    day: LocalDate,
    daysLeft: Int,
    listVisible: Boolean,
    onClick: () -> Unit,
) {
    val tone = LoomColors.tone(LoomTone.ROSE)
    ToneCard(
        modifier = Modifier.testTag("birthday_card"),
        tone = LoomTone.ROSE,
        enabled = listVisible,
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LoomSpacing.medium),
        ) {
            MemberAvatar(
                memberId = person.id,
                name = person.name,
                picturePath = person.avatarPath,
                size = BirthdayAvatarSize,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (daysLeft == 0) {
                        stringResource(Res.string.wish_birthday_today, person.name)
                    } else {
                        pluralStringResource(
                            Res.plurals.wish_birthday_in_days,
                            daysLeft,
                            daysLeft,
                            person.name,
                        )
                    },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = weekdayDateText(day),
                    style = MaterialTheme.typography.bodyMedium,
                    color = tone.content,
                )
            }
            if (listVisible)
                LoomIcon(
                    modifier = Modifier.size(20.dp),
                    glyph = Glyph.CHEVRON_RIGHT,
                    tint = tone.content,
                    decorative = true,
                )
        }
    }
}

@Composable
private fun PersonRow(
    person: MemberDomain?,
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    NavigationRow(
        modifier = Modifier.testTag("wishlist_$title"),
        title = title,
        description = description,
        enabled = enabled,
        leading = {
            MemberAvatar(
                memberId = person?.id.orEmpty(),
                name = person?.name,
                picturePath = person?.avatarPath,
                size = PersonAvatarSize,
            )
        },
        onClick = onClick,
    )
}

/** "5 wishes, 2 new" or "3 wishes, birthday in May". */
@Composable
private fun listSummaryText(lists: WishlistsDomain, personId: String, today: LocalDate): String {
    val profile = lists.profile(userId = personId)
    if (!profile.visible) return stringResource(Res.string.wish_list_private)
    val wishes = lists.listedWishes(ownerId = personId)
    val newCount = lists.newWishCount(ownerId = personId, today = today)
    val extra = when {
        newCount > 0 -> pluralStringResource(Res.plurals.wish_new_count, newCount, newCount)
        profile.birthday != null ->
            stringResource(
                Res.string.wish_birthday_in,
                calendarMonthText(profile.birthday.next(today = today)),
            )
        else -> null
    }
    return listOfNotNull(countText(count = wishes.size), extra).joinToString()
}

@Composable
private fun countText(count: Int): String =
    if (count == 0) stringResource(Res.string.wish_no_wishes)
    else pluralStringResource(Res.plurals.wish_count, count, count)

@Composable
private fun IdeasSection(
    lists: WishlistsDomain,
    others: ImmutableList<MemberDomain>,
    onIdeas: (memberId: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                modifier = Modifier.weight(1f).semantics { heading() },
                text = stringResource(Res.string.wish_my_ideas),
                style = MaterialTheme.typography.titleLarge,
            )
            if (!lists.sharesIdeas) {
                LoomIcon(
                    modifier = Modifier.size(16.dp),
                    glyph = Glyph.LOCK,
                    tint = colors.onSurfaceVariant,
                    decorative = true,
                )
                Text(
                    text = stringResource(Res.string.wish_only_you),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        GroupedSurface {
            others.forEachIndexed { index, person ->
                if (index > 0) LoomDivider()
                NavigationRow(
                    modifier = Modifier.testTag("ideas_${person.name}"),
                    title = stringResource(Res.string.wish_for, person.name),
                    description = lists
                        .openIdeas(forUserId = person.id)
                        .joinToString { it.title }
                        .ifEmpty { stringResource(Res.string.wish_no_ideas) },
                    glyph = Glyph.GIFT,
                    glyphTone = LoomTone.LILAC,
                    onClick = { onIdeas(person.id) },
                )
            }
        }
    }
}

@Composable
private fun BirthdaysSection(
    reminder: BirthdayReminderDomain,
    birthday: BirthdayDomain?,
    busy: Boolean,
    onReminder: (reminder: BirthdayReminderDomain) -> Unit,
    onBirthday: (on: Boolean) -> Unit,
) {
    val menu = rememberActionMenuState()
    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.small)) {
        GroupLabel(text = stringResource(Res.string.wish_birthdays))
        GroupedSurface {
            NavigationRow(
                modifier = Modifier.testTag("birthday_reminder"),
                title = stringResource(Res.string.wish_remind_me),
                description = reminder.text(),
                glyph = Glyph.BELL,
                glyphTone = LoomTone.MINT,
                enabled = !busy,
                onClick = menu::show,
                trailingContent = {
                    Box {
                        LoomIcon(glyph = Glyph.CHEVRON_DOWN, decorative = true)
                        LoomMenu(expanded = menu.expanded, onDismiss = menu::dismiss) {
                            BirthdayReminderDomain.entries.forEach { choice ->
                                LoomMenuItem(
                                    text = choice.text(),
                                    selected = choice == reminder,
                                    onClick = {
                                        menu.dismiss()
                                        onReminder(choice)
                                    },
                                )
                            }
                        }
                    }
                },
            )
            LoomDivider()
            SwitchRow(
                modifier = Modifier.testTag("my_birthday"),
                title = stringResource(Res.string.wish_my_birthday),
                description = if (birthday == null) {
                    stringResource(Res.string.wish_my_birthday_off)
                } else {
                    stringResource(
                        Res.string.wish_my_birthday_on,
                        calendarDateText(day = birthday.day, month = Month(birthday.month)),
                    )
                },
                glyph = Glyph.CALENDAR,
                checked = birthday != null,
                enabled = !busy,
                onCheckedChange = onBirthday,
            )
        }
    }
}
