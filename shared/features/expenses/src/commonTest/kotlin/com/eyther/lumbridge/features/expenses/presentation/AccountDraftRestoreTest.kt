package com.eyther.lumbridge.features.expenses.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.expenses.data.fixtures.ExpenseFormFixture
import com.eyther.lumbridge.features.expenses.domain.datasource.ExpenseAccountDataSource
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountIconDomain
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountFormUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.GetExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.RemoveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveAccountGuestUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SaveExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.domain.usecase.SelectExpenseAccountUseCase
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.ExpenseAccountFormScreenViewModel
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseAccountFormScreenViewModelContract.RedirectTo
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** What a new account's form keeps when the system closes the app in the background. */
@OptIn(ExperimentalCoroutinesApi::class)
class AccountDraftRestoreTest {
    private val fixture = ExpenseFormFixture()
    private val store = ViewModelStore()
    private val phone = SavedStateHandle()
    private var sent: ExpenseAccountDomain? = null
    private var sentIcon: ExpenseAccountIconDomain? = null
    private var stored: ExpenseAccountDomain? = null

    @Test
    fun anAccountThatHadBeenSavedOpensInsteadOfItsForm() = draftTest {
        val before = open(phone)
        before.onNameChanged("Ski trip ")
        runCurrent()
        before.onSave()
        runCurrent()
        val account = assertNotNull(sent)

        val stillNew = open(closeApp())
        assertNull(stillNew.state.value.redirectTo)
        assertEquals(ExpenseAccountIconDomain.TRAVEL, sentIcon)
        assertEquals("Ski trip ", stillNew.state.value.name)

        stored = account.copy(version = 1)
        val after = open(closeApp())
        assertEquals(
            RedirectTo.AlreadySaved(accountId = account.id),
            after.state.value.redirectTo,
        )
    }

    @Test
    fun theIconIsOnlySentWhenItWasChanged() = draftTest {
        // Nobody chose an icon yet, so the form shows the usual one.
        stored = fixture.account.copy(id = "trip", isDefault = false, icon = null, version = 1)
        val viewModel = open(phone, accountId = "trip")
        viewModel.onNameChanged("Porto 2026")
        runCurrent()
        viewModel.onSave()
        runCurrent()
        assertEquals("Porto 2026", assertNotNull(sent).name)
        assertNull(sentIcon)

        viewModel.onIconChanged(ExpenseAccountIconDomain.GIFT)
        runCurrent()
        viewModel.onSave()
        runCurrent()
        assertEquals(ExpenseAccountIconDomain.GIFT, sentIcon)
    }

    @Test
    fun whoeverLeftTheHouseholdIsNoLongerChosen() = draftTest {
        live("you", "alex", "sam")
        open(phone).onParticipantToggled("alex")
        runCurrent()

        live("you", "alex")
        val after = open(closeApp())
        assertEquals(setOf("you"), after.state.value.selected)
        assertNotNull(after.state.value.notice)
    }

    private val accounts = object : ExpenseAccountDataSource by fixture.accounts {
        override suspend fun getAccount(id: String): AppResult<ExpenseAccountDomain> =
            stored?.let { AppResult.Success(it) } ?: AppResult.Failure(CommonError.NotFound())

        override suspend fun saveAccount(
            account: ExpenseAccountDomain,
            newIcon: ExpenseAccountIconDomain?,
        ): AppResult<ExpenseAccountDomain> {
            sent = account
            sentIcon = newIcon
            return AppResult.Failure(CommonError.NoConnection())
        }
    }

    private fun live(vararg people: String) {
        fixture.membersResult = CompletableDeferred(
            AppResult.Success(people.map { MemberDomain(id = it, name = it, role = "member") }),
        )
    }

    private fun closeApp(): SavedStateHandle =
        SavedStateHandle.createHandle(
            restoredState = phone.savedStateProvider().saveState(),
            defaultState = null,
        )

    private fun TestScope.open(
        savedStateHandle: SavedStateHandle,
        accountId: String? = null,
    ): ExpenseAccountFormScreenViewModel {
        val getMembers = GetMembersUseCase(fixture.household)
        val saveGuest = SaveAccountGuestUseCase(accounts)
        val viewModel = ExpenseAccountFormScreenViewModel(
            params = ExpenseAccountFormScreenViewModelContract.Params(accountId = accountId),
            getExpenseAccountFormUseCase = GetExpenseAccountFormUseCase(
                getExpenseAccountUseCase = GetExpenseAccountUseCase(accounts),
                getMembersUseCase = getMembers,
                context = fixture.context,
                featureGate = { true },
            ),
            saveExpenseAccountUseCase = SaveExpenseAccountUseCase(
                expenseAccountDataSource = accounts,
                getMembersUseCase = getMembers,
                context = fixture.context,
                saveAccountGuestUseCase = saveGuest,
            ),
            selectExpenseAccountUseCase = SelectExpenseAccountUseCase(accounts),
            saveAccountGuestUseCase = saveGuest,
            removeAccountGuestUseCase = RemoveAccountGuestUseCase(accounts),
            context = fixture.context,
            logManager = LogManager(),
            savedStateHandle = savedStateHandle,
        )
        store.put("account", viewModel)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.state.collect()
        }
        runCurrent()
        return viewModel
    }

    private fun draftTest(test: suspend TestScope.() -> Unit) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        live("you", "alex")
        try {
            test()
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }
}
