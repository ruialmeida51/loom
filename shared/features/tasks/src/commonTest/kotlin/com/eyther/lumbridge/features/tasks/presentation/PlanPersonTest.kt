package com.eyther.lumbridge.features.tasks.presentation

import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.data.fixtures.MemberFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.TaskBatchFixtureDataSource
import com.eyther.lumbridge.features.tasks.data.fixtures.choreFixture
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class PlanPersonTest {
    private val you = MemberDomain("you", "You", "owner")
    private val alex = MemberDomain("alex", "Alex", "member")
    private val sam = MemberDomain("sam", "Sam", "member")
    private val home = MemberFixtureDataSource(members = listOf(you, alex, sam))
    private val source = TaskBatchFixtureDataSource(
        choreFixture("oven").copy(assigneeId = "alex"),
        choreFixture("sheets").copy(assigneeId = "you"),
        choreFixture("lamp"),
    )

    @Test
    fun theChosenPersonStaysThroughARefresh() =
        runTasksTest(source, members = home) { model, _ ->
            assertNull(model.state.value.personId)
            assertEquals(setOf("oven", "sheets", "lamp"), model.state.value.shownIds)
            model.onPersonSelected("alex")
            model.onRefresh()
            advanceTimeBy(400)
            runCurrent()
            assertEquals("alex", model.state.value.personId)
            assertEquals(setOf("oven"), model.state.value.shownIds)
        }

    @Test
    fun aChoreAddedUnderSomebodysPlanStartsAsTheirsAndStaysInSight() =
        runTasksTest(source, members = home) { model, _ ->
            model.onAddRequested()
            runCurrent()
            assertNull(model.state.value.assigneeId)
            model.onFormClosed()

            model.onPersonSelected("alex")
            model.onAddRequested()
            runCurrent()
            assertEquals("alex", model.state.value.assigneeId)
            model.onTitleChanged("Clean the fridge")
            model.onSaveTask()
            runCurrent()
            val added = source.addedTasks.single()
            assertEquals("alex", added.assigneeId)
            source.items.value = AppResult.Success(listOf(added))
            runCurrent()
            assertTrue(added.id in model.state.value.shownIds)

            model.onAddRequested()
            model.onAssigneeChanged(null)
            runCurrent()
            assertNull(model.state.value.assigneeId)
        }

    @Test
    fun somebodyWhoLeavesGivesThePlanBackToEveryone() =
        runTasksTest(source, members = home) { model, _ ->
            model.onPersonSelected("alex")
            home.members.value = listOf(you, sam)
            runCurrent()
            assertNull(model.state.value.personId)
            assertEquals(3, model.state.value.shownIds.size)
        }

    @Test
    fun onceAloneNothingStaysHiddenBehindAPillThatIsGone() =
        runTasksTest(source, members = home) { model, _ ->
            model.onPersonSelected("you")
            home.members.value = listOf(you)
            runCurrent()
            assertTrue(model.state.value.people.isEmpty())
            assertEquals(3, model.state.value.shownIds.size)
        }
}
