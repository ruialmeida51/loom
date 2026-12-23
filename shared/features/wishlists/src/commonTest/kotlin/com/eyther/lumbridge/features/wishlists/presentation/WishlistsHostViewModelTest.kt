package com.eyther.lumbridge.features.wishlists.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.core.logger.LogManager
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.wishlists.data.fixtures.WishlistsFixture
import com.eyther.lumbridge.features.wishlists.domain.model.GiftIdeaDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import com.eyther.lumbridge.features.wishlists.domain.usecase.DeleteGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.domain.usecase.SaveGiftIdeaUseCase
import com.eyther.lumbridge.features.wishlists.presentation.viewmodel.WishlistsHostViewModel
import com.eyther.lumbridge.features.wishlists.testutil.TestHousehold
import com.eyther.lumbridge.features.wishlists.testutil.withViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class WishlistsHostViewModelTest {
    private val source = WishlistsFixture(first = AppResult.Success(WishlistsDomain()))

    @Test
    fun anIdeaThatFailedToSaveStaysOpenAndIsTheSameOneNextTime() = runTest {
        withHost { viewModel ->
            viewModel.onAddIdea(person = ALEX, coGivers = persistentListOf())
            runCurrent()
            val typed = checkNotNull(viewModel.state.value.idea).copy(title = "Kite")
            viewModel.onIdeaChanged(idea = typed)
            source.offline = true
            viewModel.onSaveIdea()
            runCurrent()
            assertEquals(typed, viewModel.state.value.idea)
            assertNotNull(viewModel.state.value.sheetError)

            source.offline = false
            viewModel.onSaveIdea()
            runCurrent()
            assertNull(viewModel.state.value.idea)
            assertEquals(1, source.savedIdeas.map { it.id }.distinct().size)
        }
    }

    @Test
    fun deletingAnIdeaAsksFirstAndThenClosesItsSheet() = runTest {
        withHost { viewModel ->
            viewModel.onEditIdea(idea = CAMERA, person = ALEX, coGivers = persistentListOf())
            runCurrent()
            viewModel.onDeleteIdea()
            assertNotNull(viewModel.state.value.deleteConfirmation)

            viewModel.onConfirmDelete()
            runCurrent()
            assertNull(viewModel.state.value.deleteConfirmation)
            assertNull(viewModel.state.value.idea)
            assertNotNull(viewModel.state.value.feedback)
        }
    }

    private suspend fun TestScope.withHost(
        block: suspend TestScope.(viewModel: WishlistsHostViewModel) -> Unit,
    ) = withViewModel(
        create = {
            WishlistsHostViewModel(
                saveGiftIdeaUseCase = SaveGiftIdeaUseCase(source),
                deleteGiftIdeaUseCase = DeleteGiftIdeaUseCase(source),
                context = TestHousehold,
                logManager = LogManager(),
            )
        },
        state = { it.state },
        block = block,
    )

    private companion object {
        val ALEX = MemberDomain(id = "alex", name = "Alex", role = "member")
        val CAMERA = GiftIdeaDomain(
            id = "camera",
            authorId = "you",
            forUserId = "alex",
            title = "Camera",
            version = 1,
        )
    }
}
