package com.eyther.lumbridge.features.wishlists.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.usecase.GetMembersStreamUseCase
import com.eyther.lumbridge.features.wishlists.data.fixtures.MembersFixture
import com.eyther.lumbridge.features.wishlists.data.fixtures.WishlistsFixture
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.GetWishlistsStreamUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.GiftIdeasScreenViewModel
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.contracts.GiftIdeasScreenViewModelContract
import com.eyther.lumbridge.features.wishlists.testutil.TestHousehold
import com.eyther.lumbridge.features.wishlists.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class GiftIdeasScreenViewModelTest {
    private val source = WishlistsFixture(
        first = AppResult.Success(WishlistsDomain(ideas = listOf(CAMERA))),
    )

    @Test
    fun sharingAnIdeaAndTakingItBackBuildsOnTheFirstTick() = runTest {
        withIdeas(source = source) { viewModel ->
            viewModel.onIdeaShared(ideaId = CAMERA.id, shared = true)
            runCurrent()
            viewModel.onIdeaShared(ideaId = CAMERA.id, shared = false)
            runCurrent()

            assertEquals(listOf(1L, 2L), source.savedIdeas.map { it.version })
        }
    }

    @Test
    fun anIdeaThatFailedToSaveStaysTypedAndIsTheSameOneNextTime() = runTest {
        withIdeas(source = source) { viewModel ->
            source.offline = true
            viewModel.onQuickIdeaChanged(title = "Kite")
            runCurrent()
            viewModel.onSaveQuickIdea()
            runCurrent()
            assertEquals("Kite", viewModel.state.value.quickIdea?.title)

            source.offline = false
            viewModel.onSaveQuickIdea()
            runCurrent()
            assertNull(viewModel.state.value.quickIdea)
            assertEquals(1, source.savedIdeas.map { it.id }.distinct().size)
        }
    }

    private suspend fun TestScope.withIdeas(
        source: WishlistsFixture,
        block: suspend TestScope.(viewModel: GiftIdeasScreenViewModel) -> Unit,
    ) = withViewModel(
        create = {
            GiftIdeasScreenViewModel(
                params = GiftIdeasScreenViewModelContract.Params(personId = "alex"),
                saveGiftIdeaUseCase = SaveGiftIdeaUseCase(source),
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

    private companion object {
        val CAMERA = GiftIdeaDomain(
            id = "camera",
            authorId = "you",
            forUserId = "alex",
            title = "Camera",
            version = 1,
        )
    }
}
