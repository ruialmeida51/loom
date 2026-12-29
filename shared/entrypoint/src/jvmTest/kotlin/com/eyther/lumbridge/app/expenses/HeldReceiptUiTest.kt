package com.eyther.lumbridge.app.expenses

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runComposeUiTest
import com.eyther.lumbridge.app.expenses.data.ExpenseFormFixtureViewModel
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.presentation.mapper.toTextResource
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ReceiptPhotoDomain
import com.eyther.lumbridge.features.expenses.presentation.screen.ExpenseFormScreen
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import kotlinx.io.bytestring.ByteString

@OptIn(ExperimentalTestApi::class)
class HeldReceiptUiTest {
    @Test
    fun aReceiptThatDidNotLoadCanBeTriedAgainUnderAChosenPhoto() = runComposeUiTest {
        val viewModel = ExpenseFormFixtureViewModel(
            initial = ExpenseFormState(
                userId = "you",
                today = LocalDate(2030, 1, 1),
                editing = true,
                loading = false,
                account = ExpenseAccountDomain(
                    id = "home",
                    name = "Everyday",
                    currency = "EUR",
                    memberIds = setOf("you"),
                ),
                receiptPhoto = ReceiptPhotoDomain(data = ByteString(1, 2, 3)),
                receiptReady = false,
                receiptError = CommonError.NoConnection().toTextResource(),
            ),
        )
        setContent {
            LoomTheme(mode = ThemeMode.LIGHT) {
                ExpenseFormScreen(
                    viewModel = viewModel,
                    onSaved = { _, _ -> },
                    onAlreadySaved = { _, _, _ -> },
                    onEditSplit = {},
                    onChooseDate = {},
                    onViewBoughtItems = {},
                )
            }
        }
        onNodeWithText("Try again").performScrollTo().performClick()
        assertEquals(1, viewModel.retries)

        // With the receipt there, it is Save that sends the photo again.
        viewModel.state.value = viewModel.state.value.copy(receiptReady = true)
        onNodeWithText("Try again").assertDoesNotExist()
    }
}
