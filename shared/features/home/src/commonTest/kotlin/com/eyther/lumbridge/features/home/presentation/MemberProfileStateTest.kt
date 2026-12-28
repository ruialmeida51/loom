package com.eyther.lumbridge.features.home.presentation

import com.eyther.lumbridge.core.domain.errors.CommonError
import com.eyther.lumbridge.features.account.domain.model.PaymentHandlesDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionDomain
import com.eyther.lumbridge.features.account.domain.model.PaymentOptionKindDomain
import com.eyther.lumbridge.features.home.domain.model.MemberProfileDomain
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.MemberProfileState
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskDomain
import com.eyther.lumbridge.features.tasks.domain.model.TaskRecurrenceDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class MemberProfileStateTest {
    private val you = MemberDomain(id = "you", name = "You", role = "owner")
    private val alex = MemberDomain(id = "alex", name = "Alex", role = "member")
    private val sam = MemberDomain(id = "sam", name = "Sam", role = "member")
    private val handles =
        PaymentHandlesDomain(
            userId = "alex",
            options =
                listOf(
                    PaymentOptionDomain(
                        id = "paypal",
                        kind = PaymentOptionKindDomain.PAYPAL,
                        value = "AlexS",
                    ),
                ),
        )

    private fun state(
        member: MemberDomain,
        balances: Map<String, Long>,
        tasks: List<TaskDomain> = emptyList(),
    ) =
        MemberProfileState(
            userId = "you",
            currency = "EUR",
            today = "2026-11-28",
            timeZone = "UTC",
            loading = false,
            profile =
                MemberProfileDomain(
                    member = member,
                    members = listOf(you, alex, sam),
                    handles = handles.takeIf { member == alex },
                    balances = balances,
                    tasks = tasks,
                ),
        )

    private fun task(id: String, assignee: String?, completed: Boolean = false) =
        TaskDomain(
            id = id,
            title = id,
            dueAt = null,
            recurrence = TaskRecurrenceDomain.NONE,
            completed = completed,
            assigneeId = assignee,
        )

    @Test
    fun repaymentsInvolvingTheMemberAreListedFromYourSide() {
        // You owe Alex €12; Sam owes Alex €3.
        val settlements =
            state(alex, mapOf("you" to -1200L, "alex" to 1500L, "sam" to -300L)).settlements
        assertEquals(2, settlements.size)
        val yours = settlements.first { it.fromIsYou }
        assertEquals("Alex", yours.toName)
        assertEquals("€12.00", yours.amount)
        val sams = settlements.first { !it.fromIsYou && !it.toIsYou }
        assertEquals("Sam", sams.fromName)
        assertEquals("Alex", sams.toName)
    }

    @Test
    fun whenYouOweThemPayPalOpensWithThatAmount() {
        val options = state(alex, mapOf("you" to -1200L, "alex" to 1200L)).payOptions
        assertEquals("12.00", options?.amount)
        assertEquals("https://paypal.me/AlexS/12.00EUR", options?.let { it.link(option = it.handles.options.single()) })
    }

    @Test
    fun otherwiseTheirPayPalPageIsOffered() {
        val options = state(alex, mapOf("you" to 500L, "alex" to -500L)).payOptions
        assertNull(options?.amount)
        assertEquals("https://paypal.me/AlexS", options?.let { it.link(option = it.handles.options.single()) })
    }

    @Test
    fun onlyTheirOpenTasksAreShown() {
        val tasks =
            state(
                    alex,
                    emptyMap(),
                    tasks =
                        listOf(
                            task("bins", "alex"),
                            task("done", "alex", completed = true),
                            task("sams", "sam"),
                            task("anyone", null),
                        ),
                )
                .tasks
        assertEquals(listOf("bins"), tasks.map { it.id })
    }

    @Test
    fun paymentDetailsStayWhenTheyCannotBeReadAgain() {
        val shown = state(member = alex, balances = emptyMap())
        val unread = shown.profile!!.copy(handles = null, handlesError = CommonError.NoConnection())

        val again = shown.copy(profile = unread.keepingHandlesOf(before = shown.profile))
        assertEquals(shown.payOptions, again.payOptions)
        assertNull(again.paymentError)

        // With nothing from before, it says so instead of that Alex shares none.
        val first = shown.copy(profile = unread.keepingHandlesOf(before = null))
        assertNull(first.payOptions)
        assertNotNull(first.paymentError)

        // Details Alex really took away are gone.
        val removed = unread.copy(handlesError = null).keepingHandlesOf(before = shown.profile)
        assertNull(removed.handles)
    }
}
