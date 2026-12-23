package com.eyther.lumbridge.features.wishlists.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.wishlists.data.fixtures.WishlistsFixture
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveWishlistProfileUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishReceivedUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.MyWishlistScreenViewModel
import com.eyther.lumbridge.features.wishlists.testutil.TestHousehold
import com.eyther.lumbridge.features.wishlists.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class MyWishlistScreenViewModelTest {
    private val members = MembersFixture(names = listOf("you", "alex", "sam"))

    @Test
    fun hidingFromTwoPeopleInARowHidesFromBoth() = runTest {
        val source = WishlistsFixture(
            first = AppResult.Success(WishlistsDomain(profiles = listOf(PROFILE))),
        )
        withMine(source = source) { viewModel ->
            viewModel.onVisibleTo(memberId = "alex", visible = false)
            runCurrent()
            viewModel.onVisibleTo(memberId = "sam", visible = false)
            runCurrent()

            assertEquals(setOf("alex", "sam"), source.savedProfiles.last().hiddenFrom)
            assertEquals(PROFILE.birthday, source.savedProfiles.last().birthday)
        }
    }

    @Test
    fun namesAnsweringLateNeverUndoWhoItWasJustHiddenFrom() = runTest {
        val source = WishlistsFixture(
            first = AppResult.Success(WishlistsDomain(profiles = listOf(PROFILE))),
        )
        withMine(source = source) { viewModel ->
            viewModel.onVisibleTo(memberId = "alex", visible = false)
            runCurrent()
            members.answerAgain(names = listOf("you", "alex", "sam", "kim"))
            runCurrent()
            viewModel.onVisibleTo(memberId = "sam", visible = false)
            runCurrent()

            assertEquals(setOf("alex", "sam"), source.savedProfiles.last().hiddenFrom)
        }
    }

    private suspend fun TestScope.withMine(
        source: WishlistsFixture,
        block: suspend TestScope.(viewModel: MyWishlistScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            MyWishlistScreenViewModel(
                saveWishUseCase = SaveWishUseCase(source),
                setWishReceivedUseCase = SetWishReceivedUseCase(source),
                deleteWishUseCase = DeleteWishUseCase(source),
                saveWishlistProfileUseCase = SaveWishlistProfileUseCase(source),
                getWishlistsStreamUseCase = GetWishlistsStreamUseCase(source),
                getMembersStreamUseCase = GetMembersStreamUseCase(members),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )

    private companion object {
        val PROFILE = WishlistProfileDomain(
            userId = "you",
            birthday = BirthdayDomain(month = 8, day = 9),
        )
    }
}
