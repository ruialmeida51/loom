package com.eyther.lumbridge.features.home.presentation

import com.eyther.lumbridge.features.home.presentation.model.HousePersonStatusUi
import com.eyther.lumbridge.features.home.presentation.viewmodel.contracts.HouseState
import com.eyther.lumbridge.features.household.domain.model.MemberDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

class HouseStateTest {
    private val you = MemberDomain(id = "you", name = "Rita", role = "owner")
    private val alex = MemberDomain(id = "alex", name = "Alex", role = "member")
    private val sam = MemberDomain(id = "sam", name = "Sam", role = "member")

    private fun state(balances: Map<String, Long>?, userId: String = "you") =
        HouseState(
            today = LocalDate(2026, 12, 22),
            timeZone = TimeZone.UTC,
            userId = userId,
            currency = "EUR",
            members = listOf(alex, you, sam),
            balances = balances,
        )

    @Test
    fun youComeFirstAndEachFaceShowsWhatStandsBetweenYou() {
        val people = state(balances = mapOf("you" to 1200L, "alex" to -1200L, "sam" to 0L)).people
        assertEquals(listOf("you", "alex", "sam"), people.map { it.member.id })
        assertEquals(HousePersonStatusUi.OWES_YOU, people[1].status)
        assertEquals("€12.00", people[1].amount)
        assertEquals(HousePersonStatusUi.MEMBER, people[2].status)
        assertNull(people[2].amount)
    }

    @Test
    fun whatYouOweIsNotShownAsOwedToYou() {
        val alexFace = state(balances = mapOf("you" to -500L, "alex" to 500L)).people[1]
        assertEquals(HousePersonStatusUi.YOU_OWE, alexFace.status)
        assertEquals("€5.00", alexFace.amount)
    }

    @Test
    fun missingBalancesStillShowEveryone() {
        val people = state(balances = null).people
        assertEquals(3, people.size)
        assertEquals(HousePersonStatusUi.OWNER, people.first().status)
        assertTrue(people.all { it.amount == null })
    }

    @Test
    fun onlyOwnersCanInvite() {
        assertTrue(state(balances = null).canInvite)
        assertFalse(state(balances = null, userId = "alex").canInvite)
    }
}
