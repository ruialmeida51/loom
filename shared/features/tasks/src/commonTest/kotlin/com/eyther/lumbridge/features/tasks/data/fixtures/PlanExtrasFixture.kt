package com.eyther.lumbridge.features.tasks.data.fixtures

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.dinner.domain.datasource.DinnerDataSource
import com.eyther.lumbridge.features.dinner.domain.datasource.StarterMealsDataSource
import com.eyther.lumbridge.features.dinner.domain.model.DinnerBookDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerDayDomain
import com.eyther.lumbridge.features.dinner.domain.model.DinnerKindDomain
import com.eyther.lumbridge.features.dinner.domain.model.MealDomain
import com.eyther.lumbridge.features.dinner.domain.usecase.GetDinnerBookStreamUseCase
import com.eyther.lumbridge.features.expenses.domain.datasource.RecurringExpenseDataSource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseActionDomain
import com.eyther.lumbridge.features.expenses.domain.model.RecurringExpenseDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetActiveBillsStreamUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

/** What Plan borrows from Dinner and Money. [dinnersFail] and [billsFail] break one of them. */
internal class PlanExtrasFixture(
    private val dinners: List<DinnerDayDomain> = emptyList(),
    private val bills: List<RecurringExpenseDomain> = emptyList(),
    var dinnersFail: Boolean = false,
    var billsFail: Boolean = false,
) {
    val askedDates = mutableListOf<ClosedRange<LocalDate>?>()
    var billLoads = 0
        private set

    private val dinnerDataSource = object : DinnerDataSource {
        override fun stream(dates: ClosedRange<LocalDate>?): Flow<AppResult<DinnerBookDomain>> =
            flow {
                askedDates += dates
                val asked = dinners.filter { dates == null || it.day in dates }
                emit(
                    if (dinnersFail) AppResult.Failure(CommonError.NoConnection())
                    else AppResult.Success(DinnerBookDomain(days = asked)),
                )
            }

        override suspend fun saveMeal(meal: MealDomain): AppResult<Unit> = error("Not used")

        override suspend fun deleteMeal(meal: MealDomain): AppResult<Unit> = error("Not used")

        override suspend fun plan(
            days: List<DinnerDayDomain>,
            onlyIfEmpty: Boolean,
        ): AppResult<Unit> = error("Not used")
    }

    private val starterMealsDataSource = object : StarterMealsDataSource {
        override fun stream(): Flow<AppResult<List<MealDomain>>> =
            flowOf(AppResult.Success(emptyList()))
    }

    private val recurringExpenseDataSource = object : RecurringExpenseDataSource {
        override fun stream(accountId: String): Flow<AppResult<List<RecurringExpenseDomain>>> =
            flow {
                billLoads++
                emit(
                    if (billsFail) AppResult.Failure(CommonError.NoConnection())
                    else AppResult.Success(bills),
                )
            }

        override suspend fun getRule(
            id: String,
            accountId: String,
        ): AppResult<RecurringExpenseDomain> = error("Not used")

        override suspend fun save(
            rule: RecurringExpenseDomain,
        ): AppResult<RecurringExpenseDomain> = error("Not used")

        override suspend fun delete(rule: RecurringExpenseDomain): AppResult<Unit> =
            error("Not used")

        override suspend fun controlSchedule(
            rule: RecurringExpenseDomain,
            action: RecurringExpenseActionDomain,
        ): AppResult<RecurringExpenseDomain> = error("Not used")
    }

    val dinnerBook = GetDinnerBookStreamUseCase(
        dinnerDataSource = dinnerDataSource,
        starterMealsDataSource = starterMealsDataSource,
    )
    val activeBills = GetActiveBillsStreamUseCase(
        recurringExpenseDataSource = recurringExpenseDataSource,
    )
}

internal fun dinnerFixture(day: LocalDate, cookId: String?): DinnerDayDomain =
    DinnerDayDomain(
        day = day,
        kind = if (cookId == null) DinnerKindDomain.LEFTOVERS else DinnerKindDomain.MEAL,
        title = "Curry",
        cookId = cookId,
    )

internal fun billFixture(id: String, nextOn: LocalDate): RecurringExpenseDomain =
    RecurringExpenseDomain(
        id = id,
        title = id,
        amountMinor = 85_000,
        paidBy = "you",
        category = ExpenseCategoryDomain.BILLS,
        nextOn = nextOn,
        anchorDay = nextOn.day,
        active = true,
        cancelled = false,
        createdBy = "you",
        version = 1,
        shares = mapOf("you" to 85_000L),
        accountId = "home",
    )
