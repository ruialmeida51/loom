package com.eyther.lumbridge.features.home.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.IllustratedEmptyState
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.RefreshSkeletonContent
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.SectionTitle
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.RootHeading
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.components.snackbar.SuccessSnackbar
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.feed.presentation.components.FeedPreview
import com.eyther.lumbridge.features.feed.presentation.components.FeedPreviewLoading
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_all_news
import com.eyther.lumbridge.features.home.generated.resources.home_choose_sources
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_afternoon
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_evening
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_morning
import com.eyther.lumbridge.features.home.generated.resources.home_news
import com.eyther.lumbridge.features.home.generated.resources.home_news_empty
import com.eyther.lumbridge.features.home.generated.resources.home_shopping
import com.eyther.lumbridge.features.home.generated.resources.home_shopping_all
import com.eyther.lumbridge.features.home.generated.resources.home_shopping_empty
import com.eyther.lumbridge.features.home.generated.resources.home_shopping_open
import com.eyther.lumbridge.features.home.generated.resources.home_undo
import com.eyther.lumbridge.features.home.generated.resources.ui_try_again
import com.eyther.lumbridge.features.home.presentation.components.HomeQuickAdd
import com.eyther.lumbridge.features.home.presentation.components.HomeRefreshLoading
import com.eyther.lumbridge.features.home.presentation.components.HomeShoppingLoading
import com.eyther.lumbridge.features.home.presentation.components.HomeTiles
import com.eyther.lumbridge.features.home.presentation.components.HomeTodayCard
import com.eyther.lumbridge.features.home.presentation.components.HomeTodayLoading
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import com.eyther.lumbridge.features.home.presentation.model.HomeBillUi
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import com.eyther.lumbridge.features.home.presentation.model.HomeTodayUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeScreenViewModelContract
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.presentation.components.ShoppingPreview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentSet
import org.jetbrains.compose.resources.stringResource

// Tighter than the shared section gap: Home's blocks are cards that read as one overview.
private val HomeSectionSpacing = 16.dp

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModelContract,
    onShopping: () -> Unit,
    onTasks: () -> Unit,
    onAddExpense: () -> Unit,
    onAddTask: () -> Unit,
    onAddItem: () -> Unit,
    onMoney: () -> Unit,
    onFeed: () -> Unit,
    onOpenStory: (url: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRetry,
        coverContentOnRefresh = false,
        snackbarHost = {
            SuccessSnackbar(
                message = state.undoMessage ?: state.successMessage,
                actionText = if (state.undoMessage != null) {
                    stringResource(Res.string.home_undo)
                } else {
                    null
                },
                actionLoading = state.undoing,
                onAction = viewModel::onUndo,
                onDismiss = viewModel::onDismissUndo,
            )
        },
    ) {
        InnerHomeScreen(
            greeting = state.greeting,
            balance = state.balance,
            balanceRefreshing = state.balanceRefreshing,
            balanceError = state.balanceError,
            onDismissBalanceError = viewModel::onBalanceErrorDismissed,
            onMoney = onMoney,
            bill = state.bill,
            billLoading = state.billLoading || state.billRefreshing,
            today = state.todayTasks,
            completingTaskIds = state.completingTaskIds,
            onCompleteTask = viewModel::onCompleteTask,
            tickingItemIds = state.tickingItemIds,
            onTickItem = viewModel::onTickItem,
            shoppingItems = state.shoppingItems,
            shoppingList = state.shoppingList,
            shoppingCount = state.shoppingCount,
            articles = state.articles,
            tasksLoading = state.tasksLoading,
            tasksRefreshing = state.tasksRefreshing,
            shoppingLoading = state.shoppingLoading,
            shoppingRefreshing = state.shoppingRefreshing,
            feedLoading = state.feedLoading,
            feedRefreshing = state.feedRefreshing,
            hasTasks = state.taskItems != null,
            hasFeed = state.feedItems != null,
            hasShopping = state.shoppingPreview != null,
            tasksError = state.tasksError,
            shoppingError = state.shoppingError,
            feedError = state.feedError,
            onRetry = viewModel::onRetry,
            onDismissTasksError = viewModel::onTasksErrorDismissed,
            onDismissShoppingError = viewModel::onShoppingErrorDismissed,
            onDismissFeedError = viewModel::onFeedErrorDismissed,
            onTasks = onTasks,
            onShopping = onShopping,
            onAddExpense = onAddExpense,
            onAddTask = onAddTask,
            onAddItem = onAddItem,
            onFeed = onFeed,
            onOpenStory = { article -> onOpenStory(article.url) },
        )
    }
}

@Composable
private fun InnerHomeScreen(
    greeting: HomeGreetingUi,
    balance: HomeBalanceUi?,
    balanceRefreshing: Boolean,
    balanceError: TextResource?,
    onDismissBalanceError: () -> Unit,
    onMoney: () -> Unit,
    bill: HomeBillUi?,
    billLoading: Boolean,
    today: HomeTodayUi,
    completingTaskIds: PersistentSet<String>,
    onCompleteTask: (taskId: String) -> Unit,
    tickingItemIds: PersistentSet<String>,
    onTickItem: (item: ShoppingItemDomain) -> Unit,
    shoppingItems: ImmutableList<ShoppingItemDomain>,
    shoppingList: ShoppingListDomain?,
    shoppingCount: Int,
    articles: ImmutableList<ArticlePreviewUi>,
    tasksLoading: Boolean,
    tasksRefreshing: Boolean,
    shoppingLoading: Boolean,
    shoppingRefreshing: Boolean,
    feedLoading: Boolean,
    feedRefreshing: Boolean,
    hasTasks: Boolean,
    hasFeed: Boolean,
    hasShopping: Boolean,
    tasksError: TextResource?,
    shoppingError: TextResource?,
    feedError: TextResource?,
    onRetry: () -> Unit,
    onDismissTasksError: () -> Unit,
    onDismissShoppingError: () -> Unit,
    onDismissFeedError: () -> Unit,
    onShopping: () -> Unit,
    onTasks: () -> Unit,
    onAddExpense: () -> Unit,
    onAddTask: () -> Unit,
    onAddItem: () -> Unit,
    onFeed: () -> Unit,
    onOpenStory: (article: ArticlePreviewUi) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("home_content"),
        contentPadding = rootContentPadding(horizontal = 0.dp),
        verticalArrangement = Arrangement.spacedBy(HomeSectionSpacing),
    ) {
        item(key = "greeting") {
            RootHeading(
                modifier = Modifier
                    .padding(horizontal = LoomSpacing.content)
                    .testTag("home_greeting"),
                title = stringResource(
                    when (greeting) {
                        HomeGreetingUi.MORNING -> Res.string.home_greeting_morning
                        HomeGreetingUi.AFTERNOON -> Res.string.home_greeting_afternoon
                        HomeGreetingUi.EVENING -> Res.string.home_greeting_evening
                    },
                ),
            )
        }
        item(key = "today") {
            Column(
                Modifier.padding(horizontal = LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                when {
                    tasksLoading -> HomeTodayLoading()
                    hasTasks -> RefreshSkeletonContent(
                        isRefreshing = tasksRefreshing,
                        skeleton = { HomeTodayLoading(Modifier.fillMaxSize()) },
                    ) {
                        HomeTodayCard(
                            today = today,
                            completingIds = completingTaskIds,
                            onComplete = onCompleteTask,
                            onTasks = onTasks,
                        )
                    }
                }
                tasksError?.let {
                    HomeSectionError(
                        message = it,
                        onDismiss = if (hasTasks) onDismissTasksError else null,
                        onRetry = onRetry,
                    )
                }
            }
        }
        item(key = "money") {
            Column(
                Modifier.padding(horizontal = LoomSpacing.content),
                verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
            ) {
                HomeTiles(
                    balance = if (balanceRefreshing) null else balance,
                    bill = bill,
                    billLoading = billLoading,
                    onMoney = onMoney,
                )
                balanceError?.let {
                    HomeSectionError(
                        message = it,
                        onDismiss = onDismissBalanceError,
                        onRetry = onRetry,
                    )
                }
            }
        }
        item(key = "quick_add") {
            HomeQuickAdd(
                modifier = Modifier.padding(horizontal = LoomSpacing.content),
                onAddExpense = onAddExpense,
                onAddTask = onAddTask,
                onAddItem = onAddItem,
            )
        }
        if (shoppingLoading || hasShopping || shoppingError != null)
            item(key = "shopping_preview") {
                RefreshSkeletonContent(
                    isRefreshing = shoppingRefreshing,
                    skeleton = { HomeRefreshLoading() },
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = LoomSpacing.content)
                            .testTag("home_shopping_preview"),
                        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
                    ) {
                        SectionTitle(
                            title = shoppingList?.name ?: stringResource(Res.string.home_shopping),
                            action = if (shoppingCount == 0) {
                                stringResource(Res.string.home_shopping_open)
                            } else {
                                stringResource(Res.string.home_shopping_all, shoppingCount)
                            },
                            onAction = onShopping,
                        )
                        when {
                            shoppingLoading -> HomeShoppingLoading()
                            shoppingItems.isNotEmpty() -> ShoppingPreview(
                                items = shoppingItems,
                                tickingIds = tickingItemIds,
                                onTick = onTickItem,
                            )
                            hasShopping && shoppingError == null -> IllustratedEmptyState(
                                title = stringResource(Res.string.home_shopping_empty),
                                glyph = Glyph.SHOPPING,
                            )
                        }
                        shoppingError?.let {
                            HomeSectionError(
                                message = it,
                                onDismiss = if (hasShopping) onDismissShoppingError else null,
                                onRetry = onRetry,
                            )
                        }
                    }
                }
            }
        item(key = "news") {
            RefreshSkeletonContent(
                isRefreshing = feedRefreshing,
                skeleton = {
                    Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
                        SectionTitle(
                            modifier = Modifier.padding(horizontal = LoomSpacing.content),
                            title = stringResource(Res.string.home_news),
                            action = stringResource(Res.string.home_all_news),
                            onAction = onFeed,
                        )
                        FeedPreviewLoading()
                    }
                },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(LoomSpacing.content)) {
                    SectionTitle(
                        modifier = Modifier.padding(horizontal = LoomSpacing.content),
                        title = stringResource(Res.string.home_news),
                        action = stringResource(Res.string.home_all_news),
                        onAction = onFeed,
                    )
                    when {
                        feedLoading -> FeedPreviewLoading()
                        articles.isNotEmpty() -> FeedPreview(
                            articles = articles,
                            onOpen = onOpenStory,
                        )
                        hasFeed && feedError == null -> {
                            Column(Modifier.padding(horizontal = LoomSpacing.content)) {
                                GroupedSurface {
                                    NavigationRow(
                                        title = stringResource(Res.string.home_choose_sources),
                                        description = stringResource(Res.string.home_news_empty),
                                        onClick = onFeed,
                                    )
                                }
                            }
                        }
                    }
                    feedError?.let {
                        Column(Modifier.padding(horizontal = LoomSpacing.content)) {
                            HomeSectionError(
                                message = it,
                                onDismiss = if (hasFeed) onDismissFeedError else null,
                                onRetry = onRetry,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeSectionError(message: TextResource, onDismiss: (() -> Unit)?, onRetry: () -> Unit) {
    RetryNotice(
        message = message,
        onRetry = onRetry,
        onDismiss = onDismiss,
        retryText = stringResource(Res.string.ui_try_again),
    )
}
