package com.eyther.lumbridge.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.lifecycle.viewModelScope
import com.eyther.lumbridge.app.authentication.data.SessionRecoveryFixtureViewModel
import com.eyther.lumbridge.app.demo.DemoPortalHost
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.navigation.LoomLauncher
import com.eyther.lumbridge.app.testutil.AppRestart
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.authentication.presentation.model.SessionStageUi
import com.eyther.lumbridge.features.authentication.presentation.screen.SessionScreen
import com.eyther.lumbridge.features.authentication.presentation.viewmodel.contracts.SessionState
import com.eyther.lumbridge.features.expenses.domain.model.SettlementDomain
import com.eyther.lumbridge.navigation.push.data.PendingPush
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.cancel

/** Coming back after the system closed the app in the background. */
@OptIn(ExperimentalTestApi::class)
class RestoredPlaceUiTest {
    private val nest = DemoHouseholdStore(DemoHouseholdStore.households.first())
    private val flat = DemoHouseholdStore(DemoHouseholdStore.households.last())
    private val app = AppRestart()
    private var selected by mutableStateOf(nest.context.id)

    @Test
    fun aPageInsideATabComesBack() = appTest {
        openMoney()
        onNodeWithTag("expenses_content").performScrollToNode(hasTestTag("settle_up"))
        onNodeWithTag("settle_up").performClick()
        awaitLoadedDestination("settle_up_content")
        app.restart(test = this)
        awaitLoadedDestination("settle_up_content")
    }

    /** An older version kept your own profile where the others' are. */
    @Test
    fun yourOwnSavedProfileOpensYourAccount() = appTest {
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_person_${DemoHouseholdStore.SAM}").performClick()
        awaitLoadedDestination("member_profile")
        app.rewriteSaved(
            test = this,
            old = DemoHouseholdStore.SAM,
            new = DemoHouseholdStore.USER,
        )
        app.restart(test = this)
        awaitLoadedDestination("account_content")
        onNodeWithContentDescription("Back").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("member_profile").assertDoesNotExist()
    }

    @Test
    fun billsStayChosen() = appTest {
        openMoney()
        onNodeWithTag("money_bills").performClick()
        app.restart(test = this)
        awaitLoadedDestination("expenses_content")
        onNodeWithTag("money_bills").assertIsSelected()
        awaitTag("recurring_bill_Internet")
    }

    @Test
    fun aHalfTypedExpenseComesBackMoreThanOnce() = appTest {
        openMoney()
        startExpense(title = "Fish market")
        repeat(2) {
            app.restart(test = this)
            awaitTag("expense_title")
            onNodeWithTag("expense_title").assertTextContains("Fish market")
            onNodeWithTag("expense_amount").assertTextContains("12.50")
        }
        onNodeWithTag("save_expense").performClick()
        awaitLoadedDestination("expenses_content")
        waitUntil(timeoutMillis = 5_000) { nest.expenses.value.any { it.title == "Fish market" } }
    }

    @Test
    fun anExpenseSavedInTheBackgroundOpensItself() = appTest {
        openMoney()
        startExpense(title = "Fish market")
        savesInTheBackground(button = "save_expense")
        awaitLoadedDestination("expense_details_content")
        onNodeWithText("Fish market").assertExists()
        onNodeWithText(ALREADY_SAVED).assertExists()
        onNodeWithContentDescription("Back").performClick()
        awaitLoadedDestination("expenses_content")
        assertEquals(1, nest.expenses.value.count { it.title == "Fish market" })
    }

    @Test
    fun anExpenseAddedOnHomeAndSavedInTheBackgroundOpensItselfInMoney() = appTest {
        startExpense(title = "Fish market", button = "home_add_expense")
        savesInTheBackground(button = "save_expense")
        awaitLoadedDestination("expense_details_content")
        onNodeWithText(ALREADY_SAVED).assertExists()
        onNodeWithContentDescription("Back").performClick()
        awaitLoadedDestination("expenses_content")
        onNodeWithTag("navigation_home").performClick()
        awaitLoadedDestination("home_content")
    }

    @Test
    fun aPaymentSavedInTheBackgroundOpensItself() = appTest {
        openMoney()
        onNodeWithTag("settle_up").performClick()
        awaitLoadedDestination("settle_up_content")
        onAllNodesWithTag("record_payment").onFirst().performClick()
        awaitTag("repayment_amount")
        onNodeWithTag("repayment_amount").performTextReplacement("4.20")
        savesInTheBackground(button = "record_repayment_submit")
        awaitLoadedDestination("payment_details_content")
        onNodeWithText(ALREADY_SAVED).assertExists()
        onNodeWithContentDescription("Back").performClick()
        awaitLoadedDestination("settle_up_content")
    }

    @Test
    fun anAccountSavedInTheBackgroundOpensItself() = appTest {
        openMoney()
        onNodeWithTag("balances_actions").performClick()
        onNodeWithText("All accounts").performClick()
        onNodeWithText("New trip or event").performClick()
        awaitTag("account_name")
        onNodeWithTag("account_name").performTextReplacement("Ski trip")
        savesInTheBackground(button = "save_expense_account")
        awaitTag("account_name")
        onNodeWithTag("account_name").assertTextContains("Ski trip")
        onNodeWithText(ALREADY_SAVED).assertExists()
        onNodeWithText("Edit account").assertExists()
    }

    @Test
    fun theFormAfterARestoredOneStartsEmpty() = appTest {
        openMoney()
        startExpense(title = "Fish market")
        app.restart(test = this)
        awaitTag("expense_title")
        onNodeWithText("Fish market").assertExists()
        onNodeWithContentDescription("Back").performClick()
        awaitLoadedDestination("expenses_content")
        startExpense(title = "")
        onNodeWithText("Fish market").assertDoesNotExist()
        onNodeWithText("12.50").assertDoesNotExist()
    }

    @Test
    fun aNewExpenseStaysOnTheChosenAccount() = appTest {
        openMoney()
        startExpense(title = "Port tasting")
        onNodeWithTag("expense_account_picker").performScrollTo().performClick()
        onNodeWithTag("expense_account_Porto weekend").performClick()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithText("Porto weekend").fetchSemanticsNodes().isNotEmpty()
        }
        app.restart(test = this)
        awaitTag("expense_title")
        onNodeWithTag("save_expense").performClick()
        awaitLoadedDestination("expenses_content")
        waitUntil(timeoutMillis = 5_000) {
            nest.expenses.value.any {
                it.title == "Port tasting" && it.accountId == DemoHouseholdStore.TRIP
            }
        }
    }

    @Test
    fun anEditedPaymentComesBack() = appTest {
        nest.settlements.value = listOf(
            SettlementDomain(
                id = "payment",
                from = DemoHouseholdStore.ALEX,
                to = DemoHouseholdStore.USER,
                amountMinor = 1250,
                occurredOn = today(nest.context.timeZone),
                accountId = nest.context.id,
                createdBy = DemoHouseholdStore.ALEX,
                version = 1,
            ),
        )
        openMoney()
        onNodeWithTag("expenses_content")
            .performScrollToNode(hasTestTag("payment_card_payment"))
        onNodeWithTag("payment_card_payment").performTouchInput {
            click(Offset(x = 24f, y = height / 2f))
        }
        awaitLoadedDestination("payment_details_content")
        onNodeWithTag("record_menu").performClick()
        onNodeWithText("Edit").performClick()
        keeps(field = "repayment_amount", text = "4.20")
    }

    @Test
    fun aNewPaymentComesBack() = appTest {
        openMoney()
        onNodeWithTag("settle_up").performClick()
        awaitLoadedDestination("settle_up_content")
        onAllNodesWithTag("record_payment").onFirst().performClick()
        keeps(field = "repayment_amount", text = "4.20")
    }

    @Test
    fun anEditedBillComesBack() = appTest {
        openMoney()
        onNodeWithTag("money_bills").performClick()
        awaitTag("recurring_bill_Internet")
        onNodeWithTag("recurring_bill_Internet").performScrollTo().performClick()
        keeps(field = "expense_title", text = "Faster internet")
    }

    @Test
    fun aNewAccountComesBack() = appTest {
        openMoney()
        onNodeWithTag("balances_actions").performClick()
        onNodeWithText("All accounts").performClick()
        onNodeWithText("New trip or event").performClick()
        keeps(field = "account_name", text = "Ski trip")
    }

    @Test
    fun aNewChoreComesBack() = appTest {
        onNodeWithTag("navigation_plan").performClick()
        awaitLoadedDestination("tasks_content")
        onNodeWithTag("add_task").performClick()
        keeps(field = "task_title", text = "Descale the kettle")
    }

    @Test
    fun aNewNoteComesBack() = tileTest(tile = "notes") {
        onNodeWithTag("add_note").performClick()
        keeps(field = "note_title", text = "Boiler")
    }

    @Test
    fun aNewMealComesBack() = tileTest(tile = "dinner") {
        onNodeWithTag("add_meal").performClick()
        keeps(field = "meal_name", text = "Fish stew")
    }

    @Test
    fun aNewGoalComesBack() = tileTest(tile = "savings") {
        onNodeWithTag("add_goal").performClick()
        keeps(field = "goal_name", text = "Kayak")
    }

    @Test
    fun moneyForAGoalComesBack() = tileTest(tile = "savings") {
        onNodeWithTag("goal_Japan trip").performClick()
        awaitLoadedDestination("savings_goal_content")
        onNodeWithTag("goal_add_money").performClick()
        keeps(field = "savings_amount", text = "60")
    }

    @Test
    fun anEditedChoreComesBackOverTheNewestVersion() = appTest {
        val chore = nest.tasks.value.first { !it.completed }
        onNodeWithTag("navigation_plan").performClick()
        awaitLoadedDestination("tasks_content")
        onNodeWithTag("tasks_content").performScrollToNode(hasTestTag("task_${chore.id}"))
        onNodeWithTag("task_${chore.id}").performClick()
        awaitTag("task_title")
        onNodeWithTag("task_title").performTextReplacement("Water the tall plants")
        app.restart(test = this) {
            nest.tasks.value = nest.tasks.value.map { task ->
                if (task.id == chore.id) task.copy(assigneeId = DemoHouseholdStore.SAM) else task
            }
        }
        awaitTag("task_title")
        onNodeWithTag("task_title").assertTextContains("Water the tall plants")
        onNodeWithText(CHANGED).assertExists()
        onNodeWithTag("save_task").performClick()
        waitUntil(timeoutMillis = 5_000) {
            nest.tasks.value.any {
                it.id == chore.id &&
                    it.title == "Water the tall plants" &&
                    it.assigneeId == DemoHouseholdStore.SAM
            }
        }
    }

    @Test
    fun aDeletedChoreLeavesJustThePage() = appTest {
        val chore = nest.tasks.value.first { !it.completed }
        onNodeWithTag("navigation_plan").performClick()
        awaitLoadedDestination("tasks_content")
        onNodeWithTag("tasks_content").performScrollToNode(hasTestTag("task_${chore.id}"))
        onNodeWithTag("task_${chore.id}").performClick()
        awaitTag("task_title")
        app.restart(test = this) {
            nest.tasks.value = nest.tasks.value.filterNot { it.id == chore.id }
        }
        awaitLoadedDestination("tasks_content")
        onNodeWithTag("task_title").assertDoesNotExist()
    }

    @Test
    fun anotherHouseholdStartsAfresh() = appTest {
        openMoney()
        startExpense(title = "Fish market")
        app.restart(test = this) { selected = flat.context.id }
        awaitLoadedDestination("home_content")
        onNodeWithTag("expense_title").assertDoesNotExist()
        openMoney()
        onNodeWithTag("expense_title").assertDoesNotExist()
        startExpense(title = "")
        onNodeWithText("Fish market").assertDoesNotExist()
    }

    @Test
    fun aTappedNotificationWinsOverThePlace() = appTest {
        openMoney()
        startExpense(title = "Fish market")
        try {
            app.restart(test = this) {
                PendingPush.open(householdId = nest.context.id, route = "tasks")
            }
            awaitLoadedDestination("tasks_content")
        } finally {
            PendingPush.clear()
        }
    }

    @Test
    fun onlyTheSamePersonComesBackToThePlace() =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            val sessions = SessionRecoveryFixtureViewModel()
            try {
                setContent { app.App { SessionApp(sessions = sessions) } }
                runOnIdle { sessions.state.value = signedIn(userId = "alex") }
                openMoney()
                startExpense(title = "Fish market")
                // The page waits while the session and the household are being read.
                app.restart(test = this) { sessions.state.value = SessionState() }
                waitForIdle()
                runOnIdle { sessions.state.value = signedIn(userId = "alex") }
                awaitTag("expense_title")
                onNodeWithTag("expense_title").assertTextContains("Fish market")

                app.restart(test = this) {
                    sessions.state.value = SessionState(stage = SessionStageUi.SIGNED_OUT)
                }
                waitForIdle()
                runOnIdle { sessions.state.value = signedIn(userId = "sam") }
                awaitLoadedDestination("home_content")
                openMoney()
                startExpense(title = "")
                onNodeWithText("Fish market").assertDoesNotExist()
            } finally {
                sessions.viewModelScope.cancel()
            }
        }

    /** The same nesting as LoomLauncher, over the demo household. */
    @Composable
    private fun SessionApp(sessions: SessionRecoveryFixtureViewModel) {
        LoomTheme(ThemeMode.LIGHT) {
            SessionScreen(
                viewModel = sessions,
                signedOutContent = { Text("Login") },
                authenticatedContent = { userId, _, _, _, _ ->
                    key(userId) { Portal() }
                },
            )
        }
    }

    @Composable
    private fun Portal() {
        DemoPortalHost(
            stores = listOf(nest, flat).associateBy { it.context.id },
            selectedId = selected,
            onSelect = { selected = it },
            onSignOut = {},
        )
    }

    private fun signedIn(userId: String): SessionState =
        SessionState(stage = SessionStageUi.READY, userId = userId, context = nest.context)

    @Test
    fun aWashLeadsBackToTheLaunderette() =
        gameTest(card = "open_sock_match", play = "sock_wash", board = "sock_board")

    @Test
    fun aRunLeadsBackToTheCat() =
        gameTest(card = "open_cat_runner", play = "cat_run", board = "cat_board")

    /** An update can take a game away while the app is closed on it. */
    @Test
    fun aRemovedGameLeadsBackToTheGames() = appTest {
        openGame(card = "open_cat_runner", play = "cat_run")
        app.rewriteSaved(
            test = this,
            old = "GamesDestination.CatRunner",
            new = "GamesDestination.WarOfTheSheds",
        )
        app.restart(test = this)
        awaitTag("games_content")
        onNodeWithTag("cat_run").assertDoesNotExist()
        onNodeWithContentDescription("Back").performClick()
        awaitLoadedDestination("house_content")
    }

    /** What was being played is gone, so the page before it is there instead of an empty one. */
    private fun gameTest(card: String, play: String, board: String) = appTest {
        openGame(card = card, play = play)
        onNodeWithTag(play).performClick()
        awaitTag(board)
        app.restart(test = this)
        awaitTag(play)
    }

    private fun ComposeUiTest.openGame(card: String, play: String) {
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_content").performScrollToNode(hasTestTag("open_games"))
        onNodeWithTag("open_games").performClick()
        awaitTag("games_content")
        onNodeWithTag("games_content").performScrollToNode(hasTestTag(card))
        onNodeWithTag(card).performClick()
        awaitTag(play)
    }

    private fun appTest(test: ComposeUiTest.() -> Unit) =
        runSkikoComposeUiTest(size = Size(440f, 900f)) {
            setContent { app.App { LoomTheme(ThemeMode.LIGHT) { Portal() } } }
            awaitLoadedDestination("home_content")
            test()
        }

    private fun tileTest(tile: String, test: ComposeUiTest.() -> Unit) = appTest {
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_content").performScrollToNode(hasTestTag("house_$tile"))
        onNodeWithTag("house_$tile").performClick()
        awaitLoadedDestination("${tile}_content")
        test()
    }

    private fun ComposeUiTest.keeps(field: String, text: String) {
        awaitTag(field)
        onNodeWithTag(field).performTextReplacement(text)
        app.restart(test = this)
        awaitTag(field)
        onNodeWithTag(field).assertTextContains(text)
    }

    /** The phone keeps the form as it is, and the save that was tapped still finishes. */
    private fun ComposeUiTest.savesInTheBackground(button: String) {
        waitForIdle()
        app.background(test = this)
        onNodeWithTag(button).performClick()
        waitForIdle()
        app.restart(test = this)
    }

    private fun ComposeUiTest.openMoney() {
        awaitTag("navigation_money")
        onNodeWithTag("navigation_money").performClick()
        awaitLoadedDestination("expenses_content")
    }

    private fun ComposeUiTest.startExpense(title: String, button: String = "add_expense") {
        onNodeWithTag(button).performClick()
        awaitTag("expense_title")
        if (title.isEmpty()) return
        onNodeWithTag("expense_title").performTextInput(title)
        onNodeWithTag("expense_amount").performScrollTo().performTextInput("12.50")
    }

    private fun ComposeUiTest.awaitTag(tag: String) {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
    }

    private companion object {
        const val ALREADY_SAVED =
            "This was already saved before Loom closed. Check it, as later changes may be missing."
        const val CHANGED = "This changed while you were away. Check it before you save."
    }
}
