package com.eyther.lumbridge.di.household.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.DeleteMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanEmptyDaysUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SaveMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetIngredientAtHomeUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetMealServingsUseCase
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.DinnerHostViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.DinnerScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.MealFormScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.MealScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.MealsScreenViewModel
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerHostViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.DinnerScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealFormScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealScreenViewModelContract
import com.eyther.lumbridge.features.dinner.presentation.viewmodel.contracts.MealsScreenViewModelContract
import com.eyther.lumbridge.features.expenses.domain.usecase.ControlRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DownloadReceiptPhotoUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountLedgerStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountPeopleUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountSpendingUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetActiveBillsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExchangeRateUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountOrderStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetMemberAccountPositionsUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetMonthSpendingStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetNextBillStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpensesStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSettlementFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.PrepareReceiptPhotoUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RecordSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.ResolveExpenseSplitUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountOrderUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveSettlementUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SearchLedgerUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SelectExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.BalancesHostViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseAccountFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseDetailsScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseSearchScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseSplitViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpensesScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.MemberAccountPositionsScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.PaymentDetailsScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.PaymentFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ReceiptViewerScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.RecurringExpenseFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.RecurringExpensesViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.SavedExpenseViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.BalancesHostViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseDetailsScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSearchScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseSplitViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpensesScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.MemberAccountPositionsScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentDetailsScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.PaymentFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ReceiptViewerScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.RecurringExpensesViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.SavedExpenseViewModelContract
import com.eyther.lumbridge.features.feed.domain.usecase.FollowFeedUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedPageUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedStreamUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedSubscriptionsStreamUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetStarterFeedsUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RefreshFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RefreshFeedsUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RemoveFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.UpdateFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.presentation.viewmodel.FeedScreenViewModel
import com.eyther.lumbridge.features.feed.presentation.viewmodel.FeedSubscriptionsScreenViewModel
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedScreenViewModelContract
import com.eyther.lumbridge.features.feed.presentation.viewmodel.contracts.FeedSubscriptionsScreenViewModelContract
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeBalanceStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeShoppingStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeTasksStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetMemberProfileStreamUseCase
import com.eyther.lumbridge.features.home.presentation.viewmodel.HomeScreenViewModel
import com.eyther.lumbridge.features.home.presentation.viewmodel.HouseScreenViewModel
import com.eyther.lumbridge.features.home.presentation.viewmodel.MemberProfileScreenViewModel
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HomeScreenViewModelContract
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseScreenViewModelContract
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.MemberProfileScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.ChangeHouseholdMemberUseCase
import com.eyther.lumbridge.features.household.domain.usecase.DeleteHouseholdUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdManagementStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.ReplaceHouseholdInvitationUseCase
import com.eyther.lumbridge.features.household.domain.usecase.RevokeHouseholdInvitationUseCase
import com.eyther.lumbridge.features.household.domain.usecase.SetHouseholdPictureUseCase
import com.eyther.lumbridge.features.household.presentation.viewmodel.HouseholdDetailsHostViewModel
import com.eyther.lumbridge.features.household.presentation.viewmodel.contracts.HouseholdDetailsHostViewModelContract
import com.eyther.lumbridge.features.notes.domain.usecase.DeleteHouseNoteUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseActivityStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseNotesStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.SaveHouseNoteUseCase
import com.eyther.lumbridge.features.notes.presentation.viewmodel.NotesScreenViewModel
import com.eyther.lumbridge.features.notes.presentation.viewmodel.contracts.NotesScreenViewModelContract
import com.eyther.lumbridge.features.receipts.domain.usecase.FindBoughtItemsUseCase
import com.eyther.lumbridge.features.receipts.domain.usecase.ReadReceiptUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.AddSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.SaveSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.StopSavingsScheduleUseCase
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsEntryFormScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsGoalFormScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsGoalScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsHostViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.SavingsScreenViewModel
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsEntryFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalFormScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsGoalScreenViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsHostViewModelContract
import com.eyther.lumbridge.features.savings.presentation.viewmodel.contracts.SavingsScreenViewModelContract
import com.eyther.lumbridge.features.shopping.domain.usecase.AddShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.DeleteShoppingListUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingListOrderStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingSelectionStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.GetShoppingStreamUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.RemoveCompletedShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.ReorderShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingItemUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingListOrderUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SaveShoppingListUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.SelectShoppingListUseCase
import com.eyther.lumbridge.features.shopping.domain.usecase.TickShoppingItemsUseCase
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.ShoppingScreenViewModel
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.contracts.ShoppingScreenViewModelContract
import com.eyther.lumbridge.features.tasks.domain.usecase.AddTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.CompleteTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.GetTasksStreamUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.RemoveTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.UpdateTaskUseCase
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.TasksScreenViewModel
import com.eyther.lumbridge.features.tasks.presentation.viewmodel.contracts.TasksScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RemindWishGiversUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RevealWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishBuyerUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishPaidBackUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishReceivedUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.GiftIdeasScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.MyWishlistScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.PersonWishlistScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishlistsHostViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishlistsScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.MyWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.PersonWishlistScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsHostViewModelContract
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishlistsScreenViewModelContract
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import org.koin.core.annotation.Module

@Module
class HouseholdViewModelModule {

    @KoinViewModel(binds = [RecurringExpenseFormScreenViewModelContract::class])
    fun provideRecurringExpenseFormScreenViewModel(
        @InjectedParam params: RecurringExpenseFormScreenViewModelContract.Params,
        getRecurringExpenseFormUseCase: GetRecurringExpenseFormUseCase,
        saveRecurringExpenseUseCase: SaveRecurringExpenseUseCase,
        controlRecurringExpenseUseCase: ControlRecurringExpenseUseCase,
        deleteRecurringExpenseUseCase: DeleteRecurringExpenseUseCase,
        trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): RecurringExpenseFormScreenViewModelContract =
        RecurringExpenseFormScreenViewModel(
            params = params,
            getRecurringExpenseFormUseCase = getRecurringExpenseFormUseCase,
            saveRecurringExpenseUseCase = saveRecurringExpenseUseCase,
            controlRecurringExpenseUseCase = controlRecurringExpenseUseCase,
            deleteRecurringExpenseUseCase = deleteRecurringExpenseUseCase,
            trackAnalyticsEventUseCase = trackAnalyticsEventUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [BalancesHostViewModelContract::class])
    fun provideBalancesHostViewModel(
        getAccountLedgerStreamUseCase: GetAccountLedgerStreamUseCase,
        getExpenseAccountsStreamUseCase: GetExpenseAccountsStreamUseCase,
        getExpenseAccountOrderStreamUseCase: GetExpenseAccountOrderStreamUseCase,
        saveExpenseAccountOrderUseCase: SaveExpenseAccountOrderUseCase,
        selectExpenseAccountUseCase: SelectExpenseAccountUseCase,
        saveExpenseAccountUseCase: SaveExpenseAccountUseCase,
        deleteExpenseAccountUseCase: DeleteExpenseAccountUseCase,
        removeSettlementUseCase: RemoveSettlementUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        paymentHandlesDataSource: PaymentHandlesDataSource,
        getAccountSpendingUseCase: GetAccountSpendingUseCase,
        getMonthSpendingStreamUseCase: GetMonthSpendingStreamUseCase,
        getSettlementUseCase: GetSettlementUseCase,
        recordSettlementUseCase: RecordSettlementUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): BalancesHostViewModelContract =
        BalancesHostViewModel(
            getMonthSpendingStreamUseCase = getMonthSpendingStreamUseCase,
            getSettlementUseCase = getSettlementUseCase,
            recordSettlementUseCase = recordSettlementUseCase,
            getAccountSpendingUseCase = getAccountSpendingUseCase,
            getPaymentHandlesUseCase = GetPaymentHandlesUseCase(
                paymentHandlesDataSource = paymentHandlesDataSource,
            ),
            getAccountLedgerStreamUseCase = getAccountLedgerStreamUseCase,
            getExpenseAccountsStreamUseCase = getExpenseAccountsStreamUseCase,
            getExpenseAccountOrderStreamUseCase = getExpenseAccountOrderStreamUseCase,
            saveExpenseAccountOrderUseCase = saveExpenseAccountOrderUseCase,
            selectExpenseAccountUseCase = selectExpenseAccountUseCase,
            saveExpenseAccountUseCase = saveExpenseAccountUseCase,
            deleteExpenseAccountUseCase = deleteExpenseAccountUseCase,
            removeSettlementUseCase = removeSettlementUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [ExpensesScreenViewModelContract::class])
    fun provideExpensesScreenViewModel(
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): ExpensesScreenViewModelContract =
        ExpensesScreenViewModel(
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [RecurringExpensesViewModelContract::class])
    fun provideRecurringExpensesViewModel(
        getRecurringExpensesStreamUseCase: GetRecurringExpensesStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): RecurringExpensesViewModelContract =
        RecurringExpensesViewModel(
            getRecurringExpensesStreamUseCase = getRecurringExpensesStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [FeedScreenViewModelContract::class])
    fun provideFeedScreenViewModel(
        context: HouseholdContextDomain,
        getFeedPageUseCase: GetFeedPageUseCase,
        getFeedSubscriptionsStreamUseCase: GetFeedSubscriptionsStreamUseCase,
        getStarterFeedsUseCase: GetStarterFeedsUseCase,
        refreshFeedsUseCase: RefreshFeedsUseCase,
        followFeedUseCase: FollowFeedUseCase,
        logManager: LogManager,
    ): FeedScreenViewModelContract =
        FeedScreenViewModel(
            timeZone = context.timeZone,
            getFeedPageUseCase = getFeedPageUseCase,
            getFeedSubscriptionsStreamUseCase = getFeedSubscriptionsStreamUseCase,
            getStarterFeedsUseCase = getStarterFeedsUseCase,
            refreshFeedsUseCase = refreshFeedsUseCase,
            followFeedUseCase = followFeedUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [HomeScreenViewModelContract::class])
    fun provideHomeScreenViewModel(
        getHomeTasksStreamUseCase: GetHomeTasksStreamUseCase,
        getHomeShoppingStreamUseCase: GetHomeShoppingStreamUseCase,
        getFeedStreamUseCase: GetFeedStreamUseCase,
        getHomeBalanceStreamUseCase: GetHomeBalanceStreamUseCase,
        getNextBillStreamUseCase: GetNextBillStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): HomeScreenViewModelContract =
        HomeScreenViewModel(
            getHomeTasksStreamUseCase = getHomeTasksStreamUseCase,
            getHomeShoppingStreamUseCase = getHomeShoppingStreamUseCase,
            getFeedStreamUseCase = getFeedStreamUseCase,
            getHomeBalanceStreamUseCase = getHomeBalanceStreamUseCase,
            getNextBillStreamUseCase = getNextBillStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [TasksScreenViewModelContract::class])
    fun provideTasksScreenViewModel(
        getTasksStreamUseCase: GetTasksStreamUseCase,
        addTaskUseCase: AddTaskUseCase,
        updateTaskUseCase: UpdateTaskUseCase,
        completeTaskUseCase: CompleteTaskUseCase,
        removeTaskUseCase: RemoveTaskUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        getActiveBillsStreamUseCase: GetActiveBillsStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): TasksScreenViewModelContract =
        TasksScreenViewModel(
            context = context,
            getTasksStreamUseCase = getTasksStreamUseCase,
            addTaskUseCase = addTaskUseCase,
            updateTaskUseCase = updateTaskUseCase,
            completeTaskUseCase = completeTaskUseCase,
            removeTaskUseCase = removeTaskUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            getActiveBillsStreamUseCase = getActiveBillsStreamUseCase,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [HouseholdDetailsHostViewModelContract::class])
    fun provideHouseholdDetailsHostViewModel(
        context: HouseholdContextDomain,
        getHouseholdManagementStreamUseCase: GetHouseholdManagementStreamUseCase,
        replaceHouseholdInvitationUseCase: ReplaceHouseholdInvitationUseCase,
        revokeHouseholdInvitationUseCase: RevokeHouseholdInvitationUseCase,
        changeHouseholdMemberUseCase: ChangeHouseholdMemberUseCase,
        deleteHouseholdUseCase: DeleteHouseholdUseCase,
        getHouseholdsStreamUseCase: GetHouseholdsStreamUseCase,
        setHouseholdPictureUseCase: SetHouseholdPictureUseCase,
        logManager: LogManager,
    ): HouseholdDetailsHostViewModelContract =
        HouseholdDetailsHostViewModel(
            context = context,
            getHouseholdManagementStreamUseCase = getHouseholdManagementStreamUseCase,
            replaceHouseholdInvitationUseCase = replaceHouseholdInvitationUseCase,
            revokeHouseholdInvitationUseCase = revokeHouseholdInvitationUseCase,
            changeHouseholdMemberUseCase = changeHouseholdMemberUseCase,
            deleteHouseholdUseCase = deleteHouseholdUseCase,
            getHouseholdsStreamUseCase = getHouseholdsStreamUseCase,
            setHouseholdPictureUseCase = setHouseholdPictureUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [MemberAccountPositionsScreenViewModelContract::class])
    fun provideMemberAccountPositionsScreenViewModel(
        @InjectedParam params: MemberAccountPositionsScreenViewModelContract.Params,
        getMemberAccountPositionsUseCase: GetMemberAccountPositionsUseCase,
        logManager: LogManager,
    ): MemberAccountPositionsScreenViewModelContract =
        MemberAccountPositionsScreenViewModel(
            params = params,
            getMemberAccountPositionsUseCase = getMemberAccountPositionsUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [HouseScreenViewModelContract::class])
    fun provideHouseScreenViewModel(
        getMembersStreamUseCase: GetMembersStreamUseCase,
        getHomeBalanceStreamUseCase: GetHomeBalanceStreamUseCase,
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
        getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
        getHouseActivityStreamUseCase: GetHouseActivityStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): HouseScreenViewModelContract =
        HouseScreenViewModel(
            getMembersStreamUseCase = getMembersStreamUseCase,
            getHomeBalanceStreamUseCase = getHomeBalanceStreamUseCase,
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            getSavingsGoalsStreamUseCase = getSavingsGoalsStreamUseCase,
            getWishlistsStreamUseCase = getWishlistsStreamUseCase,
            getHouseActivityStreamUseCase = getHouseActivityStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [MemberProfileScreenViewModelContract::class])
    fun provideMemberProfileScreenViewModel(
        @InjectedParam params: MemberProfileScreenViewModelContract.Params,
        getMemberProfileStreamUseCase: GetMemberProfileStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): MemberProfileScreenViewModelContract =
        MemberProfileScreenViewModel(
            params = params,
            getMemberProfileStreamUseCase = getMemberProfileStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [ShoppingScreenViewModelContract::class])
    fun provideShoppingScreenViewModel(
        getShoppingStreamUseCase: GetShoppingStreamUseCase,
        getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
        getShoppingListOrderStreamUseCase: GetShoppingListOrderStreamUseCase,
        saveShoppingListOrderUseCase: SaveShoppingListOrderUseCase,
        selectShoppingListUseCase: SelectShoppingListUseCase,
        addShoppingItemsUseCase: AddShoppingItemsUseCase,
        reorderShoppingItemsUseCase: ReorderShoppingItemsUseCase,
        saveShoppingItemUseCase: SaveShoppingItemUseCase,
        saveShoppingListUseCase: SaveShoppingListUseCase,
        deleteShoppingListUseCase: DeleteShoppingListUseCase,
        removeCompletedShoppingItemsUseCase: RemoveCompletedShoppingItemsUseCase,
        trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
        logManager: LogManager,
    ): ShoppingScreenViewModelContract =
        ShoppingScreenViewModel(
            getShoppingStreamUseCase = getShoppingStreamUseCase,
            getShoppingSelectionStreamUseCase = getShoppingSelectionStreamUseCase,
            getShoppingListOrderStreamUseCase = getShoppingListOrderStreamUseCase,
            saveShoppingListOrderUseCase = saveShoppingListOrderUseCase,
            selectShoppingListUseCase = selectShoppingListUseCase,
            addShoppingItemsUseCase = addShoppingItemsUseCase,
            reorderShoppingItemsUseCase = reorderShoppingItemsUseCase,
            saveShoppingItemUseCase = saveShoppingItemUseCase,
            saveShoppingListUseCase = saveShoppingListUseCase,
            deleteShoppingListUseCase = deleteShoppingListUseCase,
            removeCompletedShoppingItemsUseCase = removeCompletedShoppingItemsUseCase,
            trackAnalyticsEventUseCase = trackAnalyticsEventUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [ExpenseFormScreenViewModelContract::class])
    fun provideExpenseFormScreenViewModel(
        getExpenseReceiptUseCase: GetExpenseReceiptUseCase,
        prepareReceiptPhotoUseCase: PrepareReceiptPhotoUseCase,
        saveExpenseReceiptUseCase: SaveExpenseReceiptUseCase,
        readReceiptUseCase: ReadReceiptUseCase,
        findBoughtItemsUseCase: FindBoughtItemsUseCase,
        tickShoppingItemsUseCase: TickShoppingItemsUseCase,
        @InjectedParam params: ExpenseFormScreenViewModelContract.Params,
        getExpenseFormUseCase: GetExpenseFormUseCase,
        getExpenseUseCase: GetExpenseUseCase,
        saveExpenseUseCase: SaveExpenseUseCase,
        context: HouseholdContextDomain,
        trackAnalyticsEventUseCase: TrackAnalyticsEventUseCase,
        getExchangeRateUseCase: GetExchangeRateUseCase,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): ExpenseFormScreenViewModelContract =
        ExpenseFormScreenViewModel(
            getExpenseReceiptUseCase = getExpenseReceiptUseCase,
            prepareReceiptPhotoUseCase = prepareReceiptPhotoUseCase,
            saveExpenseReceiptUseCase = saveExpenseReceiptUseCase,
            readReceiptUseCase = readReceiptUseCase,
            findBoughtItemsUseCase = findBoughtItemsUseCase,
            tickShoppingItemsUseCase = tickShoppingItemsUseCase,
            params = params,
            getExpenseFormUseCase = getExpenseFormUseCase,
            getExpenseUseCase = getExpenseUseCase,
            saveExpenseUseCase = saveExpenseUseCase,
            context = context,
            trackAnalyticsEventUseCase = trackAnalyticsEventUseCase,
            getExchangeRateUseCase = getExchangeRateUseCase,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [ExpenseDetailsScreenViewModelContract::class])
    fun provideExpenseDetailsScreenViewModel(
        getExpenseReceiptUseCase: GetExpenseReceiptUseCase,
        downloadReceiptPhotoUseCase: DownloadReceiptPhotoUseCase,
        prepareReceiptPhotoUseCase: PrepareReceiptPhotoUseCase,
        saveExpenseReceiptUseCase: SaveExpenseReceiptUseCase,
        removeExpenseReceiptUseCase: RemoveExpenseReceiptUseCase,
        @InjectedParam params: ExpenseDetailsScreenViewModelContract.Params,
        getExpenseFormUseCase: GetExpenseFormUseCase,
        deleteExpenseUseCase: DeleteExpenseUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): ExpenseDetailsScreenViewModelContract =
        ExpenseDetailsScreenViewModel(
            getExpenseReceiptUseCase = getExpenseReceiptUseCase,
            downloadReceiptPhotoUseCase = downloadReceiptPhotoUseCase,
            prepareReceiptPhotoUseCase = prepareReceiptPhotoUseCase,
            saveExpenseReceiptUseCase = saveExpenseReceiptUseCase,
            removeExpenseReceiptUseCase = removeExpenseReceiptUseCase,
            params = params,
            getExpenseFormUseCase = getExpenseFormUseCase,
            deleteExpenseUseCase = deleteExpenseUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [ExpenseAccountFormScreenViewModelContract::class])
    fun provideExpenseAccountFormScreenViewModel(
        @InjectedParam params: ExpenseAccountFormScreenViewModelContract.Params,
        getExpenseAccountFormUseCase: GetExpenseAccountFormUseCase,
        saveExpenseAccountUseCase: SaveExpenseAccountUseCase,
        selectExpenseAccountUseCase: SelectExpenseAccountUseCase,
        saveAccountGuestUseCase: SaveAccountGuestUseCase,
        removeAccountGuestUseCase: RemoveAccountGuestUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): ExpenseAccountFormScreenViewModelContract =
        ExpenseAccountFormScreenViewModel(
            params = params,
            getExpenseAccountFormUseCase = getExpenseAccountFormUseCase,
            saveExpenseAccountUseCase = saveExpenseAccountUseCase,
            selectExpenseAccountUseCase = selectExpenseAccountUseCase,
            saveAccountGuestUseCase = saveAccountGuestUseCase,
            removeAccountGuestUseCase = removeAccountGuestUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [ExpenseSplitViewModelContract::class])
    fun provideExpenseSplitViewModel(
        @InjectedParam params: ExpenseSplitViewModelContract.Params,
        resolveExpenseSplitUseCase: ResolveExpenseSplitUseCase,
        logManager: LogManager,
    ): ExpenseSplitViewModelContract =
        ExpenseSplitViewModel(
            params = params,
            resolveExpenseSplitUseCase = resolveExpenseSplitUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [FeedSubscriptionsScreenViewModelContract::class])
    fun provideFeedSubscriptionsScreenViewModel(
        getFeedSubscriptionsStreamUseCase: GetFeedSubscriptionsStreamUseCase,
        followFeedUseCase: FollowFeedUseCase,
        refreshFeedSubscriptionUseCase: RefreshFeedSubscriptionUseCase,
        updateFeedSubscriptionUseCase: UpdateFeedSubscriptionUseCase,
        removeFeedSubscriptionUseCase: RemoveFeedSubscriptionUseCase,
        logManager: LogManager,
    ): FeedSubscriptionsScreenViewModelContract =
        FeedSubscriptionsScreenViewModel(
            getFeedSubscriptionsStreamUseCase = getFeedSubscriptionsStreamUseCase,
            followFeedUseCase = followFeedUseCase,
            refreshFeedSubscriptionUseCase = refreshFeedSubscriptionUseCase,
            updateFeedSubscriptionUseCase = updateFeedSubscriptionUseCase,
            removeFeedSubscriptionUseCase = removeFeedSubscriptionUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [ReceiptViewerScreenViewModelContract::class])
    fun provideReceiptViewerScreenViewModel(
        @InjectedParam params: ReceiptViewerScreenViewModelContract.Params,
        getExpenseReceiptUseCase: GetExpenseReceiptUseCase,
        downloadReceiptPhotoUseCase: DownloadReceiptPhotoUseCase,
        logManager: LogManager,
    ): ReceiptViewerScreenViewModelContract =
        ReceiptViewerScreenViewModel(
            params = params,
            getExpenseReceiptUseCase = getExpenseReceiptUseCase,
            downloadReceiptPhotoUseCase = downloadReceiptPhotoUseCase,
            logManager = logManager,
        )

    @KoinViewModel(binds = [PaymentFormScreenViewModelContract::class])
    fun providePaymentFormScreenViewModel(
        @InjectedParam params: PaymentFormScreenViewModelContract.Params,
        getSettlementFormUseCase: GetSettlementFormUseCase,
        recordSettlementUseCase: RecordSettlementUseCase,
        saveSettlementUseCase: SaveSettlementUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): PaymentFormScreenViewModelContract =
        PaymentFormScreenViewModel(
            params = params,
            getSettlementFormUseCase = getSettlementFormUseCase,
            recordSettlementUseCase = recordSettlementUseCase,
            saveSettlementUseCase = saveSettlementUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [PaymentDetailsScreenViewModelContract::class])
    fun providePaymentDetailsScreenViewModel(
        @InjectedParam params: PaymentDetailsScreenViewModelContract.Params,
        getSettlementFormUseCase: GetSettlementFormUseCase,
        removeSettlementUseCase: RemoveSettlementUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): PaymentDetailsScreenViewModelContract =
        PaymentDetailsScreenViewModel(
            params = params,
            getSettlementFormUseCase = getSettlementFormUseCase,
            removeSettlementUseCase = removeSettlementUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [ExpenseSearchScreenViewModelContract::class])
    fun provideExpenseSearchScreenViewModel(
        @InjectedParam params: ExpenseSearchScreenViewModelContract.Params,
        getAccountPeopleUseCase: GetAccountPeopleUseCase,
        searchLedgerUseCase: SearchLedgerUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): ExpenseSearchScreenViewModelContract =
        ExpenseSearchScreenViewModel(
            params = params,
            getAccountPeopleUseCase = getAccountPeopleUseCase,
            searchLedgerUseCase = searchLedgerUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [NotesScreenViewModelContract::class])
    fun provideNotesScreenViewModel(
        getHouseNotesStreamUseCase: GetHouseNotesStreamUseCase,
        getHouseActivityStreamUseCase: GetHouseActivityStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        saveHouseNoteUseCase: SaveHouseNoteUseCase,
        deleteHouseNoteUseCase: DeleteHouseNoteUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): NotesScreenViewModelContract =
        NotesScreenViewModel(
            getHouseNotesStreamUseCase = getHouseNotesStreamUseCase,
            getHouseActivityStreamUseCase = getHouseActivityStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            saveHouseNoteUseCase = saveHouseNoteUseCase,
            deleteHouseNoteUseCase = deleteHouseNoteUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [SavingsEntryFormScreenViewModelContract::class])
    fun provideSavingsEntryFormScreenViewModel(
        @InjectedParam params: SavingsEntryFormScreenViewModelContract.Params,
        getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        addSavingsEntryUseCase: AddSavingsEntryUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): SavingsEntryFormScreenViewModelContract =
        SavingsEntryFormScreenViewModel(
            params = params,
            getSavingsGoalsStreamUseCase = getSavingsGoalsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            addSavingsEntryUseCase = addSavingsEntryUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [SavingsGoalFormScreenViewModelContract::class])
    fun provideSavingsGoalFormScreenViewModel(
        @InjectedParam params: SavingsGoalFormScreenViewModelContract.Params,
        getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        saveSavingsGoalUseCase: SaveSavingsGoalUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): SavingsGoalFormScreenViewModelContract =
        SavingsGoalFormScreenViewModel(
            params = params,
            getSavingsGoalsStreamUseCase = getSavingsGoalsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            saveSavingsGoalUseCase = saveSavingsGoalUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [SavedExpenseViewModelContract::class])
    fun provideSavedExpenseViewModel(
        logManager: LogManager,
    ): SavedExpenseViewModelContract =
        SavedExpenseViewModel(
            logManager = logManager,
        )

    @KoinViewModel(binds = [SavingsHostViewModelContract::class])
    fun provideSavingsHostViewModel(
        logManager: LogManager,
    ): SavingsHostViewModelContract =
        SavingsHostViewModel(
            logManager = logManager,
        )

    @KoinViewModel(binds = [SavingsScreenViewModelContract::class])
    fun provideSavingsScreenViewModel(
        getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): SavingsScreenViewModelContract =
        SavingsScreenViewModel(
            getSavingsGoalsStreamUseCase = getSavingsGoalsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [SavingsGoalScreenViewModelContract::class])
    fun provideSavingsGoalScreenViewModel(
        @InjectedParam params: SavingsGoalScreenViewModelContract.Params,
        getSavingsGoalsStreamUseCase: GetSavingsGoalsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        deleteSavingsGoalUseCase: DeleteSavingsGoalUseCase,
        deleteSavingsEntryUseCase: DeleteSavingsEntryUseCase,
        stopSavingsScheduleUseCase: StopSavingsScheduleUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): SavingsGoalScreenViewModelContract =
        SavingsGoalScreenViewModel(
            params = params,
            getSavingsGoalsStreamUseCase = getSavingsGoalsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            deleteSavingsGoalUseCase = deleteSavingsGoalUseCase,
            deleteSavingsEntryUseCase = deleteSavingsEntryUseCase,
            stopSavingsScheduleUseCase = stopSavingsScheduleUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [DinnerHostViewModelContract::class])
    fun provideDinnerHostViewModel(
        planDinnersUseCase: PlanDinnersUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): DinnerHostViewModelContract =
        DinnerHostViewModel(
            planDinnersUseCase = planDinnersUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [DinnerScreenViewModelContract::class])
    fun provideDinnerScreenViewModel(
        @InjectedParam params: DinnerScreenViewModelContract.Params,
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        getShoppingStreamUseCase: GetShoppingStreamUseCase,
        getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
        getKitchenChoicesStreamUseCase: GetKitchenChoicesStreamUseCase,
        planEmptyDaysUseCase: PlanEmptyDaysUseCase,
        addIngredientsToListUseCase: AddIngredientsToListUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): DinnerScreenViewModelContract =
        DinnerScreenViewModel(
            params = params,
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            getShoppingStreamUseCase = getShoppingStreamUseCase,
            getShoppingSelectionStreamUseCase = getShoppingSelectionStreamUseCase,
            getKitchenChoicesStreamUseCase = getKitchenChoicesStreamUseCase,
            planEmptyDaysUseCase = planEmptyDaysUseCase,
            addIngredientsToListUseCase = addIngredientsToListUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [MealsScreenViewModelContract::class])
    fun provideMealsScreenViewModel(
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): MealsScreenViewModelContract =
        MealsScreenViewModel(
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [MealScreenViewModelContract::class])
    fun provideMealScreenViewModel(
        @InjectedParam params: MealScreenViewModelContract.Params,
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        getShoppingStreamUseCase: GetShoppingStreamUseCase,
        getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
        getKitchenChoicesStreamUseCase: GetKitchenChoicesStreamUseCase,
        setIngredientAtHomeUseCase: SetIngredientAtHomeUseCase,
        setMealServingsUseCase: SetMealServingsUseCase,
        deleteMealUseCase: DeleteMealUseCase,
        addIngredientsToListUseCase: AddIngredientsToListUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): MealScreenViewModelContract =
        MealScreenViewModel(
            params = params,
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            getShoppingStreamUseCase = getShoppingStreamUseCase,
            getShoppingSelectionStreamUseCase = getShoppingSelectionStreamUseCase,
            getKitchenChoicesStreamUseCase = getKitchenChoicesStreamUseCase,
            setIngredientAtHomeUseCase = setIngredientAtHomeUseCase,
            setMealServingsUseCase = setMealServingsUseCase,
            deleteMealUseCase = deleteMealUseCase,
            addIngredientsToListUseCase = addIngredientsToListUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [MealFormScreenViewModelContract::class])
    fun provideMealFormScreenViewModel(
        @InjectedParam params: MealFormScreenViewModelContract.Params,
        getDinnerBookStreamUseCase: GetDinnerBookStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        saveMealUseCase: SaveMealUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
        savedStateHandle: SavedStateHandle,
    ): MealFormScreenViewModelContract =
        MealFormScreenViewModel(
            params = params,
            getDinnerBookStreamUseCase = getDinnerBookStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            saveMealUseCase = saveMealUseCase,
            context = context,
            logManager = logManager,
            savedStateHandle = savedStateHandle,
        )

    @KoinViewModel(binds = [WishlistsHostViewModelContract::class])
    fun provideWishlistsHostViewModel(
        saveGiftIdeaUseCase: SaveGiftIdeaUseCase,
        deleteGiftIdeaUseCase: DeleteGiftIdeaUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): WishlistsHostViewModelContract =
        WishlistsHostViewModel(
            saveGiftIdeaUseCase = saveGiftIdeaUseCase,
            deleteGiftIdeaUseCase = deleteGiftIdeaUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [WishlistsScreenViewModelContract::class])
    fun provideWishlistsScreenViewModel(
        getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): WishlistsScreenViewModelContract =
        WishlistsScreenViewModel(
            getWishlistsStreamUseCase = getWishlistsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            saveWishlistProfileUseCase = saveWishlistProfileUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [MyWishlistScreenViewModelContract::class])
    fun provideMyWishlistScreenViewModel(
        getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        saveWishUseCase: SaveWishUseCase,
        setWishReceivedUseCase: SetWishReceivedUseCase,
        deleteWishUseCase: DeleteWishUseCase,
        saveWishlistProfileUseCase: SaveWishlistProfileUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): MyWishlistScreenViewModelContract =
        MyWishlistScreenViewModel(
            getWishlistsStreamUseCase = getWishlistsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            saveWishUseCase = saveWishUseCase,
            setWishReceivedUseCase = setWishReceivedUseCase,
            deleteWishUseCase = deleteWishUseCase,
            saveWishlistProfileUseCase = saveWishlistProfileUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [PersonWishlistScreenViewModelContract::class])
    fun providePersonWishlistScreenViewModel(
        @InjectedParam params: PersonWishlistScreenViewModelContract.Params,
        getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        claimWishUseCase: ClaimWishUseCase,
        releaseWishUseCase: ReleaseWishUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): PersonWishlistScreenViewModelContract =
        PersonWishlistScreenViewModel(
            params = params,
            getWishlistsStreamUseCase = getWishlistsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            claimWishUseCase = claimWishUseCase,
            releaseWishUseCase = releaseWishUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [WishScreenViewModelContract::class])
    fun provideWishScreenViewModel(
        @InjectedParam params: WishScreenViewModelContract.Params,
        getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        claimWishUseCase: ClaimWishUseCase,
        releaseWishUseCase: ReleaseWishUseCase,
        setWishBuyerUseCase: SetWishBuyerUseCase,
        setWishPaidBackUseCase: SetWishPaidBackUseCase,
        remindWishGiversUseCase: RemindWishGiversUseCase,
        revealWishUseCase: RevealWishUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): WishScreenViewModelContract =
        WishScreenViewModel(
            params = params,
            getWishlistsStreamUseCase = getWishlistsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            claimWishUseCase = claimWishUseCase,
            releaseWishUseCase = releaseWishUseCase,
            setWishBuyerUseCase = setWishBuyerUseCase,
            setWishPaidBackUseCase = setWishPaidBackUseCase,
            remindWishGiversUseCase = remindWishGiversUseCase,
            revealWishUseCase = revealWishUseCase,
            context = context,
            logManager = logManager,
        )

    @KoinViewModel(binds = [GiftIdeasScreenViewModelContract::class])
    fun provideGiftIdeasScreenViewModel(
        @InjectedParam params: GiftIdeasScreenViewModelContract.Params,
        getWishlistsStreamUseCase: GetWishlistsStreamUseCase,
        getMembersStreamUseCase: GetMembersStreamUseCase,
        saveGiftIdeaUseCase: SaveGiftIdeaUseCase,
        context: HouseholdContextDomain,
        logManager: LogManager,
    ): GiftIdeasScreenViewModelContract =
        GiftIdeasScreenViewModel(
            params = params,
            getWishlistsStreamUseCase = getWishlistsStreamUseCase,
            getMembersStreamUseCase = getMembersStreamUseCase,
            saveGiftIdeaUseCase = saveGiftIdeaUseCase,
            context = context,
            logManager = logManager,
        )
}
