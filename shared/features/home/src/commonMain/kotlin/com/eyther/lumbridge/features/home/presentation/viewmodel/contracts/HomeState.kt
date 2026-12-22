package com.eyther.lumbridge.features.home.presentation.viewmodel.contracts

import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.feed.domain.model.ArticleDomain
import com.eyther.lumbridge.features.feed.presentation.mapper.toPreviewUi
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import com.eyther.lumbridge.features.home.domain.model.HomeShoppingDomain
import com.eyther.lumbridge.features.home.presentation.mapper.homeBalanceUi
import com.eyther.lumbridge.features.home.presentation.mapper.homeTodayUi
import com.eyther.lumbridge.features.home.presentation.mapper.toHomeUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBillUi
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTodayUi
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentSet
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList

/**
 * @param nextBill The everyday account's next repeating expense; null when there is none.
 * @param billLoading True until the first read ends, so its tile keeps its place meanwhile.
 * @param completingTaskIds Tasks whose tick is still being saved.
 * @param tickingItemIds Shopping items whose tick is still being saved.
 * @param undoMessage Names the item just put in the basket, while Undo is offered.
 */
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
    val completingTaskIds: PersistentSet<String> = persistentSetOf(),
    val tickingItemIds: PersistentSet<String> = persistentSetOf(),
    val successMessage: TextResource? = null,
    val undoMessage: TextResource? = null,
    val undoing: Boolean = false,
) {
    val refreshing: Boolean = tasksRefreshing ||
        shoppingRefreshing ||
        feedRefreshing ||
        balanceRefreshing ||
        billRefreshing

    // Null until the first load, so the card shows its skeleton rather than a false zero.
    val balance: HomeBalanceUi? = balances?.let {
        homeBalanceUi(
            balances = it,
            userId = userId,
            currency = currency,
            memberNames = members.associate { member -> member.id to member.name },
            memberPictures = members.associate { member -> member.id to member.avatarPath },
        )
    }
    val bill: HomeBillUi? = nextBill?.toHomeUi(currency = currency)
    val todayTasks: HomeTodayUi = homeTodayUi(
        tasks = taskItems.orEmpty(),
        today = today,
        timeZone = timeZone,
        members = members,
    )
    val shoppingItems: ImmutableList<ShoppingItemDomain> = shoppingPreview?.items
        .orEmpty()
        .take(HOME_SHOPPING_ROWS)
        .toImmutableList()
    val shoppingCount: Int = shoppingPreview?.items?.size ?: 0
    val shoppingList: ShoppingListDomain? = shoppingPreview?.list
    val articles: ImmutableList<ArticlePreviewUi> = feedItems
        .orEmpty()
        .take(3)
        .map { it.toPreviewUi(timeZone = timeZone) }
        .toImmutableList()
}

// The next few things to pick up; the header links to the rest.
private const val HOME_SHOPPING_ROWS = 3
