package com.eyther.lumbridge.di.household.datasource

import com.eyther.lumbridge.core.data.network.SupabaseAccess
import com.eyther.lumbridge.core.domain.features.FeatureGate
import com.eyther.lumbridge.features.account.data.network.datasource.CommonPaymentHandlesDataSource
import com.eyther.lumbridge.features.account.domain.datasource.PaymentHandlesDataSource
import com.eyther.lumbridge.features.analytics.domain.datasource.AnalyticsDataSource
import com.eyther.lumbridge.features.dinner.data.local.datasource.CommonKitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.data.network.datasource.CommonDinnerDataSource
import com.eyther.lumbridge.features.dinner.data.network.datasource.CommonStarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.KitchenChoicesDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.expenses.data.local.datasource.CommonExpenseAccountOrderDataSource
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonExpenseDataSource
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonExpenseReceiptDataSource
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonMemberAccountPositionDataSource
import com.eyther.lumbridge.features.expenses.data.network.datasource.CommonRecurringExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExchangeRateDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountOrderDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseReceiptDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.MemberAccountPositionDataSource
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.feed.data.network.datasource.CommonFeedDataSource
import com.eyther.lumbridge.features.feed.data.network.datasource.CommonFeedSubscriptionDataSource
import com.eyther.lumbridge.features.feed.domain.datasource.FeedDataSource
import com.eyther.lumbridge.features.feed.domain.datasource.FeedSubscriptionDataSource
import com.eyther.lumbridge.features.household.data.network.datasource.CommonFeatureGate
import com.eyther.lumbridge.features.household.data.network.datasource.CommonHouseholdManagementDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdManagementDataSource
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.insights.data.export.CommonStatementExportDataSource
import com.eyther.lumbridge.features.insights.domain.datasource.StatementExportDataSource
import com.eyther.lumbridge.features.notes.data.network.datasource.CommonHouseActivityDataSource
import com.eyther.lumbridge.features.notes.data.network.datasource.CommonHouseNotesDataSource
import com.eyther.lumbridge.features.notes.domain.datasource.HouseActivityDataSource
import com.eyther.lumbridge.features.notes.domain.datasource.HouseNotesDataSource
import com.eyther.lumbridge.features.receipts.data.reader.PhoneReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.savings.data.network.datasource.CommonSavingsDataSource
import com.eyther.lumbridge.features.savings.domain.datasource.SavingsDataSource
import com.eyther.lumbridge.features.settings.domain.datasource.SettingsDataSource
import com.eyther.lumbridge.features.shopping.data.local.datasource.CommonShoppingListOrderDataSource
import com.eyther.lumbridge.features.shopping.data.local.datasource.CommonShoppingSelectionDataSource
import com.eyther.lumbridge.features.shopping.data.network.datasource.CommonShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingSelectionDataSource
import com.eyther.lumbridge.features.tasks.data.network.datasource.CommonTaskDataSource
import com.eyther.lumbridge.features.tasks.domain.datasource.TaskDataSource
import com.eyther.lumbridge.features.wishlists.data.network.datasource.CommonWishlistsDataSource
import com.eyther.lumbridge.features.wishlists.domain.datasource.WishlistsDataSource
import com.eyther.lumbridge.games.common.data.network.datasource.CommonGameScoresDataSource
import com.eyther.lumbridge.games.common.domain.datasource.GameScoresDataSource
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class HouseholdDataSourceModule(
    private val context: HouseholdContextDomain,
    private val access: SupabaseAccess,
    private val householdDataSource: HouseholdDataSource,
    private val analyticsDataSource: AnalyticsDataSource,
    private val settingsDataSource: SettingsDataSource,
    private val exchangeRateDataSource: ExchangeRateDataSource,
) {

    @Single
    fun provideHouseholdManagementDataSource(): HouseholdManagementDataSource =
        CommonHouseholdManagementDataSource(access = access, context = context)

    @Single
    fun provideMemberAccountPositionDataSource(): MemberAccountPositionDataSource =
        CommonMemberAccountPositionDataSource(access = access, context = context)

    @Single fun provideHouseholdContextDomain(): HouseholdContextDomain = context

    @Single fun provideSupabaseAccess(): SupabaseAccess = access

    @Single fun provideHouseholdDataSource(): HouseholdDataSource = householdDataSource

    @Single fun provideAnalyticsDataSource(): AnalyticsDataSource = analyticsDataSource

    @Single
    fun provideReceiptReaderDataSource(): ReceiptReaderDataSource = PhoneReceiptReaderDataSource()

    @Single
    fun provideShoppingSelectionDataSource(
        context: HouseholdContextDomain,
    ): ShoppingSelectionDataSource = CommonShoppingSelectionDataSource(context = context)

    @Single
    fun provideShoppingListOrderDataSource(
        context: HouseholdContextDomain,
    ): ShoppingListOrderDataSource = CommonShoppingListOrderDataSource(context = context)

    @Single
    fun provideShoppingDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): ShoppingDataSource =
        CommonShoppingDataSource(
            access = access,
            context = context,
        )

    @Single
    fun provideExpenseAccountOrderDataSource(
        context: HouseholdContextDomain,
    ): ExpenseAccountOrderDataSource = CommonExpenseAccountOrderDataSource(context = context)

    @Single
    fun provideExpenseReceiptDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): ExpenseReceiptDataSource = CommonExpenseReceiptDataSource(access = access, context = context)

    @Single
    fun provideTaskDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): TaskDataSource =
        CommonTaskDataSource(
            access = access,
            context = context,
        )

    @Single
    fun providePaymentHandlesDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): PaymentHandlesDataSource = CommonPaymentHandlesDataSource(
        access = access,
        userId = context.userId,
    )

    @Single
    fun provideExchangeRateDataSource(): ExchangeRateDataSource = exchangeRateDataSource

    @Single
    fun provideFeatureGate(access: SupabaseAccess, context: HouseholdContextDomain): FeatureGate =
        CommonFeatureGate(access = access, context = context)

    @Single
    fun provideExpenseAccountDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): ExpenseAccountDataSource = CommonExpenseAccountDataSource(access = access, context = context)

    @Single
    fun provideExpenseDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): ExpenseDataSource =
        CommonExpenseDataSource(
            access = access,
            context = context,
        )

    @Single
    fun provideRecurringExpenseDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): RecurringExpenseDataSource =
        CommonRecurringExpenseDataSource(
            access = access,
            context = context,
        )

    @Single
    fun provideFeedDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): FeedDataSource =
        CommonFeedDataSource(
            access = access,
            context = context,
        )

    @Single
    fun provideFeedSubscriptionDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): FeedSubscriptionDataSource =
        CommonFeedSubscriptionDataSource(access = access, context = context)

    @Single
    fun provideStatementExportDataSource(): StatementExportDataSource =
        CommonStatementExportDataSource()

    @Single fun provideSettingsDataSource(): SettingsDataSource = settingsDataSource

    @Single
    fun provideHouseNotesDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): HouseNotesDataSource = CommonHouseNotesDataSource(access = access, context = context)

    @Single
    fun provideGameScoresDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): GameScoresDataSource = CommonGameScoresDataSource(access = access, householdId = context.id)

    @Single
    fun provideHouseActivityDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): HouseActivityDataSource = CommonHouseActivityDataSource(access = access, context = context)

    @Single
    fun provideSavingsDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): SavingsDataSource = CommonSavingsDataSource(access = access, context = context)

    @Single
    fun provideDinnerDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): DinnerDataSource = CommonDinnerDataSource(access = access, context = context)

    @Single
    fun provideWishlistsDataSource(
        access: SupabaseAccess,
        context: HouseholdContextDomain,
    ): WishlistsDataSource = CommonWishlistsDataSource(access = access, context = context)

    @Single
    fun provideStarterMealsDataSource(): StarterMealsDataSource =
        CommonStarterMealsDataSource(access = access)

    @Single
    fun provideKitchenChoicesDataSource(): KitchenChoicesDataSource =
        CommonKitchenChoicesDataSource(context = context)
}
