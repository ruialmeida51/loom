package com.eyther.lumbridge.features.wishlists.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.wishlists.data.fixtures.WishlistsFixture
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.ClaimWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.ReleaseWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RemindWishGiversUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.RevealWishUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishBuyerUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SetWishPaidBackUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.WishScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.testutil.TestHousehold
import com.eyther.lumbridge.features.wishlists.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class WishScreenViewModelTest {
    private val source = WishlistsFixture(
        first = AppResult.Success(WishlistsDomain(wishes = listOf(LAMP))),
    )

    @Test
    fun aPartThatIsNotAnAmountIsNeverPromised() = runTest {
        withWish { viewModel ->
            viewModel.onChipIn()
            viewModel.onPartChanged(amount = "a bit")
            viewModel.onSavePart()
            runCurrent()

            assertEquals(emptyList(), source.claims)
            assertNotNull(viewModel.state.value.page.actionError)
            assertEquals("a bit", viewModel.state.value.partInput)
        }
    }

    @Test
    fun aPromisedPartClosesTheSheet() = runTest {
        withWish { viewModel ->
            viewModel.onChipIn()
            viewModel.onPartChanged(amount = "12.50")
            viewModel.onSavePart()
            runCurrent()

            assertEquals(listOf<Long?>(1250), source.claims)
            assertNull(viewModel.state.value.partInput)
            assertNotNull(viewModel.state.value.page.feedback)
        }
    }

    @Test
    fun showingWhoGaveItKeepsAskingWhenItFails() = runTest {
        withWish { viewModel ->
            source.offline = true
            viewModel.onReveal()
            viewModel.onConfirmReveal()
            runCurrent()
            assertNotNull(viewModel.state.value.revealConfirmation)
            assertNotNull(viewModel.state.value.page.actionError)

            source.offline = false
            viewModel.onConfirmReveal()
            runCurrent()
            assertNull(viewModel.state.value.revealConfirmation)
        }
    }

    private suspend fun TestScope.withWish(
        block: suspend TestScope.(viewModel: WishScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            WishScreenViewModel(
                params = WishScreenViewModelContract.Params(wishId = LAMP.id),
                getWishlistsStreamUseCase = GetWishlistsStreamUseCase(source),
                getMembersStreamUseCase = GetMembersStreamUseCase(
                    MembersFixture(names = listOf("you", "alex", "sam")),
                ),
                claimWishUseCase = ClaimWishUseCase(source),
                releaseWishUseCase = ReleaseWishUseCase(source),
                setWishBuyerUseCase = SetWishBuyerUseCase(source),
                setWishPaidBackUseCase = SetWishPaidBackUseCase(source),
                remindWishGiversUseCase = RemindWishGiversUseCase(source),
                revealWishUseCase = RevealWishUseCase(source),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )

    private companion object {
        val LAMP = WishDomain(
            id = "lamp",
            ownerId = "alex",
            title = "Lamp",
            priceMinor = 5000,
            version = 1,
        )
    }
}
