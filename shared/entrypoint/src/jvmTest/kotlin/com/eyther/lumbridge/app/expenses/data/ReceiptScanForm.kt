package com.eyther.lumbridge.app.expenses.data

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.eyther.lumbridge.app.demo.data.loadDemoReceiptBytes
import com.eyther.lumbridge.app.navigation.bottomsheet.RegisterExpenseFormBottomSheets
import com.eyther.lumbridge.app.navigation.components.FlowScaffold
import com.eyther.lumbridge.app.navigation.model.sheet.ExpenseFormSheets
import com.eyther.lumbridge.core.presentation.components.bottomsheet.BottomSheetLayout
import com.eyther.lumbridge.core.presentation.components.bottomsheet.rememberBottomSheetController
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.domain.model.ReceiptPhotoDomain
import com.eyther.lumbridge.features.expenses.presentation.mapper.toExpensesTextResource
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptScanUi
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseFormScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormState
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.receipts.domain.errors.ReceiptReadingError
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.io.bytestring.ByteString

private val receiptPhoto = ReceiptPhotoDomain(
    data = ByteString(runBlocking { loadDemoReceiptBytes() }),
)

/** The expense form with its sheets, over a view model that only shows what it is given. */
@Composable
internal fun ReceiptScanForm(
    viewModel: ExpenseFormFixtureViewModel,
    mode: ThemeMode = ThemeMode.LIGHT,
) {
    LoomTheme(mode = mode) {
        Surface(color = MaterialTheme.colorScheme.background) {
            val controller = rememberBottomSheetController()
            RegisterExpenseFormBottomSheets(controller = controller, viewModel = viewModel)
            BottomSheetLayout(controller = controller, onDismissed = {}) {
                FlowScaffold(title = "Add expense", onBack = {}) {
                    ExpenseFormScreen(
                        viewModel = viewModel,
                        onSaved = { _, _ -> },
                        onAlreadySaved = { _, _, _ -> },
                        onEditSplit = {},
                        onChooseDate = {},
                        onViewBoughtItems = {
                            controller.showBottomSheet(ExpenseFormSheets.BoughtItems)
                        },
                    )
                }
            }
        }
    }
}

/** A new expense after a photo of the market's receipt, or while it is being read. */
internal fun scannedReceipt(reading: Boolean = false, total: String = "23.47"): ExpenseFormState =
    ExpenseFormState(
        userId = "you",
        today = LocalDate(2030, 1, 2),
        occurredOn = LocalDate(2030, 1, 1),
        loading = false,
        account = ExpenseAccountDomain(
            id = "home",
            name = "Everyday",
            currency = "EUR",
            memberIds = setOf("you", "alex"),
        ),
        members = listOf(
            MemberDomain(id = "you", name = "You", role = "owner"),
            MemberDomain(id = "alex", name = "Alex", role = "member"),
        ),
        paidBy = "you",
        split = ExpenseSplitSelectionDomain.equal(memberIds = setOf("you", "alex")),
        title = "Mercado da Vila",
        amount = total,
        category = ExpenseCategoryDomain.GROCERIES,
        receiptPhoto = receiptPhoto,
        receiptReady = true,
        receiptPreparing = reading,
        scan = ReceiptScanUi(
            notice = ReceiptReadingError.UnreadablePhoto().toExpensesTextResource(),
            items = listOf(
                bought(name = "Abacates", printed = "ABACATE HASS KG"),
                bought(name = "Cherry tomatoes", printed = "TOM CHERRY 250G"),
                bought(name = "Pão de mistura", printed = "PAO MISTURA"),
                bought(name = "Eggs", printed = "OVOS SOLO M 12"),
                bought(name = "Leite", printed = "CHOC LEITE AVELA", sure = false),
            ),
            tickedIds = setOf("Abacates", "Cherry tomatoes", "Pão de mistura", "Eggs"),
        ),
    )

private fun bought(name: String, printed: String, sure: Boolean = true): BoughtItemDomain =
    BoughtItemDomain(
        item = ShoppingItemDomain(
            id = name,
            name = name,
            quantity = "",
            category = "Other",
            checked = false,
            listId = "groceries",
        ),
        listName = "Groceries",
        printed = printed,
        sure = sure,
    )
