package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.feed.domain.model.ArticleDomain
import com.eyther.lumbridge.features.feed.presentation.mapper.toPreviewUi
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import com.eyther.lumbridge.features.home.domain.model.HomeShoppingDomain
import com.eyther.lumbridge.features.home.presentation.mapper.homeBalanceUi
import com.eyther.lumbridge.features.home.presentation.mapper.homeNextUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import com.eyther.lumbridge.features.home.presentation.model.HomeFirstStepUi
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import com.eyther.lumbridge.features.home.presentation.model.HomeNextUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import kotlin.time.Instant
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** @param nextBill The everyday account's next repeating expense; null when there is none. */
data class HomeState(
    val today: String,
    val timeZone: String,
    val userId: String = "",
    val currency: String = "EUR",
    val greeting: HomeGreetingUi = HomeGreetingUi.MORNING,
    val balances: Map<String, Long>? = null,
    val members: List<MemberDomain> = emptyList(),
    val balanceLoading: Boolean = true,
    val balanceRefreshing: Boolean = false,
    val balanceError: TextResource? = null,
    val nextBill: RecurringExpenseDomain? = null,
    val dinner: DinnerBookDomain? = null,
    val billLoading: Boolean = true,
    val billRefreshing: Boolean = false,
    val taskItems: List<TaskDomain>? = null,
    val shoppingPreview: HomeShoppingDomain? = null,
    val feedItems: List<ArticleDomain>? = null,
    val tasksLoading: Boolean = true,
    val shoppingLoading: Boolean = true,
    val feedLoading: Boolean = true,
    val tasksRefreshing: Boolean = false,
    val shoppingRefreshing: Boolean = false,
    val feedRefreshing: Boolean = false,
    val tasksError: TextResource? = null,
    val shoppingError: TextResource? = null,
    val feedError: TextResource? = null,
) {
    val refreshing: Boolean = tasksRefreshing ||
        shoppingRefreshing ||
        feedRefreshing ||
        balanceRefreshing ||
        billRefreshing

    val date: LocalDate = LocalDate.parse(today)

    // Null until the first load, so the tile shows its skeleton rather than a false zero.
    val balance: HomeBalanceUi? = balances?.let {
        homeBalanceUi(
            balances = it,
            userId = userId,
            currency = currency,
            memberNames = members.associate { member -> member.id to member.name },
        )
    }

    // Null until tasks load, so the greeting never claims a free day too early.
    val choresLeft: Int? = taskItems?.count { task ->
        task.dueAt?.let { dueDate(dueAt = it) <= date } == true
    }
    val next: ImmutableList<HomeNextUi> = homeNextUi(
        tasks = taskItems.orEmpty(),
        bill = nextBill,
        dinner = dinner,
        today = today,
        timeZone = timeZone,
        members = members,
        userId = userId,
        currency = currency,
    )
    val toBuyCount: Int? = shoppingPreview?.items?.size

    // Only the first names fit a tile, however long the list is.
    val toBuyNames: String = shoppingPreview?.items
        .orEmpty()
        .take(TILE_ITEM_NAMES)
        .joinToString(separator = ", ") { it.displayName() }
    val articles: ImmutableList<ArticlePreviewUi> = feedItems
        .orEmpty()
        .take(HOME_STORIES)
        .map { it.toPreviewUi(timeZone = timeZone, today = date) }
        .toImmutableList()

    private val loaded: Boolean = taskItems != null &&
        shoppingPreview != null &&
        balances != null &&
        !billLoading &&
        members.isNotEmpty()
    private val untouched: Boolean = taskItems.orEmpty().isEmpty() &&
        shoppingPreview?.started != true &&
        balances.orEmpty().isEmpty() &&
        nextBill == null

    // A household with nothing in it yet gets a way in instead of three empty blocks.
    val firstSteps: ImmutableList<HomeFirstStepUi> = when {
        !loaded || !untouched -> persistentListOf()
        members.count { it.active } > 1 ->
            persistentListOf(HomeFirstStepUi.SHOPPING, HomeFirstStepUi.EXPENSE)
        else -> HomeFirstStepUi.entries.toImmutableList()
    }

    private fun dueDate(dueAt: Instant): LocalDate =
        dueAt.toLocalDateTime(TimeZone.of(timeZone)).date
}

private const val TILE_ITEM_NAMES = 4
private const val HOME_STORIES = 6
