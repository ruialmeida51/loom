package com.eyther.lumbridge.di.household.usecase

import com.eyther.lumbridge.core.domain.features.FeatureGate
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.usecase.GetPaymentHandlesUseCase
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.usecase.AddIngredientsToListUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.DeleteMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.GetKitchenChoicesStreamUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanDinnersUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.PlanEmptyDaysUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SaveMealUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetIngredientAtHomeUseCase
import com.eyther.lumbridge.features.dinner.domain.usecase.SetMealServingsUseCase
import com.eyther.lumbridge.features.expenses.domain.datasource.ExchangeRateDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseReceiptDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.MemberAccountPositionDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.usecase.ControlRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DeleteRecurringExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.DownloadReceiptPhotoUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountBalancesStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountLedgerStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountPeopleUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetAccountSpendingUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetActiveBillsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExchangeRateUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountOrderStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountsStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseReceiptUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetMemberAccountPositionsUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetMonthSpendingStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetNextBillStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpenseFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetRecurringExpensesStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetSelectedExpenseAccountStreamUseCase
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
import com.eyther.lumbridge.features.feed.domain.datasource.FeedDataSource
import com.eyther.lumbridge.features.feed.domain.datasource.FeedSubscriptionDataSource
import com.eyther.lumbridge.features.feed.domain.usecase.FollowFeedUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedPageUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedStreamUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.GetFeedSubscriptionsStreamUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RefreshFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RefreshFeedsUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.RemoveFeedSubscriptionUseCase
import com.eyther.lumbridge.features.feed.domain.usecase.UpdateFeedSubscriptionUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeBalanceStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeShoppingStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetHomeTasksStreamUseCase
import com.eyther.lumbridge.features.home.domain.usecase.GetMemberProfileStreamUseCase
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdManagementDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.ChangeHouseholdMemberUseCase
import com.eyther.lumbridge.features.household.domain.usecase.DeleteHouseholdUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdManagementStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetHouseholdsStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersUseCase
import com.eyther.lumbridge.features.household.domain.usecase.ReplaceHouseholdInvitationUseCase
import com.eyther.lumbridge.features.household.domain.usecase.RevokeHouseholdInvitationUseCase
import com.eyther.lumbridge.features.household.domain.usecase.SetHouseholdPictureUseCase
import com.eyther.lumbridge.features.insights.domain.datasource.StatementExportDataSource
import com.eyther.lumbridge.features.insights.domain.usecase.ExportStatementUseCase
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.usecase.DeleteHouseNoteUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseActivityStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.GetHouseNotesStreamUseCase
import com.eyther.lumbridge.features.notes.domain.usecase.SaveHouseNoteUseCase
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.usecase.FindBoughtItemsUseCase
import com.eyther.lumbridge.features.receipts.domain.usecase.ReadReceiptUseCase
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.savings.domain.usecase.AddSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsEntryUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.DeleteSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.GetSavingsGoalsStreamUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.SaveSavingsGoalUseCase
import com.eyther.lumbridge.features.savings.domain.usecase.StopSavingsScheduleUseCase
import com.eyther.lumbridge.features.settings.domain.datasource.SettingsDataSource
import com.eyther.lumbridge.features.settings.domain.usecase.GetSettingsStreamUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetNotificationsUseCase
import com.eyther.lumbridge.features.settings.domain.usecase.SetThemeUseCase
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingSelectionDataSource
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
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.tasks.domain.usecase.AddTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.CompleteTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.GetTasksStreamUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.RemoveTaskUseCase
import com.eyther.lumbridge.features.tasks.domain.usecase.UpdateTaskUseCase
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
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
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class HouseholdUseCaseModule {
    @Single
    fun provideGetHouseholdManagementStreamUseCase(
        householdManagementDataSource: HouseholdManagementDataSource,
    ): GetHouseholdManagementStreamUseCase =
        GetHouseholdManagementStreamUseCase(
            householdManagementDataSource = householdManagementDataSource,
        )

    @Single
    fun provideReplaceHouseholdInvitationUseCase(
        householdManagementDataSource: HouseholdManagementDataSource,
    ): ReplaceHouseholdInvitationUseCase =
        ReplaceHouseholdInvitationUseCase(
            householdManagementDataSource = householdManagementDataSource,
        )

    @Single
    fun provideRevokeHouseholdInvitationUseCase(
        householdManagementDataSource: HouseholdManagementDataSource,
    ): RevokeHouseholdInvitationUseCase =
        RevokeHouseholdInvitationUseCase(
            householdManagementDataSource = householdManagementDataSource,
        )

    @Single
    fun provideChangeHouseholdMemberUseCase(
        householdManagementDataSource: HouseholdManagementDataSource,
    ): ChangeHouseholdMemberUseCase =
        ChangeHouseholdMemberUseCase(householdManagementDataSource = householdManagementDataSource)

    @Single
    fun provideSetHouseholdPictureUseCase(
        householdDataSource: HouseholdDataSource,
    ): SetHouseholdPictureUseCase = SetHouseholdPictureUseCase(
        householdDataSource = householdDataSource,
    )

    @Single
    fun provideHouseholdPicturesStreamUseCase(
        householdDataSource: HouseholdDataSource,
    ): GetHouseholdsStreamUseCase = GetHouseholdsStreamUseCase(
        householdDataSource = householdDataSource,
    )

    @Single
    fun provideDeleteHouseholdUseCase(
        householdManagementDataSource: HouseholdManagementDataSource,
    ): DeleteHouseholdUseCase =
        DeleteHouseholdUseCase(householdManagementDataSource = householdManagementDataSource)

    @Single
    fun provideGetMemberAccountPositionsUseCase(
        memberAccountPositionDataSource: MemberAccountPositionDataSource,
    ): GetMemberAccountPositionsUseCase =
        GetMemberAccountPositionsUseCase(
            memberAccountPositionDataSource = memberAccountPositionDataSource,
        )

    @Single
    fun provideGetRecurringExpenseFormUseCase(
        recurringExpenseDataSource: RecurringExpenseDataSource,
        expenseAccountDataSource: ExpenseAccountDataSource,
        householdDataSource: HouseholdDataSource,
        context: HouseholdContextDomain,
    ): GetRecurringExpenseFormUseCase =
        GetRecurringExpenseFormUseCase(
            recurringExpenseDataSource = recurringExpenseDataSource,
            expenseAccountDataSource = expenseAccountDataSource,
            householdDataSource = householdDataSource,
            context = context,
        )

    @Single
    fun provideSaveRecurringExpenseUseCase(
        recurringExpenseDataSource: RecurringExpenseDataSource,
    ): SaveRecurringExpenseUseCase =
        SaveRecurringExpenseUseCase(recurringExpenseDataSource = recurringExpenseDataSource)

    @Single
    fun provideDeleteRecurringExpenseUseCase(
        recurringExpenseDataSource: RecurringExpenseDataSource,
    ): DeleteRecurringExpenseUseCase =
        DeleteRecurringExpenseUseCase(recurringExpenseDataSource = recurringExpenseDataSource)

    @Single
    fun provideGetMembersUseCase(householdDataSource: HouseholdDataSource): GetMembersUseCase =
        GetMembersUseCase(householdDataSource = householdDataSource)

    @Single
    fun provideSaveExpenseUseCase(
        expenseDataSource: ExpenseDataSource,
        expenseAccountDataSource: ExpenseAccountDataSource,
        members: GetMembersUseCase,
        context: HouseholdContextDomain,
    ): SaveExpenseUseCase =
        SaveExpenseUseCase(
            expenseDataSource = expenseDataSource,
            expenseAccountDataSource = expenseAccountDataSource,
            members = members,
            context = context,
        )

    @Single
    fun provideControlRecurringExpenseUseCase(
        recurringExpenseDataSource: RecurringExpenseDataSource,
    ): ControlRecurringExpenseUseCase =
        ControlRecurringExpenseUseCase(
            recurringExpenseDataSource = recurringExpenseDataSource,
        )

    @Single
    fun provideGetAccountBalancesStreamUseCase(
        expenseDataSource: ExpenseDataSource,
    ): GetAccountBalancesStreamUseCase =
        GetAccountBalancesStreamUseCase(
            expenseDataSource = expenseDataSource,
        )

    @Single
    fun provideGetAccountLedgerStreamUseCase(
        expenseDataSource: ExpenseDataSource,
        getAccountBalancesStreamUseCase: GetAccountBalancesStreamUseCase,
        getSelectedExpenseAccountStreamUseCase: GetSelectedExpenseAccountStreamUseCase,
    ): GetAccountLedgerStreamUseCase =
        GetAccountLedgerStreamUseCase(
            expenseDataSource = expenseDataSource,
            getAccountBalancesStreamUseCase = getAccountBalancesStreamUseCase,
            getSelectedExpenseAccountStreamUseCase = getSelectedExpenseAccountStreamUseCase,
        )

    @Single
    fun provideGetAccountPeopleUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
        householdDataSource: HouseholdDataSource,
        context: HouseholdContextDomain,
    ): GetAccountPeopleUseCase =
        GetAccountPeopleUseCase(
            expenseAccountDataSource = expenseAccountDataSource,
            householdDataSource = householdDataSource,
            context = context,
        )

    @Single
    fun provideSearchLedgerUseCase(
        expenseDataSource: ExpenseDataSource,
        context: HouseholdContextDomain,
    ): SearchLedgerUseCase =
        SearchLedgerUseCase(expenseDataSource = expenseDataSource, context = context)

    @Single
    fun provideGetRecurringExpensesStreamUseCase(
        recurringExpenseDataSource: RecurringExpenseDataSource,
    ): GetRecurringExpensesStreamUseCase =
        GetRecurringExpensesStreamUseCase(
            recurringExpenseDataSource = recurringExpenseDataSource,
        )

    @Single
    fun provideGetActiveBillsStreamUseCase(
        recurringExpenseDataSource: RecurringExpenseDataSource,
    ): GetActiveBillsStreamUseCase =
        GetActiveBillsStreamUseCase(
            recurringExpenseDataSource = recurringExpenseDataSource,
        )

    @Single
    fun provideGetNextBillStreamUseCase(
        getActiveBillsStreamUseCase: GetActiveBillsStreamUseCase,
    ): GetNextBillStreamUseCase =
        GetNextBillStreamUseCase(
            getActiveBillsStreamUseCase = getActiveBillsStreamUseCase,
        )

    @Single
    fun provideRecordSettlementUseCase(
        expenseDataSource: ExpenseDataSource,
        expenseAccountDataSource: ExpenseAccountDataSource,
        members: GetMembersUseCase,
        context: HouseholdContextDomain,
    ): RecordSettlementUseCase =
        RecordSettlementUseCase(
            expenseDataSource = expenseDataSource,
            expenseAccountDataSource = expenseAccountDataSource,
            members = members,
            context = context,
        )

    @Single
    fun provideFollowFeedUseCase(
        feedDataSource: FeedDataSource,
    ): FollowFeedUseCase =
        FollowFeedUseCase(
            feedDataSource = feedDataSource,
        )

    @Single
    fun provideGetFeedPageUseCase(feedDataSource: FeedDataSource): GetFeedPageUseCase =
        GetFeedPageUseCase(feedDataSource = feedDataSource)

    @Single
    fun provideGetFeedStreamUseCase(
        feedDataSource: FeedDataSource,
    ): GetFeedStreamUseCase =
        GetFeedStreamUseCase(
            feedDataSource = feedDataSource,
        )

    @Single
    fun provideGetHomeTasksStreamUseCase(
        getTasksStreamUseCase: GetTasksStreamUseCase,
        context: HouseholdContextDomain,
    ): GetHomeTasksStreamUseCase =
        GetHomeTasksStreamUseCase(
            getTasksStreamUseCase = getTasksStreamUseCase,
            context = context,
        )

    @Single
    fun provideGetHomeBalanceStreamUseCase(
        getAccountBalancesStreamUseCase: GetAccountBalancesStreamUseCase,
        context: HouseholdContextDomain,
    ): GetHomeBalanceStreamUseCase =
        GetHomeBalanceStreamUseCase(
            getAccountBalancesStreamUseCase = getAccountBalancesStreamUseCase,
            context = context,
        )

    @Single
    fun provideGetHomeShoppingStreamUseCase(
        getShoppingStreamUseCase: GetShoppingStreamUseCase,
        getShoppingSelectionStreamUseCase: GetShoppingSelectionStreamUseCase,
    ): GetHomeShoppingStreamUseCase =
        GetHomeShoppingStreamUseCase(
            getShoppingStreamUseCase = getShoppingStreamUseCase,
            getShoppingSelectionStreamUseCase = getShoppingSelectionStreamUseCase,
        )

    @Single
    fun provideGetMembersStreamUseCase(
        householdDataSource: HouseholdDataSource,
    ): GetMembersStreamUseCase =
        GetMembersStreamUseCase(
            householdDataSource = householdDataSource,
        )

    @Single
    fun provideExportStatementUseCase(
        statementExportDataSource: StatementExportDataSource,
    ): ExportStatementUseCase =
        ExportStatementUseCase(
            statementExportDataSource = statementExportDataSource,
        )

    @Single
    fun provideAddTaskUseCase(
        taskDataSource: TaskDataSource,
        context: HouseholdContextDomain,
    ): AddTaskUseCase =
        AddTaskUseCase(
            taskDataSource = taskDataSource,
            context = context,
        )

    @Single
    fun provideCompleteTaskUseCase(
        taskDataSource: TaskDataSource,
    ): CompleteTaskUseCase =
        CompleteTaskUseCase(
            taskDataSource = taskDataSource,
        )

    @Single
    fun provideGetTasksStreamUseCase(
        taskDataSource: TaskDataSource,
    ): GetTasksStreamUseCase =
        GetTasksStreamUseCase(
            taskDataSource = taskDataSource,
        )

    @Single
    fun provideRemoveTaskUseCase(
        taskDataSource: TaskDataSource,
    ): RemoveTaskUseCase =
        RemoveTaskUseCase(
            taskDataSource = taskDataSource,
        )

    @Single
    fun provideGetSettingsStreamUseCase(
        settingsDataSource: SettingsDataSource,
    ): GetSettingsStreamUseCase =
        GetSettingsStreamUseCase(
            settingsDataSource = settingsDataSource,
        )

    @Single
    fun provideSetNotificationsUseCase(
        settingsDataSource: SettingsDataSource,
    ): SetNotificationsUseCase =
        SetNotificationsUseCase(
            settingsDataSource = settingsDataSource,
        )

    @Single
    fun provideSetThemeUseCase(
        settingsDataSource: SettingsDataSource,
    ): SetThemeUseCase =
        SetThemeUseCase(
            settingsDataSource = settingsDataSource,
        )

    @Single
    fun provideTickShoppingItemsUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): TickShoppingItemsUseCase =
        TickShoppingItemsUseCase(
            shoppingDataSource = shoppingDataSource,
        )

    @Single
    fun provideReadReceiptUseCase(
        receiptReaderDataSource: ReceiptReaderDataSource,
    ): ReadReceiptUseCase =
        ReadReceiptUseCase(
            receiptReaderDataSource = receiptReaderDataSource,
        )

    @Single
    fun provideFindBoughtItemsUseCase(
        getShoppingStreamUseCase: GetShoppingStreamUseCase,
    ): FindBoughtItemsUseCase =
        FindBoughtItemsUseCase(
            getShoppingStreamUseCase = getShoppingStreamUseCase,
        )

    @Single
    fun provideReorderShoppingItemsUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): ReorderShoppingItemsUseCase =
        ReorderShoppingItemsUseCase(
            shoppingDataSource = shoppingDataSource,
        )

    @Single
    fun provideAddShoppingItemsUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): AddShoppingItemsUseCase =
        AddShoppingItemsUseCase(
            shoppingDataSource = shoppingDataSource,
        )

    @Single
    fun provideGetShoppingStreamUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): GetShoppingStreamUseCase =
        GetShoppingStreamUseCase(
            shoppingDataSource = shoppingDataSource,
        )

    @Single
    fun provideSaveShoppingItemUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): SaveShoppingItemUseCase =
        SaveShoppingItemUseCase(
            shoppingDataSource = shoppingDataSource,
        )

    @Single
    fun provideSaveShoppingListUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): SaveShoppingListUseCase =
        SaveShoppingListUseCase(
            shoppingDataSource = shoppingDataSource,
        )

    @Single
    fun provideGetExpenseAccountsStreamUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): GetExpenseAccountsStreamUseCase =
        GetExpenseAccountsStreamUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideGetSelectedExpenseAccountStreamUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): GetSelectedExpenseAccountStreamUseCase =
        GetSelectedExpenseAccountStreamUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideSelectExpenseAccountUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): SelectExpenseAccountUseCase =
        SelectExpenseAccountUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideSaveExpenseAccountUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
        getMembersUseCase: GetMembersUseCase,
        context: HouseholdContextDomain,
        saveAccountGuestUseCase: SaveAccountGuestUseCase,
    ): SaveExpenseAccountUseCase =
        SaveExpenseAccountUseCase(
            expenseAccountDataSource = expenseAccountDataSource,
            getMembersUseCase = getMembersUseCase,
            context = context,
            saveAccountGuestUseCase = saveAccountGuestUseCase,
        )

    @Single
    fun provideSaveAccountGuestUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): SaveAccountGuestUseCase =
        SaveAccountGuestUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideRemoveAccountGuestUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): RemoveAccountGuestUseCase =
        RemoveAccountGuestUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideGetExchangeRateUseCase(
        exchangeRateDataSource: ExchangeRateDataSource,
    ): GetExchangeRateUseCase = GetExchangeRateUseCase(
        exchangeRateDataSource = exchangeRateDataSource,
    )

    @Single
    fun provideGetExpenseAccountUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): GetExpenseAccountUseCase =
        GetExpenseAccountUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideGetExpenseUseCase(expenseDataSource: ExpenseDataSource): GetExpenseUseCase =
        GetExpenseUseCase(expenseDataSource = expenseDataSource)

    @Single
    fun provideDeleteExpenseUseCase(expenseDataSource: ExpenseDataSource): DeleteExpenseUseCase =
        DeleteExpenseUseCase(expenseDataSource = expenseDataSource)

    @Single
    fun provideGetExpenseFormUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
        getExpenseUseCase: GetExpenseUseCase,
        householdDataSource: HouseholdDataSource,
        context: HouseholdContextDomain,
    ): GetExpenseFormUseCase =
        GetExpenseFormUseCase(
            expenseAccountDataSource = expenseAccountDataSource,
            getExpenseUseCase = getExpenseUseCase,
            householdDataSource = householdDataSource,
            context = context,
        )

    @Single
    fun provideGetExpenseAccountFormUseCase(
        getExpenseAccountUseCase: GetExpenseAccountUseCase,
        getMembersUseCase: GetMembersUseCase,
        context: HouseholdContextDomain,
        featureGate: FeatureGate,
    ): GetExpenseAccountFormUseCase =
        GetExpenseAccountFormUseCase(
            getExpenseAccountUseCase = getExpenseAccountUseCase,
            getMembersUseCase = getMembersUseCase,
            context = context,
            featureGate = featureGate,
        )

    @Single
    fun provideResolveExpenseSplitUseCase(): ResolveExpenseSplitUseCase =
        ResolveExpenseSplitUseCase()

    @Single
    fun provideGetShoppingSelectionStreamUseCase(
        shoppingSelectionDataSource: ShoppingSelectionDataSource,
    ): GetShoppingSelectionStreamUseCase =
        GetShoppingSelectionStreamUseCase(shoppingSelectionDataSource = shoppingSelectionDataSource)

    @Single
    fun provideSelectShoppingListUseCase(
        shoppingSelectionDataSource: ShoppingSelectionDataSource,
    ): SelectShoppingListUseCase =
        SelectShoppingListUseCase(shoppingSelectionDataSource = shoppingSelectionDataSource)

    @Single
    fun provideGetShoppingListOrderStreamUseCase(
        shoppingListOrderDataSource: ShoppingListOrderDataSource,
    ): GetShoppingListOrderStreamUseCase =
        GetShoppingListOrderStreamUseCase(shoppingListOrderDataSource = shoppingListOrderDataSource)

    @Single
    fun provideSaveShoppingListOrderUseCase(
        shoppingListOrderDataSource: ShoppingListOrderDataSource,
    ): SaveShoppingListOrderUseCase =
        SaveShoppingListOrderUseCase(shoppingListOrderDataSource = shoppingListOrderDataSource)

    @Single
    fun provideDeleteShoppingListUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): DeleteShoppingListUseCase =
        DeleteShoppingListUseCase(shoppingDataSource = shoppingDataSource)

    @Single
    fun provideGetExpenseAccountOrderStreamUseCase(
        expenseAccountOrderDataSource: ExpenseAccountOrderDataSource,
    ): GetExpenseAccountOrderStreamUseCase =
        GetExpenseAccountOrderStreamUseCase(
            expenseAccountOrderDataSource = expenseAccountOrderDataSource,
        )

    @Single
    fun provideSaveExpenseAccountOrderUseCase(
        expenseAccountOrderDataSource: ExpenseAccountOrderDataSource,
    ): SaveExpenseAccountOrderUseCase =
        SaveExpenseAccountOrderUseCase(
            expenseAccountOrderDataSource = expenseAccountOrderDataSource,
        )

    @Single
    fun provideDeleteExpenseAccountUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
    ): DeleteExpenseAccountUseCase =
        DeleteExpenseAccountUseCase(expenseAccountDataSource = expenseAccountDataSource)

    @Single
    fun provideRemoveCompletedShoppingItemsUseCase(
        shoppingDataSource: ShoppingDataSource,
    ): RemoveCompletedShoppingItemsUseCase =
        RemoveCompletedShoppingItemsUseCase(shoppingDataSource = shoppingDataSource)

    @Single
    fun provideGetFeedSubscriptionsStreamUseCase(
        feedSubscriptionDataSource: FeedSubscriptionDataSource,
    ): GetFeedSubscriptionsStreamUseCase =
        GetFeedSubscriptionsStreamUseCase(feedSubscriptionDataSource = feedSubscriptionDataSource)

    @Single
    fun provideRefreshFeedSubscriptionUseCase(
        feedSubscriptionDataSource: FeedSubscriptionDataSource,
    ): RefreshFeedSubscriptionUseCase =
        RefreshFeedSubscriptionUseCase(feedSubscriptionDataSource = feedSubscriptionDataSource)

    @Single
    fun provideUpdateFeedSubscriptionUseCase(
        feedSubscriptionDataSource: FeedSubscriptionDataSource,
    ): UpdateFeedSubscriptionUseCase =
        UpdateFeedSubscriptionUseCase(feedSubscriptionDataSource = feedSubscriptionDataSource)

    @Single
    fun provideRemoveFeedSubscriptionUseCase(
        feedSubscriptionDataSource: FeedSubscriptionDataSource,
    ): RemoveFeedSubscriptionUseCase =
        RemoveFeedSubscriptionUseCase(feedSubscriptionDataSource = feedSubscriptionDataSource)

    @Single
    fun provideRefreshFeedsUseCase(
        feedSubscriptionDataSource: FeedSubscriptionDataSource,
    ): RefreshFeedsUseCase =
        RefreshFeedsUseCase(feedSubscriptionDataSource = feedSubscriptionDataSource)

    @Single
    fun providePrepareReceiptPhotoUseCase(
        expenseReceiptDataSource: ExpenseReceiptDataSource,
    ): PrepareReceiptPhotoUseCase =
        PrepareReceiptPhotoUseCase(expenseReceiptDataSource = expenseReceiptDataSource)

    @Single
    fun provideGetExpenseReceiptUseCase(
        expenseReceiptDataSource: ExpenseReceiptDataSource,
    ): GetExpenseReceiptUseCase =
        GetExpenseReceiptUseCase(expenseReceiptDataSource = expenseReceiptDataSource)

    @Single
    fun provideDownloadReceiptPhotoUseCase(
        expenseReceiptDataSource: ExpenseReceiptDataSource,
    ): DownloadReceiptPhotoUseCase =
        DownloadReceiptPhotoUseCase(expenseReceiptDataSource = expenseReceiptDataSource)

    @Single
    fun provideSaveExpenseReceiptUseCase(
        expenseReceiptDataSource: ExpenseReceiptDataSource,
    ): SaveExpenseReceiptUseCase =
        SaveExpenseReceiptUseCase(expenseReceiptDataSource = expenseReceiptDataSource)

    @Single
    fun provideRemoveExpenseReceiptUseCase(
        expenseReceiptDataSource: ExpenseReceiptDataSource,
    ): RemoveExpenseReceiptUseCase =
        RemoveExpenseReceiptUseCase(expenseReceiptDataSource = expenseReceiptDataSource)

    @Single
    fun provideSaveSettlementUseCase(expenseDataSource: ExpenseDataSource): SaveSettlementUseCase =
        SaveSettlementUseCase(expenseDataSource)

    @Single
    fun provideRemoveSettlementUseCase(
        expenseDataSource: ExpenseDataSource,
    ): RemoveSettlementUseCase = RemoveSettlementUseCase(expenseDataSource)

    @Single
    fun provideGetSettlementUseCase(expenseDataSource: ExpenseDataSource): GetSettlementUseCase =
        GetSettlementUseCase(expenseDataSource = expenseDataSource)

    @Single
    fun provideGetSettlementFormUseCase(
        expenseAccountDataSource: ExpenseAccountDataSource,
        getSettlementUseCase: GetSettlementUseCase,
        householdDataSource: HouseholdDataSource,
        context: HouseholdContextDomain,
        paymentHandlesDataSource: PaymentHandlesDataSource,
    ): GetSettlementFormUseCase =
        GetSettlementFormUseCase(
            expenseAccountDataSource = expenseAccountDataSource,
            getSettlementUseCase = getSettlementUseCase,
            householdDataSource = householdDataSource,
            context = context,
            getPaymentHandlesUseCase = GetPaymentHandlesUseCase(
                paymentHandlesDataSource = paymentHandlesDataSource,
            ),
        )

    @Single
    fun provideGetMemberProfileStreamUseCase(
        getMembersStreamUseCase: GetMembersStreamUseCase,
        getHomeBalanceStreamUseCase: GetHomeBalanceStreamUseCase,
        getTasksStreamUseCase: GetTasksStreamUseCase,
        paymentHandlesDataSource: PaymentHandlesDataSource,
        context: HouseholdContextDomain,
    ): GetMemberProfileStreamUseCase =
        GetMemberProfileStreamUseCase(
            getMembersStreamUseCase = getMembersStreamUseCase,
            getHomeBalanceStreamUseCase = getHomeBalanceStreamUseCase,
            getTasksStreamUseCase = getTasksStreamUseCase,
            getPaymentHandlesUseCase = GetPaymentHandlesUseCase(
                paymentHandlesDataSource = paymentHandlesDataSource,
            ),
            context = context,
        )

    @Single
    fun provideGetMonthSpendingStreamUseCase(
        expenseDataSource: ExpenseDataSource,
        getSelectedExpenseAccountStreamUseCase: GetSelectedExpenseAccountStreamUseCase,
    ): GetMonthSpendingStreamUseCase = GetMonthSpendingStreamUseCase(
        expenseDataSource = expenseDataSource,
        getSelectedExpenseAccountStreamUseCase = getSelectedExpenseAccountStreamUseCase,
    )

    @Single
    fun provideGetAccountSpendingUseCase(
        expenseDataSource: ExpenseDataSource,
    ): GetAccountSpendingUseCase = GetAccountSpendingUseCase(expenseDataSource = expenseDataSource)

    @Single
    fun provideUpdateTaskUseCase(
        taskDataSource: TaskDataSource,
        context: HouseholdContextDomain,
    ): UpdateTaskUseCase = UpdateTaskUseCase(taskDataSource = taskDataSource, context = context)

    @Single
    fun provideDeleteHouseNoteUseCase(
        houseNotesDataSource: HouseNotesDataSource,
    ): DeleteHouseNoteUseCase = DeleteHouseNoteUseCase(houseNotesDataSource = houseNotesDataSource)

    @Single
    fun provideGetHouseActivityStreamUseCase(
        houseActivityDataSource: HouseActivityDataSource,
    ): GetHouseActivityStreamUseCase =
        GetHouseActivityStreamUseCase(
            houseActivityDataSource = houseActivityDataSource,
        )

    @Single
    fun provideGetHouseNotesStreamUseCase(
        houseNotesDataSource: HouseNotesDataSource,
    ): GetHouseNotesStreamUseCase =
        GetHouseNotesStreamUseCase(
            houseNotesDataSource = houseNotesDataSource,
        )

    @Single
    fun provideSaveHouseNoteUseCase(
        houseNotesDataSource: HouseNotesDataSource,
    ): SaveHouseNoteUseCase = SaveHouseNoteUseCase(houseNotesDataSource = houseNotesDataSource)

    @Single
    fun provideAddSavingsEntryUseCase(
        savingsDataSource: SavingsDataSource,
        context: HouseholdContextDomain,
    ): AddSavingsEntryUseCase =
        AddSavingsEntryUseCase(
            savingsDataSource = savingsDataSource,
            context = context,
        )

    @Single
    fun provideDeleteSavingsEntryUseCase(
        savingsDataSource: SavingsDataSource,
    ): DeleteSavingsEntryUseCase = DeleteSavingsEntryUseCase(savingsDataSource = savingsDataSource)

    @Single
    fun provideDeleteSavingsGoalUseCase(
        savingsDataSource: SavingsDataSource,
    ): DeleteSavingsGoalUseCase = DeleteSavingsGoalUseCase(savingsDataSource = savingsDataSource)

    @Single
    fun provideGetSavingsGoalsStreamUseCase(
        savingsDataSource: SavingsDataSource,
    ): GetSavingsGoalsStreamUseCase =
        GetSavingsGoalsStreamUseCase(
            savingsDataSource = savingsDataSource,
        )

    @Single
    fun provideSaveSavingsGoalUseCase(
        savingsDataSource: SavingsDataSource,
    ): SaveSavingsGoalUseCase = SaveSavingsGoalUseCase(savingsDataSource = savingsDataSource)

    @Single
    fun provideStopSavingsScheduleUseCase(
        savingsDataSource: SavingsDataSource,
    ): StopSavingsScheduleUseCase =
        StopSavingsScheduleUseCase(savingsDataSource = savingsDataSource)

    @Single
    fun provideDeleteMealUseCase(
        dinnerDataSource: DinnerDataSource,
    ): DeleteMealUseCase = DeleteMealUseCase(dinnerDataSource = dinnerDataSource)

    @Single
    fun provideGetKitchenChoicesStreamUseCase(
        kitchenChoicesDataSource: KitchenChoicesDataSource,
    ): GetKitchenChoicesStreamUseCase =
        GetKitchenChoicesStreamUseCase(
            kitchenChoicesDataSource = kitchenChoicesDataSource,
        )

    @Single
    fun provideSetIngredientAtHomeUseCase(
        kitchenChoicesDataSource: KitchenChoicesDataSource,
    ): SetIngredientAtHomeUseCase =
        SetIngredientAtHomeUseCase(
            kitchenChoicesDataSource = kitchenChoicesDataSource,
        )

    @Single
    fun provideSetMealServingsUseCase(
        kitchenChoicesDataSource: KitchenChoicesDataSource,
    ): SetMealServingsUseCase =
        SetMealServingsUseCase(
            kitchenChoicesDataSource = kitchenChoicesDataSource,
        )

    @Single
    fun provideGetDinnerBookStreamUseCase(
        dinnerDataSource: DinnerDataSource,
        starterMealsDataSource: StarterMealsDataSource,
    ): GetDinnerBookStreamUseCase =
        GetDinnerBookStreamUseCase(
            dinnerDataSource = dinnerDataSource,
            starterMealsDataSource = starterMealsDataSource,
        )

    @Single
    fun providePlanDinnersUseCase(
        dinnerDataSource: DinnerDataSource,
    ): PlanDinnersUseCase = PlanDinnersUseCase(dinnerDataSource = dinnerDataSource)

    @Single
    fun providePlanEmptyDaysUseCase(
        dinnerDataSource: DinnerDataSource,
    ): PlanEmptyDaysUseCase = PlanEmptyDaysUseCase(dinnerDataSource = dinnerDataSource)

    @Single
    fun provideSaveMealUseCase(
        dinnerDataSource: DinnerDataSource,
    ): SaveMealUseCase = SaveMealUseCase(dinnerDataSource = dinnerDataSource)

    @Single
    fun provideClaimWishUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): ClaimWishUseCase = ClaimWishUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideDeleteGiftIdeaUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): DeleteGiftIdeaUseCase = DeleteGiftIdeaUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideDeleteWishUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): DeleteWishUseCase = DeleteWishUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideGetWishlistsStreamUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): GetWishlistsStreamUseCase =
        GetWishlistsStreamUseCase(
            wishlistsDataSource = wishlistsDataSource,
        )

    @Single
    fun provideReleaseWishUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): ReleaseWishUseCase = ReleaseWishUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideRemindWishGiversUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): RemindWishGiversUseCase = RemindWishGiversUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideRevealWishUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): RevealWishUseCase = RevealWishUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideSaveGiftIdeaUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): SaveGiftIdeaUseCase = SaveGiftIdeaUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideSaveWishUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): SaveWishUseCase = SaveWishUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideSaveWishlistProfileUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): SaveWishlistProfileUseCase =
        SaveWishlistProfileUseCase(
            wishlistsDataSource = wishlistsDataSource,
        )

    @Single
    fun provideSetWishBuyerUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): SetWishBuyerUseCase = SetWishBuyerUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideSetWishPaidBackUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): SetWishPaidBackUseCase = SetWishPaidBackUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideSetWishReceivedUseCase(
        wishlistsDataSource: WishlistsDataSource,
    ): SetWishReceivedUseCase = SetWishReceivedUseCase(wishlistsDataSource = wishlistsDataSource)

    @Single
    fun provideAddIngredientsToListUseCase(
        addShoppingItemsUseCase: AddShoppingItemsUseCase,
    ): AddIngredientsToListUseCase =
        AddIngredientsToListUseCase(addShoppingItemsUseCase = addShoppingItemsUseCase)
}
