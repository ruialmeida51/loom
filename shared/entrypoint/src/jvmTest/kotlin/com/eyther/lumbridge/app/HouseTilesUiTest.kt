package com.eyther.lumbridge.app

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteractionCollection
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import com.eyther.lumbridge.navigation.push.data.PendingPush
import kotlin.test.Test
import kotlin.test.assertNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

@OptIn(ExperimentalTestApi::class)
class HouseTilesUiTest {

    @Test
    fun dinnerFillsTheNextDaysAndSendsWhatIsMissingToTheList() =
        tileTest("dinner", "dinner_content") {
            onNodeWithText("Bacalhau à Brás").assertIsDisplayed()
            onNodeWithTag("fill_days").performClick()
            await { onAllNodesWithTag("fill_days").isGone() }
            onNodeWithText("Pick a meal").assertDoesNotExist()
            onNodeWithTag("dinner_content")
                .performScrollToNode(hasTestTag("add_dinner_needs"))
            onNodeWithTag("add_dinner_needs").performClick()
            await { onAllNodesWithTag("add_dinner_needs").isGone() }
        }

    @Test
    fun aFreeEveningGetsAnIdeaToTakeOrShuffle() = tileTest("dinner", "dinner_content") {
        onNodeWithTag("change_tonight").performClick()
        choose(row = "plan_kind", choice = "Nothing")
        onNodeWithTag("save_plan").performClick()
        awaitTag("cook_this")
        capture("dinner-idea")
        onNodeWithTag("shuffle_meal").performClick()
        onNodeWithTag("cook_this").performClick()
        awaitTag("tonight_recipe")

        onNodeWithTag("change_tonight").performClick()
        choose(row = "plan_kind", choice = "Leftovers")
        onNodeWithTag("save_plan").performClick()
        await { onAllNodesWithTag("tonight_recipe").isGone() }
        onNodeWithText("Leftovers").assertIsDisplayed()
        capture("dinner-leftovers")
    }

    @Test
    fun tonightsRecipeSaysWhatIsAtHome() = tileTest("dinner", "dinner_content") {
        onNodeWithTag("tonight_recipe").performClick()
        awaitLoadedDestination("meal_content")
        onNodeWithText("Add 3 to Groceries").assertIsDisplayed()
        onNodeWithTag("ingredient_onions").performClick()
        await { onAllNodesWithText("Add 2 to Groceries").isGone().not() }
    }

    @Test
    fun dinnersCanBeSeenFurtherBackAndPlannedFurtherAhead() =
        tileTest("dinner", "dinner_content") {
            val today = today("Europe/Lisbon")
            onNodeWithTag("dinner_content").performScrollToNode(hasTestTag("more_dinners"))
            onNodeWithTag("earlier_dinners").performClick()
            awaitLoadedDestination("dinner_days_content")
            onNodeWithText("Spaghetti bolognese").assertIsDisplayed()
            onNodeWithTag("next_week").assertIsNotEnabled()
            repeat(3) { onNodeWithTag("previous_week").performClick() }
            await { onAllNodesWithText("Bacalhau à Brás").isGone().not() }

            onNodeWithContentDescription("Back").performClick()
            awaitTag("more_dinners")
            onNodeWithTag("later_dinners").performClick()
            awaitLoadedDestination("dinner_days_content")
            onNodeWithTag("dinner_day_${today.plus(7, DateTimeUnit.DAY)}").performClick()
            awaitTag("save_plan")
        }

    @Test
    fun ownMealsJoinTheBook() = tileTest("dinner", "dinner_content") {
        onNodeWithTag("add_meal").performClick()
        awaitTag("meal_name")
        onNodeWithTag("save_meal").assertIsNotEnabled()
        onNodeWithTag("meal_name").performTextInput("Grandma’s feijoada")
        onNodeWithTag("save_meal").performClick()
        awaitTag("success_snackbar")
        // The message sits over the last row for the moment it takes to read it.
        await { onAllNodesWithTag("success_snackbar").isGone() }
        onNodeWithTag("dinner_content").performScrollToNode(hasTestTag("all_meals"))
        onNodeWithTag("all_meals").performClick()
        awaitLoadedDestination("meals_content")
        onNodeWithTag("meals_content").performScrollToNode(hasText("Grandma’s feijoada"))
        onNodeWithText("Grandma’s feijoada").assertIsDisplayed()
    }

    @Test
    fun moneyPutAsideCountsTowardsTheGoal() =
        tileTest("savings", "savings_content") {
            onNodeWithTag("goal_Japan trip").performClick()
            awaitLoadedDestination("savings_goal_content")
            onNodeWithTag("goal_add_money").performClick()
            awaitTag("savings_amount")
            onNodeWithTag("save_entry").assertIsNotEnabled()
            onNodeWithTag("savings_amount").performTextInput("60")
            onNodeWithTag("save_entry").performClick()
            awaitLoadedDestination("savings_goal_content")
            await { onAllNodesWithText("€1,300").isThere() }
        }

    @Test
    fun aGoalIsDeletedOnlyAfterAsking() = tileTest("savings", "savings_content") {
        onNodeWithTag("goal_New sofa").performClick()
        awaitLoadedDestination("savings_goal_content")
        onNodeWithTag("record_menu").performClick()
        onNodeWithText("Delete").performClick()
        onNodeWithTag("confirm_delete_savings").performClick()
        // The page it was on goes with it.
        awaitTag("savings_content")
        await { onAllNodesWithTag("goal_New sofa").isGone() }
    }

    @Test
    fun aSavingsEntryOpensAndIsDeletedFromItsOwnSheet() =
        tileTest("savings", "savings_content") {
            onNodeWithTag("goal_Japan trip").performClick()
            awaitLoadedDestination("savings_goal_content")
            val entry = hasText("birthday money", substring = true)
            onNodeWithTag("savings_goal_content").performScrollToNode(entry)
            onNode(entry).performClick()
            awaitTag("savings_entry_details")
            capture("savings-entry")
            deleteFromSheet()
            onNodeWithTag("confirm_delete_savings").performClick()
            await { onAllNodesWithTag("modal_sheet").isGone() }
            await { onAllNodes(entry).isGone() }
        }

    @Test
    fun moneyIsTakenOutFromTheDotsOfAGoal() = tileTest("savings", "savings_content") {
        onNodeWithTag("goal_Japan trip").performClick()
        awaitLoadedDestination("savings_goal_content")
        onNodeWithTag("record_menu").performClick()
        onNodeWithText("Take out").performClick()
        awaitTag("savings_amount")
    }

    @Test
    fun aWishIsTakenAndGivenBack() = tileTest("wishlists", "wishlists_content") {
        onNodeWithTag("wishlist_Alex").performClick()
        awaitLoadedDestination("person_wishlist_content")
        onNodeWithTag("take_Pottery class").performClick()
        awaitTag("release_Pottery class")
        onNodeWithTag("release_Pottery class").performClick()
        awaitTag("take_Pottery class")
    }

    @Test
    fun nobodyPromisesMoreThanThePresentCosts() = tileTest("wishlists", "wishlists_content") {
        onNodeWithTag("wishlist_Alex").performClick()
        awaitLoadedDestination("person_wishlist_content")
        onNodeWithTag("wish_Hiking boots").performClick()
        awaitTag("chip_in")
        onNodeWithTag("chip_in").performClick()
        awaitTag("part_amount")
        onNodeWithTag("part_amount").performTextReplacement("90.01")
        onNodeWithTag("save_part").performClick()
        await { onAllNodesWithText("That’s more than what is still missing.").isThere() }
        onNodeWithTag("part_amount").performTextReplacement("90.00")
        onNodeWithTag("save_part").performClick()
        await { onAllNodesWithText("€130").isThere() }
        // The message sits over the button for the moment it takes to read it.
        await { onAllNodesWithTag("success_snackbar").isThere() }
        await { onAllNodesWithTag("success_snackbar").isGone() }
        onNodeWithTag("chip_in").performClick()
        awaitTag("part_menu")
        onNodeWithTag("part_menu").performClick()
        onNodeWithText("Take my part back").performClick()
        await { onAllNodesWithTag("modal_sheet").isGone() }
        await { onAllNodesWithText("€130").isGone() }
    }

    @Test
    fun myOwnListNeverLetsOnThatAnythingWasTaken() = tileTest("wishlists", "wishlists_content") {
        onNodeWithTag("wishlist_Mine").performClick()
        awaitLoadedDestination("my_wishlist_content")
        // Alex is already getting this one, which only the others may know.
        onNodeWithTag("wish_Good umbrella").assert(!hasText("Alex", substring = true))
        onNodeWithTag("add_wish").performClick()
        awaitTag("wish_title")
        onNodeWithTag("wish_title").performTextInput("Slippers")
        onNodeWithTag("save_wish").performClick()
        await { onAllNodesWithText("Slippers").isThere() }
        onNodeWithText("I’ll get it").assertDoesNotExist()
        onNodeWithTag("wish_Slippers").performClick()
        deleteFromSheet()
        onNodeWithTag("confirm_delete_wish").performClick()
        await { onAllNodesWithText("Slippers").isGone() }
    }

    @Test
    fun aGiftIdeaIsAddedAndDeleted() = tileTest("wishlists", "wishlists_content") {
        onNodeWithTag("ideas_Alex").performScrollTo().performClick()
        awaitLoadedDestination("gift_ideas_content")
        onNodeWithTag("add_idea").performClick()
        awaitTag("idea_title")
        onNodeWithTag("idea_title").performTextInput("Telescope")
        onNodeWithTag("save_idea").performClick()
        await { onAllNodesWithTag("idea_Telescope").isThere() }
        onNodeWithTag("idea_Telescope").performClick()
        deleteFromSheet()
        onNodeWithTag("confirm_delete_idea").performClick()
        await { onAllNodesWithTag("idea_Telescope").isGone() }
    }

    @Test
    fun aNoteIsWrittenChangedAndDeleted() = tileTest("notes", "notes_content") {
        onNodeWithTag("add_note").performClick()
        awaitTag("note_title")
        onNodeWithTag("save_note").assertIsNotEnabled()
        choose(row = "note_kind", choice = "Contact")
        awaitTag("note_value")
        onNodeWithTag("note_title").performTextInput("Boiler")
        onNodeWithTag("save_note").performClick()
        await { onAllNodesWithTag("modal_sheet").isGone() }
        onNodeWithTag("notes_content").performScrollToNode(hasText("Boiler"))
        onNodeWithText("Boiler").performClick()
        deleteFromSheet()
        onNodeWithTag("confirm_delete_note").performClick()
        await { onAllNodesWithTag("modal_sheet").isGone() }
        await { onAllNodesWithText("Boiler").isGone() }
    }

    @Test
    fun homeOpensTonightsDinnerInHouse() = runSkikoComposeUiTest(size = PHONE) {
        startApp()
        onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_next_dinner"))
        onNodeWithTag("home_next_dinner").performClick()
        awaitTag("dinner_content")
        onNodeWithContentDescription("Back").performClick()
        awaitTag("house_content")
        // Asked for once: coming back to House must not open it again.
        onNodeWithTag("navigation_home").performClick()
        awaitTag("home_content")
        onNodeWithTag("navigation_house").performClick()
        awaitTag("house_content")
        onNodeWithTag("dinner_content").assertDoesNotExist()
    }

    @Test
    fun aSavingsReminderOpensTheGoals() = runSkikoComposeUiTest(size = PHONE) {
        startApp()
        PendingPush.open(
            householdId = DemoHouseholdStore.households.first().id,
            route = "savings",
        )
        awaitTag("savings_content")
        assertNull(PendingPush.destination.value)
    }

    @Test
    fun theTilesHoldUpOnANarrowPhoneWithLargeText() =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.3f)) {
            startApp()
            onNodeWithTag("navigation_house").performClick()
            awaitLoadedDestination("house_content")
            onNodeWithTag("house_content").performScrollToNode(hasTestTag("house_notes"))
            onNodeWithTag("house_notes").assertIsDisplayed()
            capture("house-tiles-narrow")
        }

    private fun tileTest(
        tile: String,
        content: String,
        steps: SkikoComposeUiTest.() -> Unit,
    ) = runSkikoComposeUiTest(size = PHONE) {
        startApp()
        onNodeWithTag("navigation_house").performClick()
        awaitLoadedDestination("house_content")
        onNodeWithTag("house_content").performScrollToNode(hasTestTag("house_$tile"))
        onNodeWithTag("house_$tile").performClick()
        awaitLoadedDestination(content)
        steps()
    }

    private fun SkikoComposeUiTest.startApp() {
        ThemePreferences.set("LIGHT")
        setContent { LoomDemoApp() }
        awaitLoadedDestination("home_content")
    }

    /** Picks [choice] from the menu of a form's [row]. */
    private fun SkikoComposeUiTest.choose(row: String, choice: String) {
        awaitTag(row)
        onNodeWithTag(row).performClick()
        onNode(hasText(choice) and hasAnyAncestor(hasTestTag("${row}_menu"))).performClick()
    }

    /** Delete, from the dots of the sheet that is open. */
    private fun SkikoComposeUiTest.deleteFromSheet() {
        val dots = hasTestTag("record_menu") and hasAnyAncestor(hasTestTag("modal_sheet"))
        await { onAllNodes(dots).isThere() }
        onNode(dots).performClick()
        onNodeWithText("Delete").performClick()
    }

    private fun SkikoComposeUiTest.awaitTag(tag: String) = await { onAllNodesWithTag(tag).isThere() }

    private fun SkikoComposeUiTest.await(condition: () -> Boolean) {
        waitUntil(timeoutMillis = 5_000, condition = condition)
        waitForIdle()
    }

    private fun SemanticsNodeInteractionCollection.isThere(): Boolean =
        fetchSemanticsNodes().isNotEmpty()

    private fun SemanticsNodeInteractionCollection.isGone(): Boolean =
        fetchSemanticsNodes().isEmpty()

    private companion object {
        val PHONE = Size(440f, 900f)
    }
}
