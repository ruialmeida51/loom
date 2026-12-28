package com.eyther.lumbridge.di.household.datasource

import com.eyther.lumbridge.core.domain.features.FeatureGate
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.analytics.domain.datasource.AnalyticsDataSource
import com.eyther.lumbridge.features.dinner.data.local.datasource.CommonKitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource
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
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class ProvidedHouseholdDataSourceModule(
    private val context: HouseholdContextDomain,
    private val householdDataSource: HouseholdDataSource,
    private val householdManagementDataSource: HouseholdManagementDataSource,
    private val memberAccountPositionDataSource: MemberAccountPositionDataSource,
    private val analyticsDataSource: AnalyticsDataSource,
    private val shoppingSelectionDataSource: ShoppingSelectionDataSource,
    private val shoppingDataSource: ShoppingDataSource,
    private val receiptReaderDataSource: ReceiptReaderDataSource,
    private val shoppingListOrderDataSource: ShoppingListOrderDataSource,
    private val taskDataSource: TaskDataSource,
    private val expenseAccountDataSource: ExpenseAccountDataSource,
    private val expenseAccountOrderDataSource: ExpenseAccountOrderDataSource,
    private val expenseDataSource: ExpenseDataSource,
    private val expenseReceiptDataSource: ExpenseReceiptDataSource,
    private val recurringExpenseDataSource: RecurringExpenseDataSource,
    private val feedDataSource: FeedDataSource,
    private val feedSubscriptionDataSource: FeedSubscriptionDataSource,
    private val statementExportDataSource: StatementExportDataSource,
    private val settingsDataSource: SettingsDataSource,
    private val paymentHandlesDataSource: PaymentHandlesDataSource,
    private val exchangeRateDataSource: ExchangeRateDataSource,
    private val houseNotesDataSource: HouseNotesDataSource,
    private val gameScoresDataSource: GameScoresDataSource,
    private val houseActivityDataSource: HouseActivityDataSource,
    private val savingsDataSource: SavingsDataSource,
    private val dinnerDataSource: DinnerDataSource,
    private val wishlistsDataSource: WishlistsDataSource,
    private val starterMealsDataSource: StarterMealsDataSource,
    private val featureGate: FeatureGate = FeatureGate.AllOn,
) {
    @Single fun provideExchangeRateDataSource(): ExchangeRateDataSource = exchangeRateDataSource

    @Single fun providePaymentHandlesDataSource(): PaymentHandlesDataSource =
        paymentHandlesDataSource

    @Single fun provideFeatureGate(): FeatureGate = featureGate

    @Single
    fun provideHouseholdManagementDataSource(): HouseholdManagementDataSource =
        householdManagementDataSource

    @Single
    fun provideMemberAccountPositionDataSource(): MemberAccountPositionDataSource =
        memberAccountPositionDataSource

    @Single fun provideHouseholdContextDomain(): HouseholdContextDomain = context

    @Single fun provideHouseholdDataSource(): HouseholdDataSource = householdDataSource

    @Single fun provideAnalyticsDataSource(): AnalyticsDataSource = analyticsDataSource

    @Single
    fun provideShoppingSelectionDataSource(): ShoppingSelectionDataSource =
        shoppingSelectionDataSource

    @Single
    fun provideReceiptReaderDataSource(): ReceiptReaderDataSource = receiptReaderDataSource

    @Single fun provideShoppingDataSource(): ShoppingDataSource = shoppingDataSource

    @Single
    fun provideShoppingListOrderDataSource(): ShoppingListOrderDataSource =
        shoppingListOrderDataSource

    @Single fun provideTaskDataSource(): TaskDataSource = taskDataSource

    @Single
    fun provideExpenseAccountDataSource(): ExpenseAccountDataSource = expenseAccountDataSource

    @Single
    fun provideExpenseReceiptDataSource(): ExpenseReceiptDataSource = expenseReceiptDataSource

    @Single
    fun provideExpenseAccountOrderDataSource(): ExpenseAccountOrderDataSource =
        expenseAccountOrderDataSource

    @Single fun provideExpenseDataSource(): ExpenseDataSource = expenseDataSource

    @Single
    fun provideRecurringExpenseDataSource(): RecurringExpenseDataSource = recurringExpenseDataSource

    @Single fun provideFeedDataSource(): FeedDataSource = feedDataSource

    @Single
    fun provideFeedSubscriptionDataSource(): FeedSubscriptionDataSource = feedSubscriptionDataSource

    @Single
    fun provideStatementExportDataSource(): StatementExportDataSource = statementExportDataSource

    @Single fun provideSettingsDataSource(): SettingsDataSource = settingsDataSource

    @Single fun provideGameScoresDataSource(): GameScoresDataSource = gameScoresDataSource

    @Single fun provideHouseNotesDataSource(): HouseNotesDataSource = houseNotesDataSource

    @Single fun provideHouseActivityDataSource(): HouseActivityDataSource = houseActivityDataSource

    @Single fun provideSavingsDataSource(): SavingsDataSource = savingsDataSource

    @Single fun provideDinnerDataSource(): DinnerDataSource = dinnerDataSource

    @Single fun provideWishlistsDataSource(): WishlistsDataSource = wishlistsDataSource

    @Single fun provideStarterMealsDataSource(): StarterMealsDataSource = starterMealsDataSource

    @Single
    fun provideKitchenChoicesDataSource(): KitchenChoicesDataSource =
        CommonKitchenChoicesDataSource(context = context)
}
