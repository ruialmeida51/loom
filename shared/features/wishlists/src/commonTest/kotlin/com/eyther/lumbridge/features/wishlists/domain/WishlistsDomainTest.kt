package com.eyther.lumbridge.features.wishlists.domain

import com.eyther.lumbridge.features.wishlists.domain.errors.WishlistsError
import com.eyther.lumbridge.features.wishlists.domain.model.BirthdayDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishClaimDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistProfileDomain
import com.eyther.lumbridge.features.wishlists.domain.model.WishlistsDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class WishlistsDomainTest {
    private val today = LocalDate(year = 2026, month = 12, day = 23)

    @Test
    fun everyoneMayPromiseWhatIsOpenPlusWhatTheyPromisedBefore() {
        val wish = wish(
            price = 130_00,
            claims = listOf(
                WishClaimDomain(userId = "you", amountMinor = 50_00),
                WishClaimDomain(userId = "sam", amountMinor = 40_00),
            ),
        )

        assertEquals(90_00, wish.openMinor(userId = "you"))
        assertEquals(40_00, wish.openMinor(userId = "marta"))
        assertTrue(wish.chippedIn)
    }

    @Test
    fun aPriceLoweredBelowWhatWasPromisedLeavesNothingOpen() {
        val claims = listOf(WishClaimDomain(userId = "sam", amountMinor = 40_00))

        assertEquals(0, wish(price = 30_00, claims = claims).openMinor(userId = "you"))
        assertEquals(0, wish(price = null, claims = claims).openMinor(userId = "you"))
    }

    @Test
    fun aLinkGetsTheStartABrowserNeeds() {
        val lamp = wish().copy(link = " ikea.com/lamp ")

        assertEquals("https://ikea.com/lamp", lamp.validated().link)
        val redirect = lamp.copy(link = "shop.com/go?url=https://ikea.com/lamp")
        assertEquals("https://shop.com/go?url=https://ikea.com/lamp", redirect.validated().link)
        assertEquals("http://a.pt", lamp.copy(link = "http://a.pt").validated().link)
        assertEquals("", lamp.copy(link = " ").validated().link)
        listOf("the blue one", "javascript://a.b").forEach { link ->
            assertFailsWith<WishlistsError.InvalidLink> { lamp.copy(link = link).validated() }
        }
    }

    @Test
    fun aWishTakenWholeIsTakenButNotShared() {
        val wish = wish(claims = listOf(WishClaimDomain(userId = "sam", amountMinor = null)))

        assertTrue(wish.taken)
        assertFalse(wish.chippedIn)
    }

    @Test
    fun newWishesAreFromThisWeekAndLeaveOutRemovedOnes() {
        val lists = WishlistsDomain(
            wishes = listOf(
                wish(createdOn = LocalDate(2026, 12, 22)),
                wish(createdOn = LocalDate(2026, 12, 22)).copy(removed = true),
                wish(createdOn = LocalDate(2026, 12, 1)),
            ),
        )

        assertEquals(1, lists.newWishCount(ownerId = "alex", today = today))
        assertEquals(2, lists.listedWishes(ownerId = "alex").size)
        // Whoever took the removed one still sees it, to know not to buy it.
        assertEquals(3, lists.openWishes(ownerId = "alex").size)
    }

    @Test
    fun theNextBirthdayIsTheClosestOfThoseAsked() {
        val lists = WishlistsDomain(
            profiles = listOf(
                WishlistProfileDomain(userId = "you", birthday = BirthdayDomain(12, 24)),
                WishlistProfileDomain(userId = "alex", birthday = BirthdayDomain(1, 15)),
                WishlistProfileDomain(userId = "sam", birthday = BirthdayDomain(5, 21)),
            ),
        )

        assertEquals(
            "alex" to LocalDate(2027, 1, 15),
            lists.nextBirthday(userIds = listOf("sam", "alex", "marta"), today = today),
        )
        assertNull(lists.nextBirthday(userIds = listOf("marta"), today = today))
    }

    private fun wish(
        price: Long? = null,
        createdOn: LocalDate? = null,
        claims: List<WishClaimDomain>? = emptyList(),
    ) =
        WishDomain(
            id = "wish",
            ownerId = "alex",
            title = "Boots",
            priceMinor = price,
            createdOn = createdOn,
            claims = claims,
        )
}
