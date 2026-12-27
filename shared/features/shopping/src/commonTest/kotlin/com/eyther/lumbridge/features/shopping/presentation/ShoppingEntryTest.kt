package com.eyther.lumbridge.features.shopping.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.core.presentation.components.snackbar.DEFAULT_ACTION_ALERT_DURATION
import com.eyther.lumbridge.features.analytics.domain.usecase.TrackAnalyticsEventUseCase
import com.eyther.lumbridge.features.shopping.data.fixtures.ShoppingAnalyticsFixtureDataSource
import com.eyther.lumbridge.features.shopping.data.fixtures.ShoppingEntryFixtureDataSource
import com.eyther.lumbridge.features.shopping.data.fixtures.ShoppingListOrderFixtureDataSource
import com.eyther.lumbridge.features.shopping.data.fixtures.ShoppingSelectionFixtureDataSource
import com.eyther.lumbridge.features.shopping.domain.datasource.ShoppingListOrderDataSource
import com.eyther.lumbridge.features.shopping.domain.errors.ShoppingError
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListIconDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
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
import com.eyther.lumbridge.features.shopping.presentation.viewmodel.ShoppingScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingEntryTest {
    @Test
    fun failedSubmissionKeepsItsRowAndRetryKeyWhileTheNextDraftStaysAvailable() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onInlineNameChanged("Milk")
            viewModel.onAddInlineItem()
            runCurrent()
            assertTrue(viewModel.state.value.addingInline)
            source.responses.send(AppResult.Failure(CommonError.NoConnection()))
            runCurrent()
            assertEquals("", viewModel.state.value.inlineName)
            val failed = viewModel.state.value.pendingEntries.single()
            assertEquals("Milk", failed.item.name)
            assertNotNull(failed.error)
            viewModel.onInlineNameChanged("Bread draft")
            runCurrent()
            viewModel.onRetryEntry(id = failed.item.id)
            runCurrent()
            assertEquals(source.requests[0].single().id, source.requests[1].single().id)
            source.responses.send(
                AppResult.Success(source.requests.last().map { it.copy(version = 1) }),
            )
            runCurrent()
            assertEquals("Bread draft", viewModel.state.value.inlineName)
            assertFalse(viewModel.state.value.addingInline)
            assertEquals(1, viewModel.state.value.snapshot.items.size)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun theNextTypedItemSurvivesAnInFlightSaveAndGetsANewRequestId() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onInlineNameChanged("Milk")
            viewModel.onAddInlineItem()
            runCurrent()
            viewModel.onInlineNameChanged("Bread")
            viewModel.onAddInlineItem()
            runCurrent()
            assertEquals(1, source.requests.size, "Enter cannot duplicate an in-flight write")
            source.responses.send(
                AppResult.Success(source.requests.first().map { it.copy(version = 1) }),
            )
            runCurrent()
            assertEquals("", viewModel.state.value.inlineName)
            assertEquals(2, source.requests.size, "The second Enter is queued, not dropped")
            assertEquals("Bread", source.requests.last().single().name)
            assertNotEquals(source.requests[0].single().id, source.requests[1].single().id)
            source.responses.send(
                AppResult.Success(source.requests.last().map { it.copy(version = 1) }),
            )
            runCurrent()
            assertEquals("", viewModel.state.value.inlineName)
            assertEquals(2, viewModel.state.value.snapshot.items.size)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun movingAListKeepsTheOneBeingShown() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = ShoppingEntryFixtureDataSource())
            store.put("tested", viewModel)
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val ids = viewModel.state.value.activeLists.map { it.id }
            val shown = viewModel.state.value.selectedListId

            viewModel.onReorderLists(ids.reversed())
            runCurrent()

            val state = viewModel.state.value
            assertEquals(ids.reversed(), state.activeLists.map { it.id })
            assertEquals(ids.reversed(), state.managedLists.map { it.list.id })
            assertEquals(shown, state.selectedListId)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun selectingAListSurvivesRecreatingTheHouseholdViewModel() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val selection = ShoppingSelectionFixtureDataSource()
        val store = ViewModelStore()
        try {
            val first =
                createViewModel(source = source, selection = selection).also {
                    store.put("first", it)
                }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                first.state.collect()
            }
            runCurrent()
            first.onListSelected("holiday")
            runCurrent()
            val restored =
                createViewModel(source = source, selection = selection).also {
                    store.put("restored", it)
                }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                restored.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            assertEquals("holiday", restored.state.value.selectedListId)
            restored.onInlineNameChanged("Sun cream")
            restored.onAddInlineItem()
            runCurrent()
            assertEquals("holiday", source.requests.single().single().listId)
            source.responses.send(
                AppResult.Success(source.requests.single().map { it.copy(version = 1) }),
            )
            runCurrent()
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aLateSnapshotCannotEraseAnAcknowledgedItemButANewerServerVersionWins() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val original = (source.snapshot.value as AppResult.Success).value
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onInlineNameChanged("Milk")
            viewModel.onAddInlineItem()
            runCurrent()
            val saved = source.requests.single().single().copy(version = 1, position = 10)
            source.responses.send(AppResult.Success(listOf(saved)))
            runCurrent()
            source.snapshot.value =
                AppResult.Success(
                    original.copy(
                        lists =
                            original.lists.map {
                                it.copy(version = 2)
                            },
                    ),
                )
            runCurrent()
            assertEquals(listOf(saved), viewModel.state.value.uncheckedItems)
            val remote = saved.copy(name = "Oat milk", version = 2)
            source.snapshot.value = AppResult.Success(original.copy(items = listOf(remote)))
            runCurrent()
            assertEquals(listOf(remote), viewModel.state.value.uncheckedItems)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun checkingTwoItemsDoesNotDropTheSecondTapAndFailureRollsBackOnlyItsOwnRow() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource().apply { deferItemWrites = true }
        val original = (source.snapshot.value as AppResult.Success).value
        val first =
            ShoppingItemDomain(
                "first",
                "Milk",
                "",
                "Other",
                false,
                "groceries",
                version = 1,
                position = 1,
            )
        val second = first.copy(id = "second", name = "Bread", position = 2)
        source.snapshot.value = AppResult.Success(original.copy(items = listOf(first, second)))
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onToggleItem(first)
            viewModel.onToggleItem(second)
            runCurrent()
            assertEquals(setOf(first.id, second.id), source.itemWrites.keys)
            assertFalse(viewModel.state.value.busy)
            assertTrue(viewModel.state.value.snapshot.items.all { it.checked })
            source.itemWrites
                .getValue(second.id)
                .complete(AppResult.Success(second.copy(checked = true, version = 2)))
            source.itemWrites
                .getValue(first.id)
                .complete(AppResult.Failure(CommonError.NoConnection()))
            runCurrent()
            assertFalse(viewModel.state.value.snapshot.items.first { it.id == first.id }.checked)
            assertTrue(viewModel.state.value.snapshot.items.first { it.id == second.id }.checked)
            assertTrue(viewModel.state.value.savingItemIds.isEmpty())
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun deletingTheFinalListLeavesAnExplicitCreateListState() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            for (list in viewModel.state.value.activeLists.toList()) {
                viewModel.onDeleteListRequested(list = list)
                viewModel.onConfirmDeleteList()
                runCurrent()
            }
            assertTrue(viewModel.state.value.activeLists.isEmpty())
            assertEquals(null, viewModel.state.value.selectedList)
            assertFalse(viewModel.state.value.showLists)
            assertFalse(viewModel.state.value.canAddInline)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun refreshKeepsDraftAndSelectionWhenTheNetworkFails() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val original = (source.snapshot.value as AppResult.Success).value
        source.snapshot.value =
            AppResult.Success(
                original.copy(
                    items =
                        listOf(
                            ShoppingItemDomain(
                                id = "done",
                                name = "Milk",
                                quantity = "",
                                category = "Other",
                                listId = "groceries",
                                checked = true,
                                version = 1,
                            ),
                        ),
                ),
            )
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onInlineNameChanged("Bread draft")
            viewModel.onClearBasketRequested()
            runCurrent()
            viewModel.onRetry()
            assertTrue(viewModel.state.value.refreshing)
            source.snapshot.value = AppResult.Failure(CommonError.NoConnection())
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            assertFalse(viewModel.state.value.refreshing)
            assertNotNull(viewModel.state.value.loadError)
            assertEquals("Bread draft", viewModel.state.value.inlineName)
            assertEquals(listOf("done"), viewModel.state.value.basketToClear.map { it.id })
            assertEquals(1, viewModel.state.value.completedItems.size)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun clearingTheBasketNeedsConfirmationAndAFailureKeepsEverything() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val original = (source.snapshot.value as AppResult.Success).value
        source.snapshot.value =
            AppResult.Success(
                original.copy(
                    items =
                        listOf(
                            ShoppingItemDomain(
                                id = "milk",
                                name = "Milk",
                                quantity = "",
                                category = "Other",
                                listId = "groceries",
                                checked = true,
                                version = 1,
                            ),
                            ShoppingItemDomain(
                                id = "bread",
                                name = "Bread",
                                quantity = "",
                                category = "Other",
                                listId = "groceries",
                                checked = true,
                                version = 1,
                            ),
                            ShoppingItemDomain(
                                id = "apples",
                                name = "Apples",
                                quantity = "",
                                category = "Other",
                                listId = "groceries",
                                checked = false,
                                version = 1,
                            ),
                        ),
                ),
            )
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onClearBasketRequested()
            assertNotNull(viewModel.state.value.clearBasketConfirmation)
            viewModel.onClearBasketCancelled()
            assertNull(viewModel.state.value.clearBasketConfirmation)
            assertTrue(source.removals.isEmpty())
            source.removalError = ShoppingError.ItemChanged()
            viewModel.onClearBasketRequested()
            viewModel.onClearBasketConfirmed()
            runCurrent()
            assertNull(viewModel.state.value.clearBasketConfirmation)
            assertEquals(2, viewModel.state.value.completedItems.size)
            assertNotNull(viewModel.state.value.error)
            source.removalError = CommonError.NoConnection()
            viewModel.onClearBasketRequested()
            viewModel.onClearBasketConfirmed()
            runCurrent()
            assertNotNull(viewModel.state.value.clearBasketConfirmation, "Try again from here")
            assertNotNull(viewModel.state.value.clearBasketError)
            source.removalError = null
            viewModel.onClearBasketConfirmed()
            runCurrent()
            assertEquals(setOf("milk", "bread"), source.removals.last().map { it.id }.toSet())
            assertTrue(viewModel.state.value.completedItems.isEmpty())
            assertEquals("Apples", viewModel.state.value.uncheckedItems.single().name)
            assertNotNull(viewModel.state.value.successMessage)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun groceryRemovalRequiresConfirmationAndFailurePreservesTheOriginalVersionForRetry() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            val source = ShoppingEntryFixtureDataSource().also { it.deferItemWrites = true }
            val grocery =
                ShoppingItemDomain(
                    id = "milk",
                    name = "Milk",
                    quantity = "",
                    category = "Other",
                    listId = "groceries",
                    checked = false,
                    version = 4,
                )
            val original = (source.snapshot.value as AppResult.Success).value
            source.snapshot.value = AppResult.Success(original.copy(items = listOf(grocery)))
            val store = ViewModelStore()
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            try {
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.state.collect()
                }
                runCurrent()
                advanceTimeBy(300)
                runCurrent()
                viewModel.onRemoveItemConfirmed()
                runCurrent()
                assertTrue(source.itemWrites.isEmpty())
                viewModel.onRemoveItem(grocery)
                runCurrent()
                assertNotNull(viewModel.state.value.itemDeleteConfirmation)
                assertTrue(source.itemWrites.isEmpty())
                viewModel.onRemoveItemCancelled()
                assertEquals(null, viewModel.state.value.itemDeleteConfirmation)
                assertEquals(grocery, viewModel.state.value.items.single())
                viewModel.onRemoveItem(grocery)
                viewModel.onRemoveItemConfirmed()
                runCurrent()
                val first = source.itemWrites.getValue(grocery.id)
                viewModel.onRemoveItemConfirmed()
                viewModel.onRemoveItemCancelled()
                runCurrent()
                assertTrue(viewModel.state.value.deletingSingleItem)
                assertEquals(first, source.itemWrites.getValue(grocery.id))
                first.complete(AppResult.Failure(CommonError.NoConnection()))
                runCurrent()
                assertNotNull(viewModel.state.value.itemDeleteError)
                assertEquals(grocery, viewModel.state.value.items.single())
                viewModel.onRemoveItemConfirmed()
                runCurrent()
                source.itemWrites
                    .getValue(grocery.id)
                    .complete(AppResult.Success(grocery.copy(removed = true, version = 5)))
                runCurrent()
                assertEquals(null, viewModel.state.value.itemDeleteConfirmation)
                assertTrue(viewModel.state.value.items.isEmpty())
                assertNotNull(viewModel.state.value.undoMessage)
            } finally {
                store.clear()
                Dispatchers.resetMain()
            }
        }

    @Test
    fun removalFeedbackExpiresAndTheSameMessageCanBeShownAgain() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val initial = (source.snapshot.value as AppResult.Success).value
        val milk = feedbackItem(id = "Milk")
        val bread = feedbackItem(id = "Bread")
        source.snapshot.value = AppResult.Success(initial.copy(items = listOf(milk, bread)))
        val store = ViewModelStore()
        val model = createViewModel(source = source).also { store.put("shopping", it) }
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                model.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            model.onRemoveItem(milk)
            model.onRemoveItemConfirmed()
            runCurrent()
            val message = model.state.value.undoMessage
            assertNotNull(message)
            advanceTimeBy(DEFAULT_ACTION_ALERT_DURATION)
            runCurrent()
            assertNull(model.state.value.undoMessage)
            model.onUndo()
            runCurrent()
            assertTrue(model.state.value.snapshot.items.first { it.id == milk.id }.removed)
            model.onRemoveItem(bread)
            model.onRemoveItemConfirmed()
            runCurrent()
            assertEquals(message, model.state.value.undoMessage)
            advanceTimeBy(DEFAULT_ACTION_ALERT_DURATION - 1)
            runCurrent()
            assertNotNull(model.state.value.undoMessage)
            advanceTimeBy(1)
            runCurrent()
            assertNull(model.state.value.undoMessage)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun newerUndoSurvivesTheOldDeadlineAndRestoresOnlyItsOwnItem() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val initial = (source.snapshot.value as AppResult.Success).value
        val milk = feedbackItem(id = "Milk")
        val bread = feedbackItem(id = "Bread")
        source.snapshot.value = AppResult.Success(initial.copy(items = listOf(milk, bread)))
        val store = ViewModelStore()
        val model = createViewModel(source = source).also { store.put("shopping", it) }
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                model.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            model.onRemoveItem(milk)
            model.onRemoveItemConfirmed()
            runCurrent()
            advanceTimeBy(DEFAULT_ACTION_ALERT_DURATION / 2)
            model.onRemoveItem(bread)
            model.onRemoveItemConfirmed()
            runCurrent()
            advanceTimeBy(DEFAULT_ACTION_ALERT_DURATION / 2)
            runCurrent()
            assertNotNull(model.state.value.undoMessage)
            model.onUndo()
            runCurrent()
            assertFalse(model.state.value.snapshot.items.first { it.id == bread.id }.removed)
            assertTrue(model.state.value.snapshot.items.first { it.id == milk.id }.removed)
            assertNull(model.state.value.undoMessage)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun leavingWhileAnItemIsSavingCannotReviveItsOldUndo() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource().apply { deferItemWrites = true }
        val initial = (source.snapshot.value as AppResult.Success).value
        val milk = feedbackItem(id = "Milk")
        source.snapshot.value = AppResult.Success(initial.copy(items = listOf(milk)))
        val store = ViewModelStore()
        val model = createViewModel(source = source).also { store.put("shopping", it) }
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                model.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            model.onRemoveItem(milk)
            model.onRemoveItemConfirmed()
            runCurrent()
            model.onDismissUndo()
            source.itemWrites
                .getValue(milk.id)
                .complete(AppResult.Success(milk.copy(removed = true, version = 2)))
            runCurrent()
            assertNull(model.state.value.undoMessage)
            assertTrue(model.state.value.snapshot.items.single().removed)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun favouritesKeepCheckedAndRemovedItemsAndReuseThemWithoutAForm() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val initial = (source.snapshot.value as AppResult.Success).value
        val milk = feedbackItem(id = "Milk", checked = true, favorite = true)
        val bread = feedbackItem(id = "Bread", removed = true, favorite = true)
        val otherList = feedbackItem(id = "Trip snack", favorite = true).copy(listId = "holiday")
        source.snapshot.value =
            AppResult.Success(initial.copy(items = listOf(milk, bread, otherList)))
        val store = ViewModelStore()
        val model = createViewModel(source = source).also { store.put("shopping", it) }
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                model.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            assertEquals(listOf("Bread", "Milk"), model.state.value.favorites.map { it.item.name })
            model.onFavoritesVisibilityChanged(true)
            model.onReuseItem(bread)
            runCurrent()
            assertTrue(model.state.value.showFavorites)
            assertFalse(model.state.value.showAdd)
            assertEquals("Bread", model.state.value.uncheckedItems.single().name)
            assertTrue(model.state.value.favorites.first().alreadyOnList)
            model.onReuseItem(milk)
            runCurrent()
            assertEquals(
                setOf("Bread", "Milk"),
                model.state.value.uncheckedItems.map { it.name }.toSet(),
            )
            assertTrue(model.state.value.favorites.all { it.alreadyOnList })
            advanceTimeBy(DEFAULT_ACTION_ALERT_DURATION / 2)
            model.onReuseItem(milk)
            advanceTimeBy(DEFAULT_ACTION_ALERT_DURATION / 2)
            runCurrent()
            assertNull(
                model.state.value.undoMessage,
                "Already-present favourites must not create another write/Undo window",
            )
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun tappingARowRenamesInPlaceAndTheKeyboardArrowOpensALineDirectlyBelow() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = keepSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val apples = viewModel.state.value.uncheckedItems.first()
            viewModel.onStartEditing(apples)
            runCurrent()
            assertEquals("apples", viewModel.state.value.editingItemId)
            assertEquals("apples", viewModel.state.value.editingName)
            viewModel.onEditingNameChanged("Green apples")
            viewModel.onEditingNext()
            runCurrent()
            assertNull(viewModel.state.value.editingItemId)
            assertEquals(
                "Green apples",
                viewModel.state.value.snapshot.items.first { it.id == "apples" }.name,
            )
            assertNull(viewModel.state.value.undoMessage, "The rename itself is the feedback")
            assertEquals("apples", viewModel.state.value.draftAfterId)
            assertEquals(
                listOf("apples", "shopping_draft", "bread"),
                viewModel.state.value.uncheckedRows.map { it.key },
            )
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun draftLinesChainBelowTheirAnchorAndSaveInTypingOrder() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = keepSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onStartEditing(viewModel.state.value.uncheckedItems.first())
            viewModel.onEditingNext()
            viewModel.onDraftNameChanged("Avocados")
            viewModel.onSubmitDraft()
            viewModel.onDraftNameChanged("Bananas")
            viewModel.onSubmitDraft()
            runCurrent()
            val rows = viewModel.state.value.uncheckedRows.map { it.key }
            assertEquals("apples", rows.first())
            assertEquals("bread", rows.last())
            assertEquals("shopping_draft", rows[3], "The cursor stays on the newest line")
            assertEquals(1, source.requests.size, "Lines are sent one at a time, in order")
            assertEquals("apples", source.insertAnchors.single())
            val avocados = source.requests.single().single()
            source.responses.send(
                AppResult.Success(
                    listOf(
                        avocados.copy(version = 1, position = 2),
                        bread.copy(position = 3),
                    ),
                ),
            )
            runCurrent()
            assertEquals(avocados.id, source.insertAnchors.last(), "The next line follows it")
            val bananas = source.requests.last().single()
            assertEquals("Bananas", bananas.name)
            source.responses.send(
                AppResult.Success(
                    listOf(bananas.copy(version = 1, position = 3), bread.copy(position = 4)),
                ),
            )
            runCurrent()
            assertEquals(
                listOf("apples", "Avocados", "Bananas", "bread"),
                viewModel.state.value.uncheckedItems.map { it.name },
            )
            viewModel.onSubmitDraft()
            assertNull(viewModel.state.value.draftAfterId, "An empty line closes the draft")
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun backspaceOnAnEmptyLineRemovesItAndEditsTheLineAbove() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = keepSource()).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val (first, second) = viewModel.state.value.uncheckedItems.take(2)
            viewModel.onStartEditing(second)
            viewModel.onEditingNameChanged("x")
            viewModel.onEditingDeleteEmpty()
            runCurrent()
            assertEquals(second.id, viewModel.state.value.editingItemId, "Text remains to erase")
            viewModel.onEditingNameChanged("")
            viewModel.onEditingDeleteEmpty()
            runCurrent()
            assertEquals(first.id, viewModel.state.value.editingItemId, "Focus moves up a line")
            assertEquals(first.name, viewModel.state.value.editingName)
            assertEquals(listOf(first.id), viewModel.state.value.uncheckedItems.map { it.id })
            // The removed row losing focus must not close the line now being edited.
            viewModel.onEditingFinished(second.id)
            assertEquals(first.id, viewModel.state.value.editingItemId)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun backspaceOnTheFirstEmptyLineEditsTheLineBelow() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = keepSource()).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val (first, second) = viewModel.state.value.uncheckedItems.take(2)
            viewModel.onStartEditing(first)
            viewModel.onEditingNameChanged("")
            viewModel.onEditingDeleteEmpty()
            runCurrent()
            assertEquals(second.id, viewModel.state.value.editingItemId)
            assertEquals(listOf(second.id), viewModel.state.value.uncheckedItems.map { it.id })
            assertTrue(viewModel.state.value.undoMessage != null, "Removal offers Undo")
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun backspaceOnAnEmptyNewLineReturnsToTheLineAbove() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = keepSource()).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val first = viewModel.state.value.uncheckedItems.first()
            viewModel.onStartEditing(first)
            viewModel.onEditingNext()
            runCurrent()
            assertEquals(first.id, viewModel.state.value.draftAfterId)
            viewModel.onDraftDeleteEmpty()
            runCurrent()
            assertNull(viewModel.state.value.draftAfterId)
            assertEquals(first.id, viewModel.state.value.editingItemId)
            viewModel.onEditingFinished(first.id)
            viewModel.onEntryDeleteEmpty()
            runCurrent()
            assertEquals(
                viewModel.state.value.uncheckedItems.last().id,
                viewModel.state.value.editingItemId,
                "Backspace in the empty add field edits the last item",
            )
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aBlankRenameRevertsWhenTheRowLosesFocus() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = keepSource()
        source.deferItemWrites = true
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val first = viewModel.state.value.uncheckedItems.first()
            viewModel.onStartEditing(first)
            viewModel.onEditingNameChanged("   ")
            viewModel.onEditingFinished(first.id)
            runCurrent()
            assertNull(viewModel.state.value.editingItemId)
            assertNull(viewModel.state.value.draftAfterId)
            assertTrue(source.itemWrites.isEmpty())
            assertEquals("apples", viewModel.state.value.uncheckedItems.first().name)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun movingUsesOneMenuEntryAndASheetOfTheOtherLists() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = keepSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            val apples = viewModel.state.value.uncheckedItems.first()
            viewModel.onMoveRequested(apples)
            assertEquals(apples, viewModel.state.value.movingItem)
            assertEquals(listOf("holiday"), viewModel.state.value.moveTargets.map { it.id })
            viewModel.onMoveItem(apples, "holiday")
            runCurrent()
            assertNull(viewModel.state.value.movingItem)
            assertEquals(
                "holiday",
                viewModel.state.value.snapshot.items.first { it.id == "apples" }.listId,
            )
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private val apples = feedbackItem(id = "apples").copy(position = 1)
    private val bread = feedbackItem(id = "bread").copy(position = 2)

    private fun keepSource(): ShoppingEntryFixtureDataSource =
        ShoppingEntryFixtureDataSource().apply {
            val original = (snapshot.value as AppResult.Success).value
            snapshot.value = AppResult.Success(original.copy(items = listOf(apples, bread)))
        }

    @Test
    fun aDraggedOrderShowsAtOnceIsSentOnceAtATimeAndSurvivesAStaleRefresh() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val stale = source.seedOrderedItems("a", "b", "c")
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onReorderItems(itemIds = listOf("c", "a", "b"))
            assertEquals(listOf("c", "a", "b"), viewModel.state.value.uncheckedItems.map { it.id })
            viewModel.onReorderItems(itemIds = listOf("c", "b", "a"))
            runCurrent()
            assertEquals(1, source.reorders.size, "The second drag waits for the first")
            source.snapshot.value =
                AppResult.Success(stale.copy(history = stale.items.take(1)))
            runCurrent()
            assertEquals(listOf("c", "b", "a"), viewModel.state.value.uncheckedItems.map { it.id })
            source.reorderResponses.send(AppResult.Success(emptyList()))
            runCurrent()
            assertEquals(listOf("c", "b", "a"), source.reorders.last())
            source.reorderResponses.send(AppResult.Success(emptyList()))
            runCurrent()
            assertEquals(listOf("c", "b", "a"), viewModel.state.value.uncheckedItems.map { it.id })
            assertNull(viewModel.state.value.error)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aFailedReorderPutsTheRowsBackAndExplains() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        source.seedOrderedItems("a", "b", "c")
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onReorderItems(itemIds = listOf("a", "b", "c"))
            runCurrent()
            assertTrue(source.reorders.isEmpty(), "Dropping a row where it was saves nothing")
            viewModel.onReorderItems(itemIds = listOf("b", "a", "c"))
            source.reorderResponses.send(AppResult.Failure(CommonError.NoConnection()))
            runCurrent()
            assertEquals(listOf("a", "b", "c"), viewModel.state.value.uncheckedItems.map { it.id })
            assertNotNull(viewModel.state.value.error)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun whenEveryQueuedDragFailsTheRowsReturnToTheSavedOrder() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        source.seedOrderedItems("a", "b", "c")
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onReorderItems(itemIds = listOf("c", "a", "b"))
            viewModel.onReorderItems(itemIds = listOf("a", "c", "b"))
            source.reorderResponses.send(AppResult.Failure(CommonError.NoConnection()))
            runCurrent()
            assertEquals(listOf("a", "c", "b"), viewModel.state.value.uncheckedItems.map { it.id })
            assertNull(viewModel.state.value.error, "The next drag still decides the order")
            source.reorderResponses.send(AppResult.Failure(CommonError.NoConnection()))
            runCurrent()
            assertEquals(listOf("a", "b", "c"), viewModel.state.value.uncheckedItems.map { it.id })
            assertEquals(
                listOf(1L, 2L, 3L),
                viewModel.state.value.uncheckedItems.map { it.position },
            )
            assertNotNull(viewModel.state.value.error)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aFailedItemSaveKeepsTheRowWhereADragHasSincePutIt() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        source.seedOrderedItems("a", "b", "c")
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            source.deferItemWrites = true
            viewModel.onToggleFavorite(viewModel.state.value.uncheckedItems.first())
            runCurrent()
            viewModel.onReorderItems(itemIds = listOf("b", "a", "c"))
            source.reorderResponses.send(AppResult.Success(emptyList()))
            runCurrent()
            // The write reads the list again, with its new order.
            val seeded = source.snapshot.value.getOrThrow()
            source.snapshot.value = AppResult.Success(
                seeded.copy(
                    items = seeded.items.map { item ->
                        item.copy(position = listOf("b", "a", "c").indexOf(item.id) + 1L)
                    },
                ),
            )
            runCurrent()
            assertEquals(listOf("b", "a", "c"), viewModel.state.value.uncheckedItems.map { it.id })
            source.itemWrites.getValue("a").complete(
                AppResult.Failure(CommonError.NoConnection()),
            )
            runCurrent()
            assertEquals(listOf("b", "a", "c"), viewModel.state.value.uncheckedItems.map { it.id })
            assertNotNull(viewModel.state.value.error)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aFailedReorderIsToldEvenWhenOneOfAnotherListSucceedsAfterIt() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        source.seedOrderedItems("a", "b", "c")
        source.snapshot.value = AppResult.Success(
            source.snapshot.value.getOrThrow().let { seeded ->
                seeded.copy(
                    lists = seeded.lists + ShoppingListDomain(id = "hardware", name = "Hardware"),
                    items = seeded.items + listOf("glue", "nails").mapIndexed { index, id ->
                        seeded.items.first().copy(
                            id = id,
                            name = id,
                            listId = "hardware",
                            position = index + 1L,
                        )
                    },
                )
            },
        )
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(300)
            runCurrent()
            viewModel.onReorderItems(itemIds = listOf("c", "b", "a"))
            viewModel.onListSelected("hardware")
            runCurrent()
            viewModel.onReorderItems(itemIds = listOf("nails", "glue"))
            source.reorderResponses.send(AppResult.Failure(CommonError.NoConnection()))
            source.reorderResponses.send(AppResult.Success(emptyList()))
            runCurrent()
            assertEquals(listOf("nails", "glue"), viewModel.state.value.uncheckedItems.map { it.id })
            assertNotNull(viewModel.state.value.error)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    @Test
    fun aTickedItemSomebodyElseRemovedIsGoneAfterTheNextLoad() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("milk", "bread")
        runCurrent()
        viewModel.onToggleItem(viewModel.state.value.uncheckedItems.first { it.id == "milk" })
        runCurrent()
        val removed = seeded.items.first().copy(removed = true, version = 5)
        source.snapshot.value = AppResult.Success(
            seeded.copy(items = seeded.items.drop(1), history = listOf(removed)),
        )
        runCurrent()
        assertTrue(viewModel.state.value.completedItems.isEmpty())
    }

    @Test
    fun aRemovedItemTooOldForTheHistoryIsGoneAfterRefreshing() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("milk", "bread")
        runCurrent()
        viewModel.onToggleItem(viewModel.state.value.uncheckedItems.first { it.id == "milk" })
        runCurrent()
        source.snapshot.value = AppResult.Success(seeded.copy(items = seeded.items.drop(1)))
        runCurrent()
        assertEquals(1, viewModel.state.value.completedItems.size, "This may be an older load")
        viewModel.onRetry()
        runCurrent()
        advanceTimeBy(301)
        runCurrent()
        assertTrue(viewModel.state.value.completedItems.isEmpty())
    }

    @Test
    fun aRenameWaitsForItsGroupToFinishSaving() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("groceries", "milk")
        source.snapshot.value = AppResult.Success(
            seeded.copy(
                items = seeded.items.map {
                    if (it.id == "milk") it.copy(parentId = "groceries") else it
                },
            ),
        )
        runCurrent()
        val milk = viewModel.state.value.snapshot.items.first { it.id == "milk" }
        viewModel.onStartEditing(milk)
        viewModel.onEditingNameChanged("Oat milk")
        source.deferItemWrites = true
        viewModel.onToggleFavorite(
            viewModel.state.value.snapshot.items.first { it.id == "groceries" },
        )
        viewModel.onEditingFinished("milk")
        runCurrent()
        source.deferItemWrites = false
        source.itemWrites.values.forEach { it.complete(AppResult.Success(seeded.items.first())) }
        runCurrent()
        assertEquals(
            "Oat milk",
            viewModel.state.value.snapshot.items.first { it.id == "milk" }.name,
        )
    }

    @Test
    fun aTickRightAfterARenameIsNotLost() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("milk")
        runCurrent()
        val milk = viewModel.state.value.uncheckedItems.single()
        viewModel.onStartEditing(milk)
        viewModel.onEditingNameChanged("Oat milk")
        source.deferItemWrites = true
        viewModel.onEditingFinished("milk")
        viewModel.onToggleItem(milk)
        runCurrent()
        source.deferItemWrites = false
        source.itemWrites.getValue("milk").complete(
            AppResult.Success(seeded.items.single().copy(name = "Oat milk", version = 2)),
        )
        runCurrent()
        val saved = viewModel.state.value.completedItems.single()
        assertEquals("Oat milk", saved.name)
    }

    @Test
    fun changingAnotherListKeepsTheOneBeingViewed() = shopping { source, viewModel ->
        val holiday = (source.snapshot.value as AppResult.Success).value.lists.last()
        viewModel.onListSelected("groceries")
        viewModel.onArchiveList(holiday)
        runCurrent()
        assertEquals("groceries", viewModel.state.value.selectedListId)
        viewModel.onArchiveList(holiday.copy(archived = true))
        runCurrent()
        assertEquals("groceries", viewModel.state.value.selectedListId)

        viewModel.onOpenListForm(null)
        viewModel.onListNameChanged("Pharmacy")
        viewModel.onSaveList()
        runCurrent()
        assertEquals("Pharmacy", viewModel.state.value.selectedList?.name)
    }

    @Test
    fun anArchivedListIsReadFromTheSheetAndReopenedFromThePage() = shopping { source, viewModel ->
        source.seedOrderedItems("milk")
        runCurrent()
        viewModel.onListSelected("groceries")
        viewModel.onArchiveList(checkNotNull(viewModel.state.value.shownList))
        runCurrent()
        // It stays on show, but nothing can be written on it.
        assertEquals("groceries", viewModel.state.value.archivedList?.id)
        assertNull(viewModel.state.value.selectedList)
        assertEquals(listOf("milk"), viewModel.state.value.items.map { it.id })
        assertTrue(viewModel.state.value.managedLists.first { it.list.archived }.selected)

        viewModel.onListSelected("holiday")
        runCurrent()
        assertTrue(viewModel.state.value.items.isEmpty())
        viewModel.onListSelected("groceries")
        runCurrent()
        assertEquals("holiday", viewModel.state.value.selectedListId, "The next visit starts here")
        viewModel.onArchiveList(checkNotNull(viewModel.state.value.shownList))
        runCurrent()
        assertEquals("groceries", viewModel.state.value.selectedList?.id)
        assertNull(viewModel.state.value.archivedList)
    }

    @Test
    fun whatGoesWrongWithAListIsToldWhereItWasAsked() = shopping { source, viewModel ->
        source.listError = CommonError.NoConnection()
        viewModel.onArchiveList(checkNotNull(viewModel.state.value.shownList))
        runCurrent()
        assertNotNull(viewModel.state.value.error)
        assertNull(viewModel.state.value.formError)

        viewModel.onDeleteListRequested(checkNotNull(viewModel.state.value.shownList))
        viewModel.onConfirmDeleteList()
        runCurrent()
        assertNotNull(viewModel.state.value.deleteConfirmation)
        assertNotNull(viewModel.state.value.formError)
        source.listError = null
        viewModel.onConfirmDeleteList()
        runCurrent()
        assertNull(viewModel.state.value.deleteConfirmation)
        assertEquals("holiday", viewModel.state.value.selectedList?.id)
        assertFalse(viewModel.state.value.showLists)
    }

    @Test
    fun anItemsSheetSavesItsFieldsAndStaysOpenWhenThatFails() = shopping { source, viewModel ->
        val milk = source.seedOrderedItems("milk").items.single()
        runCurrent()
        source.deferItemWrites = true
        viewModel.onOpenItem(milk)
        viewModel.onQuantityChanged("2 l")
        viewModel.onCategoryChanged("Dairy & eggs")
        runCurrent()
        viewModel.onSaveOpenItem()
        runCurrent()
        assertTrue(viewModel.state.value.openItemBusy)
        viewModel.onCloseItem()
        source.itemWrites.getValue("milk").complete(AppResult.Failure(CommonError.NoConnection()))
        runCurrent()
        assertNotNull(viewModel.state.value.formError)
        assertNull(viewModel.state.value.error)
        assertEquals("2 l", viewModel.state.value.quantity)
        assertEquals("2 l", viewModel.state.value.openItemDraft?.quantity)

        source.deferItemWrites = false
        viewModel.onSaveOpenItem()
        runCurrent()
        assertNull(viewModel.state.value.openItemDraft)
        val saved = viewModel.state.value.items.single()
        assertEquals("2 l", saved.quantity)
        assertEquals("Dairy & eggs", saved.category)
        assertNotNull(viewModel.state.value.undoMessage)
    }

    @Test
    fun anItemSomebodyElseChangedCanBeSavedOnTheNextTry() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("milk")
        runCurrent()
        source.deferItemWrites = true
        viewModel.onOpenItem(seeded.items.single())
        viewModel.onQuantityChanged("2 l")
        runCurrent()
        viewModel.onSaveOpenItem()
        runCurrent()
        source.tellsChanges = false
        source.snapshot.value = AppResult.Success(
            seeded.copy(items = seeded.items.map { it.copy(name = "Oat milk", version = 2) }),
        )
        source.itemWrites.getValue("milk").complete(AppResult.Failure(ShoppingError.ItemChanged()))
        runCurrent()
        assertNotNull(viewModel.state.value.formError)
        assertEquals("Oat milk", viewModel.state.value.name)
        assertEquals("2 l", viewModel.state.value.quantity)

        source.deferItemWrites = false
        viewModel.onSaveOpenItem()
        runCurrent()
        assertNull(viewModel.state.value.openItemDraft)
        val saved = viewModel.state.value.items.single()
        assertEquals("Oat milk", saved.name)
        assertEquals("2 l", saved.quantity)
        assertEquals(2, saved.version)
    }

    @Test
    fun anItemSomebodyElseDeletedClosesItsSheetAndSaysSo() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("milk")
        runCurrent()
        source.deferItemWrites = true
        viewModel.onOpenItem(seeded.items.single())
        viewModel.onQuantityChanged("2 l")
        runCurrent()
        viewModel.onSaveOpenItem()
        runCurrent()
        source.tellsChanges = false
        source.snapshot.value = AppResult.Success(seeded.copy(items = emptyList()))
        source.itemWrites.getValue("milk").complete(AppResult.Failure(ShoppingError.ItemChanged()))
        runCurrent()
        assertNull(viewModel.state.value.openItemDraft)
        assertNull(viewModel.state.value.formError)
        assertNotNull(viewModel.state.value.error)
    }

    @Test
    fun aRenameThatCouldNotBeSavedStaysInTheSheet() = shopping { source, viewModel ->
        val seeded = source.seedOrderedItems("milk")
        runCurrent()
        source.deferItemWrites = true
        viewModel.onStartEditing(seeded.items.single())
        viewModel.onEditingNameChanged("Oat milk")
        runCurrent()
        viewModel.onOpenItem(seeded.items.single())
        runCurrent()
        source.tellsChanges = false
        source.snapshot.value = AppResult.Success(
            seeded.copy(items = seeded.items.map { it.copy(quantity = "2 l", version = 2) }),
        )
        source.itemWrites.getValue("milk").complete(AppResult.Failure(ShoppingError.ItemChanged()))
        runCurrent()
        assertEquals("Oat milk", viewModel.state.value.name)
        assertEquals("2 l", viewModel.state.value.quantity)
    }

    @Test
    fun aListSomebodyElseRenamedKeepsItsNewNameWhenItsIconChanges() =
        shopping { source, viewModel ->
            viewModel.onOpenListForm(viewModel.state.value.shownList)
            viewModel.onListIconChanged(ShoppingListIconDomain.HOME)
            runCurrent()
            val loaded = (source.snapshot.value as AppResult.Success).value
            source.snapshot.value = AppResult.Success(
                loaded.copy(
                    lists = loaded.lists.map { list ->
                        if (list.id == "groceries") list.copy(name = "Weekly", version = 2)
                        else list
                    },
                ),
            )
            runCurrent()
            viewModel.onSaveList()
            runCurrent()
            val saved = viewModel.state.value.snapshot.lists.first { it.id == "groceries" }
            assertEquals("Weekly", saved.name)
            assertEquals(ShoppingListIconDomain.HOME, saved.icon)
            assertEquals(3, saved.version)
        }

    @Test
    fun openingASheetKeepsTheRenameAndItsMenuKeepsWhatWasTyped() = shopping { source, viewModel ->
        val milk = source.seedOrderedItems("milk").items.single()
        runCurrent()
        viewModel.onStartEditing(milk)
        viewModel.onEditingNameChanged("Oat milk")
        runCurrent()
        viewModel.onOpenItem(milk)
        runCurrent()
        assertNull(viewModel.state.value.editingItemId)
        assertEquals("Oat milk", viewModel.state.value.items.single().name)
        assertEquals("Oat milk", viewModel.state.value.name)

        viewModel.onQuantityChanged("2 l")
        runCurrent()
        viewModel.onToggleFavorite(checkNotNull(viewModel.state.value.openItemDraft))
        runCurrent()
        assertNull(viewModel.state.value.openItemDraft)
        val saved = viewModel.state.value.items.single()
        assertTrue(saved.favorite)
        assertEquals("2 l", saved.quantity)

        viewModel.onOpenItem(saved)
        runCurrent()
        viewModel.onMoveRequested(checkNotNull(viewModel.state.value.openItemDraft))
        assertNull(viewModel.state.value.openItemDraft)
        assertEquals(listOf("holiday"), viewModel.state.value.moveTargets.map { it.id })
    }

    @Test
    fun itemsFromTheFormSurviveALoadThatStartedBeforeThem() = shopping { source, viewModel ->
        viewModel.onAddSheetVisibilityChanged(true)
        viewModel.onItemNameChanged("Milk")
        viewModel.onSaveItem()
        runCurrent()
        source.responses.send(
            AppResult.Success(source.requests.single().map { it.copy(version = 1) }),
        )
        runCurrent()
        val before = (source.snapshot.value as AppResult.Success).value
        source.snapshot.value = AppResult.Success(
            before.copy(lists = before.lists.map { it.copy(version = 2) }),
        )
        runCurrent()
        assertEquals(listOf("Milk"), viewModel.state.value.uncheckedItems.map { it.name })
    }

    private fun shopping(
        test: suspend TestScope.(
            source: ShoppingEntryFixtureDataSource,
            viewModel: ShoppingScreenViewModel,
        ) -> Unit,
    ) = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = ShoppingEntryFixtureDataSource()
        val store = ViewModelStore()
        try {
            val viewModel = createViewModel(source = source).also { store.put("shopping", it) }
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(301)
            runCurrent()
            test(source, viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private fun ShoppingEntryFixtureDataSource.seedOrderedItems(
        vararg ids: String,
    ): ShoppingSnapshotDomain {
        val seeded = (snapshot.value as AppResult.Success).value.copy(
            items = ids.mapIndexed { index, id ->
                ShoppingItemDomain(
                    id = id,
                    name = id,
                    quantity = "",
                    category = "Other",
                    checked = false,
                    listId = "groceries",
                    version = 1,
                    position = index + 1L,
                )
            },
        )
        snapshot.value = AppResult.Success(seeded)
        return seeded
    }

    private fun feedbackItem(
        id: String,
        checked: Boolean = false,
        removed: Boolean = false,
        favorite: Boolean = false,
    ): ShoppingItemDomain =
        ShoppingItemDomain(
            id = id,
            name = id,
            quantity = "",
            category = "Produce",
            checked = checked,
            listId = "groceries",
            version = 1,
            removed = removed,
            favorite = favorite,
        )

    private fun createViewModel(
        source: ShoppingEntryFixtureDataSource,
        selection: ShoppingSelectionFixtureDataSource = ShoppingSelectionFixtureDataSource(),
        order: ShoppingListOrderDataSource = ShoppingListOrderFixtureDataSource(),
    ): ShoppingScreenViewModel =
        ShoppingScreenViewModel(
            getShoppingStreamUseCase = GetShoppingStreamUseCase(shoppingDataSource = source),
            getShoppingSelectionStreamUseCase =
                GetShoppingSelectionStreamUseCase(shoppingSelectionDataSource = selection),
            getShoppingListOrderStreamUseCase = GetShoppingListOrderStreamUseCase(order),
            saveShoppingListOrderUseCase = SaveShoppingListOrderUseCase(order),
            selectShoppingListUseCase =
                SelectShoppingListUseCase(shoppingSelectionDataSource = selection),
            addShoppingItemsUseCase = AddShoppingItemsUseCase(shoppingDataSource = source),
            reorderShoppingItemsUseCase =
                ReorderShoppingItemsUseCase(shoppingDataSource = source),
            saveShoppingItemUseCase = SaveShoppingItemUseCase(shoppingDataSource = source),
            saveShoppingListUseCase = SaveShoppingListUseCase(shoppingDataSource = source),
            removeCompletedShoppingItemsUseCase =
                RemoveCompletedShoppingItemsUseCase(shoppingDataSource = source),
            deleteShoppingListUseCase = DeleteShoppingListUseCase(shoppingDataSource = source),
            trackAnalyticsEventUseCase =
                TrackAnalyticsEventUseCase(
                    analyticsDataSource = ShoppingAnalyticsFixtureDataSource(),
                ),
            logManager = LogManager(),
        )
}
