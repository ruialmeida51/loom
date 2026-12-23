package com.eyther.lumbridge.features.wishlists.presentation

import androidx.lifecycle.ViewModelStore
import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.HouseholdContextDomain
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.wishlists.data.fixtures.WishlistsFixture
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RemindWishGiversUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RevealWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishBuyerUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishPaidBackUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishReceivedUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishlistsScreenViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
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
class WishlistsScreenViewModelTest {
    @Test
    fun nothingIsSavedOverAProfileThatNeverLoaded() = runTest {
        withViewModel(first = AppResult.Failure(CommonError.NoConnection())) { source, viewModel ->
            viewModel.onReminder(reminder = BirthdayReminderDomain.OFF)
            viewModel.onBirthdayRemoved()
            runCurrent()

            assertTrue(source.savedProfiles.isEmpty())
            assertNotNull(viewModel.state.value.loadError)
        }
    }

    @Test
    fun hidingFromTwoPeopleInARowHidesFromBoth() = runTest {
        withViewModel(first = AppResult.Success(LISTS)) { source, viewModel ->
            viewModel.onVisibleTo(memberId = "alex", visible = false)
            runCurrent()
            viewModel.onVisibleTo(memberId = "sam", visible = false)
            runCurrent()

            assertEquals(setOf("alex", "sam"), source.savedProfiles.last().hiddenFrom)
            assertEquals(LISTS.profiles.single().birthday, source.savedProfiles.last().birthday)
        }
    }

    @Test
    fun sharingAnIdeaAndTakingItBackBuildsOnTheFirstTick() = runTest {
        withViewModel(first = AppResult.Success(LISTS)) { source, viewModel ->
            viewModel.onIdeaShared(idea = viewModel.state.value.lists.ideas.single(), shared = true)
            runCurrent()
            viewModel.onIdeaShared(idea = viewModel.state.value.lists.ideas.single(), shared = false)
            runCurrent()

            assertEquals(listOf(1L, 2L), source.savedIdeas.map { it.version })
        }
    }

    @Test
    fun anIdeaThatFailedToSaveStaysTypedAndIsTheSameOneNextTime() = runTest {
        withViewModel(first = AppResult.Success(LISTS)) { source, viewModel ->
            source.offline = true
            viewModel.onQuickIdeaChanged(forUserId = "alex", title = "Kite")
            runCurrent()
            viewModel.onSaveQuickIdea()
            runCurrent()
            assertEquals("Kite", viewModel.state.value.quickIdeaTitle(forUserId = "alex"))
            assertEquals("", viewModel.state.value.quickIdeaTitle(forUserId = "sam"))

            source.offline = false
            viewModel.onSaveQuickIdea()
            runCurrent()
            assertEquals("", viewModel.state.value.quickIdeaTitle(forUserId = "alex"))
            assertEquals(1, source.savedIdeas.map { it.id }.distinct().size)
        }
    }

    private suspend fun TestScope.withViewModel(
        first: AppResult<WishlistsDomain>,
        block: suspend TestScope.(WishlistsFixture, WishlistsScreenViewModel) -> Unit,
    ) {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val source = WishlistsFixture(first = first)
        val store = ViewModelStore()
        val viewModel = WishlistsScreenViewModel(
            getWishlistsStreamUseCase = GetWishlistsStreamUseCase(source),
            getMembersStreamUseCase = GetMembersStreamUseCase(MembersFixture(names = NAMES)),
            saveWishUseCase = SaveWishUseCase(source),
            setWishReceivedUseCase = SetWishReceivedUseCase(source),
            deleteWishUseCase = DeleteWishUseCase(source),
            claimWishUseCase = ClaimWishUseCase(source),
            releaseWishUseCase = ReleaseWishUseCase(source),
            setWishBuyerUseCase = SetWishBuyerUseCase(source),
            setWishPaidBackUseCase = SetWishPaidBackUseCase(source),
            remindWishGiversUseCase = RemindWishGiversUseCase(source),
            revealWishUseCase = RevealWishUseCase(source),
            saveGiftIdeaUseCase = SaveGiftIdeaUseCase(source),
            deleteGiftIdeaUseCase = DeleteGiftIdeaUseCase(source),
            saveWishlistProfileUseCase = SaveWishlistProfileUseCase(source),
            context = context,
            logManager = LogManager(),
        )
        store.put("wishlists", viewModel)
        try {
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                viewModel.state.collect()
            }
            runCurrent()
            advanceTimeBy(FIRST_LOAD)
            runCurrent()
            block(source, viewModel)
        } finally {
            store.clear()
            Dispatchers.resetMain()
        }
    }

    private val context = HouseholdContextDomain(
        id = "home",
        userId = "you",
        name = "Home",
        currency = "EUR",
        timeZone = "Europe/Lisbon",
    )

    private companion object {
        const val FIRST_LOAD = 300L
        val NAMES = listOf("you", "alex", "sam")
        val LISTS = WishlistsDomain(
            profiles = listOf(
                WishlistProfileDomain(userId = "you", birthday = BirthdayDomain(month = 8, day = 9)),
            ),
            ideas = listOf(
                GiftIdeaDomain(
                    id = "camera",
                    authorId = "you",
                    forUserId = "alex",
                    title = "Camera",
                    version = 1,
                ),
            ),
        )
    }
}
