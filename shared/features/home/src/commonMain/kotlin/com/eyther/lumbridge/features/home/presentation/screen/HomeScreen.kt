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
import com.eyther.lumbridge.core.presentation.components.AddFab
import com.eyther.lumbridge.core.presentation.components.FloatingActionContentPadding
import com.eyther.lumbridge.core.presentation.components.GroupHeading
import com.eyther.lumbridge.core.presentation.components.RefreshSkeletonContent
import com.eyther.lumbridge.core.presentation.components.RetryNotice
import com.eyther.lumbridge.core.presentation.components.ToneNavigationCard
import com.eyther.lumbridge.core.presentation.components.bleedHorizontally
import com.eyther.lumbridge.core.presentation.components.container.PullToRefreshContentContainer
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.layout.rootContentPadding
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.feed.presentation.components.FeedPreview
import com.eyther.lumbridge.features.feed.presentation.components.FeedPreviewLoading
import com.eyther.lumbridge.features.feed.presentation.model.ArticlePreviewUi
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_add_chore
import com.eyther.lumbridge.features.home.generated.resources.home_all_news
import com.eyther.lumbridge.features.home.generated.resources.home_choose_sources
import com.eyther.lumbridge.features.home.generated.resources.home_news
import com.eyther.lumbridge.features.home.generated.resources.home_news_empty
import com.eyther.lumbridge.features.home.generated.resources.ui_try_again
import com.eyther.lumbridge.features.home.presentation.components.HomeFirstSteps
import com.eyther.lumbridge.features.home.presentation.components.HomeHero
import com.eyther.lumbridge.features.home.presentation.components.HomeNext
import com.eyther.lumbridge.features.home.presentation.components.HomeNextLoading
import com.eyther.lumbridge.features.home.presentation.components.HomeTiles
import com.eyther.lumbridge.features.home.presentation.model.HomeBalanceUi
import com.eyther.lumbridge.features.home.presentation.model.HomeFirstStepUi
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import com.eyther.lumbridge.features.home.presentation.model.HomeNextRowUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeScreenViewModelContract
import kotlinx.collections.immutable.ImmutableList
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun HomeScreen(
    viewModel: HomeScreenViewModelContract,
    onPlan: () -> Unit,
    onShopping: () -> Unit,
    onMoney: () -> Unit,
    onBills: () -> Unit,
    onDinner: () -> Unit,
    onInvite: () -> Unit,
    onAddChore: () -> Unit,
    onAddItem: () -> Unit,
    onAddExpense: () -> Unit,
    onFeed: () -> Unit,
    onOpenStory: (url: String) -> Unit,
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    PullToRefreshContentContainer(
        isRefreshing = state.refreshing,
        onRefresh = viewModel::onRetry,
        coverContentOnRefresh = false,
        floatingActionButton = {
            AddFab(
                modifier = Modifier.testTag("home_add_task"),
                label = stringResource(Res.string.home_add_chore),
                onClick = onAddChore,
            )
        },
    ) {
        InnerHomeScreen(
            greeting = state.greeting,
            date = state.date,
            choresLeft = state.choresLeft,
            firstSteps = state.firstSteps,
            dueToday = state.next.dueToday,
            comingUp = state.next.comingUp,
            tasksLoading = state.tasksLoading,
            tasksRefreshing = state.tasksRefreshing,
            tasksError = state.tasksError,
            hasTasks = state.taskItems != null,
            toBuyCount = state.toBuyCount,
            toBuyNames = state.toBuyNames,
            shoppingLoading = state.shoppingLoading || state.shoppingRefreshing,
            shoppingError = state.shoppingError,
            balance = state.balance,
            balanceLoading = state.balanceLoading || state.balanceRefreshing,
            balanceError = state.balanceError,
            articles = state.articles,
            feedLoading = state.feedLoading,
            feedRefreshing = state.feedRefreshing,
            feedError = state.feedError,
            feedLoaded = state.feedItems != null,
            onRetry = viewModel::onRetry,
            onDismissTasksError = viewModel::onTasksErrorDismissed,
            onDismissShoppingError = viewModel::onShoppingErrorDismissed,
            onDismissBalanceError = viewModel::onBalanceErrorDismissed,
            onDismissFeedError = viewModel::onFeedErrorDismissed,
            onPlan = onPlan,
            onShopping = onShopping,
            onMoney = onMoney,
            onBills = onBills,
            onDinner = onDinner,
            onInvite = onInvite,
            onAddItem = onAddItem,
            onAddExpense = onAddExpense,
            onFeed = onFeed,
            onOpenStory = onOpenStory,
        )
    }
}

@Composable
private fun InnerHomeScreen(
    greeting: HomeGreetingUi,
    date: LocalDate,
    choresLeft: Int,
    firstSteps: ImmutableList<HomeFirstStepUi>,
    dueToday: ImmutableList<HomeNextRowUi>,
    comingUp: ImmutableList<HomeNextRowUi>,
    tasksLoading: Boolean,
    tasksRefreshing: Boolean,
    tasksError: TextResource?,
    hasTasks: Boolean,
    toBuyCount: Int?,
    toBuyNames: String,
    shoppingLoading: Boolean,
    shoppingError: TextResource?,
    balance: HomeBalanceUi?,
    balanceLoading: Boolean,
    balanceError: TextResource?,
    articles: ImmutableList<ArticlePreviewUi>,
    feedLoading: Boolean,
    feedRefreshing: Boolean,
    feedError: TextResource?,
    feedLoaded: Boolean,
    onRetry: () -> Unit,
    onDismissTasksError: () -> Unit,
    onDismissShoppingError: () -> Unit,
    onDismissBalanceError: () -> Unit,
    onDismissFeedError: () -> Unit,
    onPlan: () -> Unit,
    onShopping: () -> Unit,
    onMoney: () -> Unit,
    onBills: () -> Unit,
    onDinner: () -> Unit,
    onInvite: () -> Unit,
    onAddItem: () -> Unit,
    onAddExpense: () -> Unit,
    onFeed: () -> Unit,
    onOpenStory: (url: String) -> Unit,
) {
    val firstDay = firstSteps.isNotEmpty()
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("home_content"),
        contentPadding = rootContentPadding(bottom = FloatingActionContentPadding),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
    ) {
        item(key = "hero") {
            HomeHero(
                greeting = greeting,
                date = date,
                firstStepCount = firstSteps.size,
            )
        }
        if (firstDay)
            item(key = "first_steps") {
                HomeFirstSteps(
                    steps = firstSteps,
                    onInvite = onInvite,
                    onAddItem = onAddItem,
                    onAddExpense = onAddExpense,
                )
            }
        when {
            firstDay -> Unit
            tasksLoading -> item(key = "next_loading") {
                HomeNextLoading(Modifier.padding(top = LoomSpacing.small))
            }
            dueToday.isNotEmpty() || comingUp.isNotEmpty() ->
                item(key = "next") {
                    RefreshSkeletonContent(
                        modifier = Modifier.padding(top = LoomSpacing.small),
                        isRefreshing = tasksRefreshing,
                        skeleton = { HomeNextLoading(Modifier.fillMaxSize()) },
                    ) {
                        HomeNext(
                            dueToday = dueToday,
                            comingUp = comingUp,
                            choresLeft = choresLeft,
                            onPlan = onPlan,
                            onBills = onBills,
                            onDinner = onDinner,
                        )
                    }
                }
        }
        tasksError?.let {
            item(key = "next_error") {
                HomeSectionError(
                    message = it,
                    onDismiss = if (hasTasks) onDismissTasksError else null,
                    onRetry = onRetry,
                )
            }
        }
        if (!firstDay)
            item(key = "tiles") {
                HomeTiles(
                    toBuyCount = toBuyCount,
                    toBuyNames = toBuyNames,
                    shoppingLoading = shoppingLoading,
                    balance = balance,
                    balanceLoading = balanceLoading,
                    onShopping = onShopping,
                    onAddItem = onAddItem,
                    onMoney = onMoney,
                    onAddExpense = onAddExpense,
                )
            }
        shoppingError?.let {
            item(key = "shopping_error") {
                HomeSectionError(
                    message = it,
                    onDismiss = onDismissShoppingError,
                    onRetry = onRetry,
                )
            }
        }
        balanceError?.let {
            item(key = "balance_error") {
                HomeSectionError(
                    message = it,
                    onDismiss = onDismissBalanceError,
                    onRetry = onRetry,
                )
            }
        }
        item(key = "news") {
            HomeNews(
                articles = articles,
                loading = feedLoading,
                refreshing = feedRefreshing,
                error = feedError,
                feedLoaded = feedLoaded,
                onRetry = onRetry,
                onDismissError = onDismissFeedError,
                onFeed = onFeed,
                onOpenStory = onOpenStory,
            )
        }
    }
}

/** The newest stories and the way to the rest; a household without sources is offered some. */
@Composable
private fun HomeNews(
    articles: ImmutableList<ArticlePreviewUi>,
    loading: Boolean,
    refreshing: Boolean,
    error: TextResource?,
    feedLoaded: Boolean,
    onRetry: () -> Unit,
    onDismissError: () -> Unit,
    onFeed: () -> Unit,
    onOpenStory: (url: String) -> Unit,
) {
    val busy = loading || refreshing
    val hasNoStories = feedLoaded && articles.isEmpty()
    if (hasNoStories && error == null && !busy) {
        ToneNavigationCard(
            modifier = Modifier.testTag("home_pick_news"),
            tone = LoomTone.SKY,
            glyph = Glyph.FEED,
            title = stringResource(Res.string.home_choose_sources),
            description = stringResource(Res.string.home_news_empty),
            onClick = onFeed,
        )
        return
    }
    Column(
        modifier = Modifier.padding(top = LoomSpacing.small),
        verticalArrangement = Arrangement.spacedBy(LoomSpacing.small),
    ) {
        GroupHeading(
            text = stringResource(Res.string.home_news),
            action = stringResource(Res.string.home_all_news),
            onAction = onFeed,
        )
        when {
            articles.isNotEmpty() ->
                RefreshSkeletonContent(
                    modifier = Modifier.bleedHorizontally(LoomSpacing.content),
                    isRefreshing = refreshing,
                    skeleton = {
                        FeedPreviewLoading(
                            modifier = Modifier.fillMaxSize(),
                            alone = articles.size == 1,
                        )
                    },
                ) {
                    FeedPreview(
                        modifier = Modifier.testTag("home_feed_preview"),
                        articles = articles,
                        onOpen = { article -> onOpenStory(article.url) },
                    )
                }
            busy -> FeedPreviewLoading(Modifier.bleedHorizontally(LoomSpacing.content))
        }
        error?.let {
            HomeSectionError(
                message = it,
                onDismiss = if (feedLoaded) onDismissError else null,
                onRetry = onRetry,
            )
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
