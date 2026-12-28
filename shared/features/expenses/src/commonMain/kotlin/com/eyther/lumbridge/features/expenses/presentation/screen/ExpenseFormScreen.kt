package com.eyther.lumbridge.features.expenses.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.eyther.lumbridge.core.presentation.components.DraftNotice
import com.eyther.lumbridge.core.presentation.components.ErrorNotice
import com.eyther.lumbridge.core.presentation.components.GroupedSurface
import com.eyther.lumbridge.core.presentation.components.LoadingForm
import com.eyther.lumbridge.core.presentation.components.LoadingRow
import com.eyther.lumbridge.core.presentation.components.LoomButton
import com.eyther.lumbridge.core.presentation.components.LoomDivider
import com.eyther.lumbridge.core.presentation.components.LoomSecondaryButton
import com.eyther.lumbridge.core.presentation.components.NavigationRow
import com.eyther.lumbridge.core.presentation.components.ToneNotice
import com.eyther.lumbridge.core.presentation.components.icon.Glyph
import com.eyther.lumbridge.core.presentation.components.menu.ChoiceRow
import com.eyther.lumbridge.core.presentation.extensions.platformCollectAsStateOnStart
import com.eyther.lumbridge.core.presentation.resources.TextResource
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.core.presentation.theme.LoomTone
import com.eyther.lumbridge.features.expenses.domain.errors.ReceiptError
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseAccountDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseCategoryDomain
import com.eyther.lumbridge.features.expenses.domain.model.ExpenseSplitSelectionDomain
import com.eyther.lumbridge.features.expenses.generated.resources.Res
import com.eyther.lumbridge.features.expenses.generated.resources.balance_retry
import com.eyther.lumbridge.features.expenses.generated.resources.form_bill
import com.eyther.lumbridge.features.expenses.generated.resources.form_bill_description
import com.eyther.lumbridge.features.expenses.generated.resources.form_repeat
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_keep_expense
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_not_kept
import com.eyther.lumbridge.features.expenses.generated.resources.receipt_pending
import com.eyther.lumbridge.features.expenses.generated.resources.repeat_monthly
import com.eyther.lumbridge.features.expenses.generated.resources.repeat_never
import com.eyther.lumbridge.features.expenses.presentation.components.ConversionUi
import com.eyther.lumbridge.features.expenses.presentation.components.DayRow
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseAccountPickerRow
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseCaptureFields
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseCategoryPicker
import com.eyther.lumbridge.features.expenses.presentation.components.ExpenseSplitSection
import com.eyther.lumbridge.features.expenses.presentation.components.guestQualifier
import com.eyther.lumbridge.features.expenses.presentation.components.receipt.ExpenseReceiptSection
import com.eyther.lumbridge.features.expenses.presentation.components.receipt.ReceiptPhotoButton
import com.eyther.lumbridge.features.expenses.presentation.components.receipt.ReceiptReading
import com.eyther.lumbridge.features.expenses.presentation.components.receipt.ReceiptScanRows
import com.eyther.lumbridge.features.expenses.presentation.components.receipt.rememberReceiptPickers
import com.eyther.lumbridge.features.expenses.presentation.mapper.paidText
import com.eyther.lumbridge.features.expenses.presentation.mapper.saveText
import com.eyther.lumbridge.features.expenses.presentation.mapper.toTone
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptPhotoUi
import com.eyther.lumbridge.features.expenses.presentation.model.ReceiptScanUi
import com.eyther.lumbridge.features.expenses.presentation.viewmodel.contracts.ExpenseFormScreenViewModelContract
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.household.presentation.components.MemberPickerRow
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@Composable
fun ExpenseFormScreen(
    viewModel: ExpenseFormScreenViewModelContract,
    onSaved: (amount: String?, ticked: Int) -> Unit,
    onAlreadySaved: (accountId: String, expenseId: String, photoMayBeMissing: Boolean) -> Unit,
    onEditSplit: (amountMinor: Long) -> Unit,
    onChooseDate: () -> Unit,
    onViewBoughtItems: () -> Unit,
    onViewReceipt: () -> Unit = {},
    onViewBill: (billId: String) -> Unit = {},
) {
    val state by viewModel.state.platformCollectAsStateOnStart()
    val pickers = rememberReceiptPickers(
        onPicked = viewModel::onReceiptPicked,
        onError = viewModel::onReceiptPickFailed,
        onOpened = viewModel::onReceiptPickerOpened,
        onCancelled = viewModel::onReceiptPickerCancelled,
    )
    LaunchedEffect(state.redirectTo) {
        when (val redirect = state.redirectTo) {
            is ExpenseFormScreenViewModelContract.RedirectTo.Saved -> {
                viewModel.onNavigationHandled()
                onSaved(redirect.amount, redirect.ticked)
            }
            is ExpenseFormScreenViewModelContract.RedirectTo.TakeReceiptPhoto -> {
                viewModel.onNavigationHandled()
                if (pickers.camera.supported) pickers.camera.launch() else pickers.gallery()
            }
            is ExpenseFormScreenViewModelContract.RedirectTo.AlreadySaved -> {
                viewModel.onNavigationHandled()
                onAlreadySaved(
                    redirect.accountId,
                    redirect.expenseId,
                    redirect.photoMayBeMissing,
                )
            }
            is ExpenseFormScreenViewModelContract.RedirectTo.EditSplit -> {
                viewModel.onNavigationHandled()
                onEditSplit(redirect.amountMinor)
            }
            null -> Unit
        }
    }
    InnerExpenseFormScreen(
        account = state.account,
        members = state.members,
        title = state.title,
        amount = state.amount,
        paidBy = state.paidBy,
        occurredOn = state.occurredOn,
        today = state.today,
        userId = state.userId,
        saveAmount = state.saveAmount,
        category = state.category,
        repeats = state.repeats,
        amountCurrency = if (state.account != null) state.amountCurrency else null,
        canChooseCurrency = state.canChooseCurrency,
        onCurrency = viewModel::onEntryCurrencyChanged,
        onRate = viewModel::onRateChanged,
        conversion = state.entryCurrency?.let { from ->
            ConversionUi(
                from = from,
                to = state.currency,
                converted = state.convertedAmount,
                rate = state.rate,
                custom = state.rateIsCustom,
                loading = state.rateLoading,
                error = state.rateError,
            )
        },
        canRepeat = state.canRepeat,
        repeatNote = state.repeatNote,
        billId = state.billId,
        onBill = onViewBill,
        accounts = state.accounts,
        canChooseAccount = state.canChooseAccount,
        onAccount = viewModel::onAccountChanged,
        split = state.split,
        equalShare = state.equalShare,
        onSplitParticipant = viewModel::onSplitParticipantToggled,
        readyForInput = state.readyForInput,
        loading = state.loading,
        busy = state.busy,
        canSave = state.canSave && !pickers.reading,
        error = state.error,
        notice = state.notice,
        onTitle = viewModel::onTitleChanged,
        onAmount = viewModel::onAmountChanged,
        onPayer = viewModel::onPayerChanged,
        onCategory = viewModel::onCategoryChanged,
        onRepeats = viewModel::onRepeatsChanged,
        onSplit = viewModel::onEditSplit,
        onDay = viewModel::onDateChanged,
        onPickDay = onChooseDate,
        onSave = viewModel::onSave,
        onDismiss = viewModel::onDismissError,
        onRetry = viewModel::onRetry,
        editing = state.editing,
        scan = state.scan,
        scanNotice = state.scanNotice,
        readingReceipt = state.readingReceipt,
        onReadingCancelled = viewModel::onReadingCancelled,
        onReadingRetried = viewModel::onReadingRetried,
        onViewBoughtItems = onViewBoughtItems,
        onKeepsPhoto = viewModel::onKeepsPhotoChanged,
        receiptPhoto = state.receiptPhotoUi,
        receiptAttached = state.receipt?.objectPath != null,
        receiptLoading = state.receiptLoading,
        receiptPreparing = state.receiptPreparing || pickers.reading,
        receiptReady = state.receiptReady,
        receiptPending = state.receiptPending,
        photoNotKept = state.photoNotKept,
        receiptError = state.receiptError,
        cameraSupported = pickers.camera.supported,
        onReceiptGallery = pickers.gallery,
        onReceiptCamera = pickers.camera.launch,
        onReceiptView = onViewReceipt,
        onReceiptDiscard = viewModel::onReceiptDiscarded,
        onReceiptRetry = viewModel::onReceiptRetry,
        onKeepExpense = viewModel::onKeepExpense,
        onInvalidPhoto = { viewModel.onReceiptPickFailed(ReceiptError.InvalidPhoto()) },
    )
}

@Composable
private fun InnerExpenseFormScreen(
    account: ExpenseAccountDomain?,
    members: List<MemberDomain>,
    title: String,
    amount: String,
    paidBy: String,
    occurredOn: LocalDate?,
    today: LocalDate?,
    userId: String,
    saveAmount: String?,
    category: ExpenseCategoryDomain,
    repeats: Boolean,
    amountCurrency: String?,
    canChooseCurrency: Boolean,
    onCurrency: (currency: String) -> Unit,
    onRate: (rate: String) -> Unit,
    conversion: ConversionUi?,
    canRepeat: Boolean,
    repeatNote: TextResource?,
    billId: String?,
    onBill: (billId: String) -> Unit,
    accounts: List<ExpenseAccountDomain>,
    canChooseAccount: Boolean,
    onAccount: (accountId: String) -> Unit,
    split: ExpenseSplitSelectionDomain,
    equalShare: String?,
    onSplitParticipant: (memberId: String) -> Unit,
    readyForInput: Boolean,
    loading: Boolean,
    busy: Boolean,
    canSave: Boolean,
    error: TextResource?,
    notice: TextResource?,
    onTitle: (title: String) -> Unit,
    onAmount: (amount: String) -> Unit,
    onPayer: (memberId: String) -> Unit,
    onCategory: (category: ExpenseCategoryDomain) -> Unit,
    onRepeats: (enabled: Boolean) -> Unit,
    onSplit: () -> Unit,
    onDay: (day: LocalDate) -> Unit,
    onPickDay: () -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    editing: Boolean,
    scan: ReceiptScanUi?,
    scanNotice: TextResource?,
    readingReceipt: Boolean,
    onReadingCancelled: () -> Unit,
    onReadingRetried: () -> Unit,
    onViewBoughtItems: () -> Unit,
    onKeepsPhoto: (keeps: Boolean) -> Unit,
    receiptPhoto: ReceiptPhotoUi?,
    receiptAttached: Boolean,
    receiptLoading: Boolean,
    receiptPreparing: Boolean,
    receiptReady: Boolean,
    receiptPending: Boolean,
    photoNotKept: Boolean,
    receiptError: TextResource?,
    cameraSupported: Boolean,
    onReceiptGallery: () -> Unit,
    onReceiptCamera: () -> Unit,
    onReceiptView: () -> Unit,
    onReceiptDiscard: () -> Unit,
    onReceiptRetry: () -> Unit,
    onKeepExpense: () -> Unit,
    onInvalidPhoto: () -> Unit,
) {
    if (readingReceipt) {
        ReceiptReading(
            photo = receiptPhoto,
            onInvalidPhoto = onInvalidPhoto,
            onCancel = onReadingCancelled,
        )
        return
    }
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(LoomSpacing.content),
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.content),
        ) {
            when {
                readyForInput -> {
                    ExpenseCaptureFields(
                        tone = category.toTone(),
                        amount = amount,
                        title = title,
                        currency = amountCurrency ?: account?.currency,
                        enabled = !busy && !receiptPending,
                        onAmount = onAmount,
                        onTitle = onTitle,
                        onCurrency = if (canChooseCurrency && account != null) onCurrency else null,
                        conversion = conversion,
                        onChangeRate = onRate,
                        corner = if (editing) {
                            null
                        } else {
                            {
                                ReceiptPhotoButton(
                                    photo = receiptPhoto,
                                    enabled = !busy && !receiptPending && !receiptPreparing,
                                    cameraSupported = cameraSupported,
                                    onCamera = onReceiptCamera,
                                    onGallery = onReceiptGallery,
                                    onDiscard = onReceiptDiscard,
                                    onInvalidPhoto = onInvalidPhoto,
                                )
                            }
                        },
                    )
                    scanNotice?.let { notice ->
                        ToneNotice(
                            tone = LoomTone.BUTTER,
                            glyph = Glyph.BULB,
                            text = notice.getString(),
                        )
                    }
                    ExpenseCategoryPicker(
                        selected = category,
                        enabled = !busy && !receiptPending,
                        onSelect = onCategory,
                    )
                }
                loading -> LoadingForm()
            }
            notice?.let { DraftNotice(message = it) }
            error?.let { message ->
                ErrorNotice(message = message, onDismiss = if (account == null) null else onDismiss)
                if (account == null)
                    LoomSecondaryButton(
                        modifier = Modifier,
                        text = stringResource(Res.string.balance_retry),
                        onClick = onRetry,
                    )
            }
            if (loading && account == null && readyForInput) LoadingRow()
            if (account != null) {
                if (scan != null)
                    ReceiptScanRows(
                        scan = scan,
                        enabled = !busy && !receiptPending,
                        onViewItems = onViewBoughtItems,
                        onRetryLists = onReadingRetried,
                        onKeepsPhoto = onKeepsPhoto,
                    )
                GroupedSurface {
                    MemberPickerRow(
                        modifier = Modifier.testTag("expense_payer"),
                        label = null,
                        title = paidText(
                            name = members.firstOrNull { it.id == paidBy }?.name,
                            isYou = paidBy == userId,
                        ),
                        members = members,
                        qualifier = guestQualifier(),
                        selectedId = paidBy,
                        currentUserId = userId,
                        onSelected = onPayer,
                        enabled = !busy && !receiptPending,
                    )
                    LoomDivider()
                    ExpenseSplitSection(
                        members = members,
                        split = split,
                        share = equalShare,
                        enabled = !busy && !receiptPending,
                        onToggle = onSplitParticipant,
                        onChange = onSplit,
                    )
                    LoomDivider()
                    ExpenseAccountPickerRow(
                        account = account,
                        accounts = accounts,
                        canChoose = canChooseAccount,
                        onSelected = onAccount,
                    )
                }
                if (photoNotKept)
                    DraftNotice(message = TextResource.Resource(Res.string.receipt_not_kept))
                val dayAndRepeat: @Composable ColumnScope.() -> Unit = {
                    DayAndRepeatRows(
                        occurredOn = occurredOn,
                        today = today,
                        repeats = repeats,
                        repeatNote = repeatNote,
                        canRepeat = canRepeat,
                        billId = billId,
                        enabled = !busy && !receiptPending,
                        onDay = onDay,
                        onPickDay = onPickDay,
                        onRepeats = onRepeats,
                        onBill = onBill,
                    )
                }
                if (editing) {
                    ExpenseReceiptSection(
                        photo = receiptPhoto,
                        attached = receiptAttached,
                        loading = receiptLoading,
                        preparing = receiptPreparing,
                        busy = busy || receiptPending || receiptPreparing,
                        canManage = receiptReady,
                        canReplace = true,
                        cameraSupported = cameraSupported,
                        showDraftActions = false,
                        error = receiptError,
                        onGallery = onReceiptGallery,
                        onCamera = onReceiptCamera,
                        onView = onReceiptView,
                        onDiscard = onReceiptDiscard,
                        onSave = onSave,
                        onRetry = onReceiptRetry,
                        onInvalidPhoto = onInvalidPhoto,
                        header = dayAndRepeat,
                    )
                } else {
                    GroupedSurface(content = dayAndRepeat)
                    receiptError?.let { ErrorNotice(message = it) }
                }
                if (receiptPending && !busy) {
                    Text(
                        stringResource(Res.string.receipt_pending),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    LoomSecondaryButton(
                        modifier = Modifier.testTag("keep_expense"),
                        text = stringResource(Res.string.receipt_keep_expense),
                        onClick = onKeepExpense,
                    )
                }
            }
        }
        LoomButton(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_expense")
                .padding(horizontal = LoomSpacing.content, vertical = LoomSpacing.medium),
            text = saveText(amount = saveAmount),
            onClick = onSave,
            enabled = canSave,
            loading = busy,
        )
    }
}

/** When it was, whether it repeats and its regular bill, if it has one. */
@Composable
private fun DayAndRepeatRows(
    occurredOn: LocalDate?,
    today: LocalDate?,
    repeats: Boolean,
    repeatNote: TextResource?,
    canRepeat: Boolean,
    billId: String?,
    enabled: Boolean,
    onDay: (day: LocalDate) -> Unit,
    onPickDay: () -> Unit,
    onRepeats: (enabled: Boolean) -> Unit,
    onBill: (billId: String) -> Unit,
) {
    DayRow(
        tag = "expense_date",
        date = occurredOn,
        today = today,
        enabled = enabled,
        onDay = onDay,
        onPickDay = onPickDay,
    )
    LoomDivider()
    RepeatRow(
        repeats = repeats,
        note = repeatNote,
        enabled = canRepeat,
        onRepeats = onRepeats,
    )
    if (billId != null) {
        LoomDivider()
        NavigationRow(
            modifier = Modifier.testTag("expense_bill"),
            title = stringResource(Res.string.form_bill),
            description = stringResource(Res.string.form_bill_description),
            glyph = Glyph.CALENDAR,
            enabled = enabled,
            onClick = { onBill(billId) },
        )
    }
}

/** @param note What saving it like this does. */
@Composable
private fun RepeatRow(
    repeats: Boolean,
    note: TextResource?,
    enabled: Boolean,
    onRepeats: (enabled: Boolean) -> Unit,
) {
    ChoiceRow(
        title = stringResource(Res.string.form_repeat),
        tag = "expense_recurring",
        choices = listOf(false, true),
        selected = repeats,
        label = { monthly ->
            stringResource(if (monthly) Res.string.repeat_monthly else Res.string.repeat_never)
        },
        description = note?.getString(),
        glyph = Glyph.REPEAT,
        enabled = enabled,
        onSelected = onRepeats,
    )
}
