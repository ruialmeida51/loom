package com.eyther.lumbridge.features.wishlists.presentation

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.wishlists.data.fixtures.WishlistsFixture
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayReminderDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishlistsScreenViewModel
import com.eyther.lumbridge.features.wishlists.testutil.TestHousehold
import com.eyther.lumbridge.features.wishlists.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class WishlistsScreenViewModelTest {
    @Test
    fun nothingIsSavedOverAProfileThatNeverLoaded() = runTest {
        val source = WishlistsFixture(first = AppResult.Failure(CommonError.NoConnection()))
        withLists(source = source) { viewModel ->
            viewModel.onReminder(reminder = BirthdayReminderDomain.OFF)
            viewModel.onBirthdayRemoved()
            runCurrent()

            assertTrue(source.savedProfiles.isEmpty())
            assertNotNull(viewModel.state.value.page.loadError)
        }
    }

    @Test
    fun aBirthdayIsSavedNextToTheReminderChosenBefore() = runTest {
        val source = WishlistsFixture(first = AppResult.Success(WishlistsDomain()))
        withLists(source = source) { viewModel ->
            viewModel.onReminder(reminder = BirthdayReminderDomain.OFF)
            runCurrent()
            viewModel.onAddBirthday()
            viewModel.onSaveBirthday()
            runCurrent()

            assertEquals(BirthdayReminderDomain.OFF, source.savedProfiles.last().reminder)
            assertNotNull(source.savedProfiles.last().birthday)
            assertEquals(null, viewModel.state.value.birthdayInput)
        }
    }

    private suspend fun TestScope.withLists(
        source: WishlistsFixture,
        block: suspend TestScope.(viewModel: WishlistsScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            WishlistsScreenViewModel(
                saveWishlistProfileUseCase = SaveWishlistProfileUseCase(source),
                getWishlistsStreamUseCase = GetWishlistsStreamUseCase(source),
                getMembersStreamUseCase = GetMembersStreamUseCase(
                    MembersFixture(names = listOf("you", "alex", "sam")),
                ),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )
}
