package com.eyther.lumbridge.di

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.di.account.AccountDataSourceModule
import com.eyther.lumbridge.di.account.AccountModule
import com.eyther.lumbridge.di.account.ProvidedAccountDataSourceModule
import com.eyther.lumbridge.di.account.module
import com.eyther.lumbridge.di.application.ApplicationModule
import com.eyther.lumbridge.di.application.module
import com.eyther.lumbridge.di.household.HouseholdModule
import com.eyther.lumbridge.di.household.datasource.HouseholdDataSourceModule
import com.eyther.lumbridge.di.household.datasource.ProvidedHouseholdDataSourceModule
import com.eyther.lumbridge.di.household.datasource.module
import com.eyther.lumbridge.di.household.module
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.datasource.ProfileDataSource
import com.eyther.lumbridge.features.admin.domain.datasource.AdminDataSource
import com.eyther.lumbridge.features.analytics.domain.datasource.AnalyticsDataSource
import com.eyther.lumbridge.features.diagnostics.domain.datasource.DiagnosticsDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExchangeRateDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseReceiptDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.MemberAccountPositionDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.feed.domain.datasource.FeedDataSource
import com.eyther.lumbridge.features.feed.domain.datasource.FeedSubscriptionDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdManagementDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.insights.domain.datasource.StatementExportDataSource
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.settings.domain.datasource.SettingsDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingSelectionDataSource
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import org.koin.core.module.Module

fun applicationModules(): List<Module> = listOf(ApplicationModule().module())

fun householdModules(
    context: HouseholdContextDomain,
    access: SupabaseAccess,
    householdDataSource: HouseholdDataSource,
    analyticsDataSource: AnalyticsDataSource,
    settingsDataSource: SettingsDataSource,
    exchangeRateDataSource: ExchangeRateDataSource,
): List<Module> =
    listOf(
        HouseholdModule().module(),
        HouseholdDataSourceModule(
                context = context,
                access = access,
                householdDataSource = householdDataSource,
                analyticsDataSource = analyticsDataSource,
                settingsDataSource = settingsDataSource,
                exchangeRateDataSource = exchangeRateDataSource,
            )
            .module(),
    )

fun providedHouseholdModules(
    context: HouseholdContextDomain,
    householdDataSource: HouseholdDataSource,
    householdManagementDataSource: HouseholdManagementDataSource,
    memberAccountPositionDataSource: MemberAccountPositionDataSource,
    analyticsDataSource: AnalyticsDataSource,
    shoppingDataSource: ShoppingDataSource,
    receiptReaderDataSource: ReceiptReaderDataSource,
    shoppingSelectionDataSource: ShoppingSelectionDataSource,
    shoppingListOrderDataSource: ShoppingListOrderDataSource,
    taskDataSource: TaskDataSource,
    expenseAccountDataSource: ExpenseAccountDataSource,
    expenseAccountOrderDataSource: ExpenseAccountOrderDataSource,
    expenseDataSource: ExpenseDataSource,
    expenseReceiptDataSource: ExpenseReceiptDataSource,
    recurringExpenseDataSource: RecurringExpenseDataSource,
    feedDataSource: FeedDataSource,
    feedSubscriptionDataSource: FeedSubscriptionDataSource,
    statementExportDataSource: StatementExportDataSource,
    settingsDataSource: SettingsDataSource,
    paymentHandlesDataSource: PaymentHandlesDataSource,
    exchangeRateDataSource: ExchangeRateDataSource,
    houseNotesDataSource: HouseNotesDataSource,
    gameScoresDataSource: GameScoresDataSource,
    houseActivityDataSource: HouseActivityDataSource,
    savingsDataSource: SavingsDataSource,
    dinnerDataSource: DinnerDataSource,
    wishlistsDataSource: WishlistsDataSource,
    starterMealsDataSource: StarterMealsDataSource,
): List<Module> =
    listOf(
        HouseholdModule().module(),
        ProvidedHouseholdDataSourceModule(
                context = context,
                householdDataSource = householdDataSource,
                householdManagementDataSource = householdManagementDataSource,
                memberAccountPositionDataSource = memberAccountPositionDataSource,
                analyticsDataSource = analyticsDataSource,
                shoppingDataSource = shoppingDataSource,
                receiptReaderDataSource = receiptReaderDataSource,
                shoppingSelectionDataSource = shoppingSelectionDataSource,
                shoppingListOrderDataSource = shoppingListOrderDataSource,
                taskDataSource = taskDataSource,
                expenseAccountDataSource = expenseAccountDataSource,
                expenseAccountOrderDataSource = expenseAccountOrderDataSource,
                expenseDataSource = expenseDataSource,
                expenseReceiptDataSource = expenseReceiptDataSource,
                recurringExpenseDataSource = recurringExpenseDataSource,
                feedDataSource = feedDataSource,
                feedSubscriptionDataSource = feedSubscriptionDataSource,
                statementExportDataSource = statementExportDataSource,
                settingsDataSource = settingsDataSource,
                paymentHandlesDataSource = paymentHandlesDataSource,
                exchangeRateDataSource = exchangeRateDataSource,
                houseNotesDataSource = houseNotesDataSource,
                gameScoresDataSource = gameScoresDataSource,
                houseActivityDataSource = houseActivityDataSource,
                savingsDataSource = savingsDataSource,
                dinnerDataSource = dinnerDataSource,
                wishlistsDataSource = wishlistsDataSource,
                starterMealsDataSource = starterMealsDataSource,
            )
            .module(),
    )

fun accountModules(
    userId: String,
    access: SupabaseAccess,
    profileDataSource: ProfileDataSource,
    householdDataSource: HouseholdDataSource,
    analyticsDataSource: AnalyticsDataSource,
    diagnosticsDataSource: DiagnosticsDataSource,
): List<Module> =
    listOf(
        AccountModule().module(),
        AccountDataSourceModule(
                userId = userId,
                access = access,
                profileDataSource = profileDataSource,
                householdDataSource = householdDataSource,
                analyticsDataSource = analyticsDataSource,
                diagnosticsDataSource = diagnosticsDataSource,
            )
            .module(),
    )

fun providedAccountModules(
    profileDataSource: ProfileDataSource,
    householdDataSource: HouseholdDataSource,
    analyticsDataSource: AnalyticsDataSource,
    diagnosticsDataSource: DiagnosticsDataSource,
    settingsDataSource: SettingsDataSource,
    paymentHandlesDataSource: PaymentHandlesDataSource,
    adminDataSource: AdminDataSource,
): List<Module> =
    listOf(
        AccountModule().module(),
        ProvidedAccountDataSourceModule(
                profileDataSource = profileDataSource,
                householdDataSource = householdDataSource,
                analyticsDataSource = analyticsDataSource,
                diagnosticsDataSource = diagnosticsDataSource,
                settingsDataSource = settingsDataSource,
                paymentHandlesDataSource = paymentHandlesDataSource,
                adminDataSource = adminDataSource,
            )
            .module(),
    )
