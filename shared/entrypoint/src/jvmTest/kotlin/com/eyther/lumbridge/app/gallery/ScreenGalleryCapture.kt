package com.eyther.lumbridge.app.gallery

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.authentication.data.AuthenticationFixtureDataSource
import com.eyther.lumbridge.app.demo.LoomDemoApp
import com.eyther.lumbridge.app.demo.data.DemoHouseholdStore
import com.eyther.lumbridge.app.expenses.data.ExpenseFormFixtureViewModel
import com.eyther.lumbridge.app.expenses.data.ReceiptScanForm
import com.eyther.lumbridge.app.expenses.data.scannedReceipt
import com.eyther.lumbridge.app.household.data.HouseholdSetupFixtureDataSource
import com.eyther.lumbridge.app.navigation.AuthenticationHost
import com.eyther.lumbridge.app.navigation.HouseholdSetupHost
import com.eyther.lumbridge.app.testutil.awaitArticlePictures
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.di.applicationModules
import com.eyther.lumbridge.features.authentication.domain.datasource.AuthenticationDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.settings.data.local.ThemePreferences
import java.io.File
import java.util.Locale
import kotlin.test.Test
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/**
 * Captures every screen and main sheet at one phone size, in one theme, for design review. Each
 * theme is its own class, so the two run side by side.
 *
 * Runs only on request: `./gradlew :shared:entrypoint:jvmTest --tests '*ScreenGallery*'
 * -PloomGalleryCapture=true`, with `-PloomGalleryTours=dinner,savings` for only some. The images land in `build/screen-gallery/<theme>`.
 */
@OptIn(ExperimentalTestApi::class)
abstract class ScreenGalleryCapture(private val mode: ThemeMode) {

    private val enabled = System.getProperty("loom.gallery.capture") == "true"
    private val wanted = System.getProperty("loom.gallery.tours", "")
        .split(',')
        .filter { it.isNotBlank() }
    private val directory = File(System.getProperty("loom.gallery.dir", "build/screen-gallery"))

    @Test
    fun captureEveryScreen() {
        if (!enabled) return

        val original = Locale.getDefault()
        Locale.setDefault(Locale.UK)

        try {
            val failures = captureTheme(mode)

            check(failures.isEmpty()) { failures.joinToString(separator = "\n") }
        } finally {
            Locale.setDefault(original)
        }
    }

    /** Runs each tour on its own, so one broken route still leaves the other screens captured. */
    private fun captureTheme(mode: ThemeMode): List<String> {
        val tours = (householdTours + accessTours(mode)).filter { tour ->
            wanted.isEmpty() || wanted.any { it in tour.name }
        }

        return tours.mapNotNull { tour ->
            val result = runCatching { tour.run(mode) }

            result.exceptionOrNull()?.let { error ->
                "$mode ${tour.name}: ${error.message?.lineSequence()?.firstOrNull()}"
            }
        }
    }

    private class Tour(
        val name: String,
        val content: @Composable () -> Unit,
        val steps: SkikoComposeUiTest.(save: (name: String) -> Unit) -> Unit,
    )

    private fun Tour.run(mode: ThemeMode) {
        ThemePreferences.set(mode.name)

        // 390 x 844 dp at 2x, the size the design canvas uses for a phone.
        runSkikoComposeUiTest(size = Size(780f, 1688f), density = Density(2f)) {
            setContent { content() }
            steps { name -> save(mode, name) }
        }
    }

    private fun SkikoComposeUiTest.save(mode: ThemeMode, name: String) {
        LOADING_TAGS.forEach { tag ->
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithTag(tag).fetchSemanticsNodes().isEmpty()
            }
        }
        awaitArticlePictures()
        // Long enough for the tap's ripple and any selection animation to finish.
        mainClock.advanceTimeBy(SETTLE_MILLIS)
        waitForIdle()

        val folder = File(directory, mode.name.lowercase()).apply { mkdirs() }
        val image = Image.makeFromBitmap(captureToImage().asSkiaBitmap())
        val encoded = checkNotNull(image.encodeToData(EncodedImageFormat.PNG))

        File(folder, "$name.png").writeBytes(encoded.bytes)
    }

    private fun householdTour(
        name: String,
        steps: SkikoComposeUiTest.(save: (name: String) -> Unit) -> Unit,
    ) = Tour(
        name = name,
        content = { LoomDemoApp(showPreviewLabel = false) },
        steps = { save ->
            awaitLoadedDestination("home_content")
            awaitTag("article_picture")
            steps(save)
        },
    )

    private val receiptScan = ExpenseFormFixtureViewModel(initial = scannedReceipt())

    private val householdTours = listOf(
        householdTour("home") { save ->
            save("home")
            onNodeWithTag("home_content").performScrollToNode(hasTestTag("home_feed_preview"))
            save("home-scrolled")
        },
        householdTour("feed") { save ->
            onNodeWithText("All news").tap()
            awaitTag("feed_content")
            save("feed")
            onNodeWithTag("feed_menu").tap()
            onNodeWithText("News sources").tap()
            awaitTag("feed_subscriptions")
            save("feed-subscriptions")
        },
        householdTour("household-switch") { save ->
            onNodeWithTag("household_switch").tap()
            save("household-switch")
        },
        householdTour("shopping") { save ->
            open("shopping", "shopping_content")
            save("shopping")
            onNodeWithTag("edit_Avocados").tap()
            save("shopping-editing")
            onNodeWithTag("open_item_Avocados").tap()
            save("shopping-item")
            onNodeWithTag("item_actions").tap()
            save("shopping-item-menu")
        },
        householdTour("shopping-lists") { save ->
            open("shopping", "shopping_content")
            onNodeWithTag("shopping_new_list").tap()
            onNodeWithText("Name").performTextInput("Pharmacy")
            onNodeWithTag("save_shopping_list").tap()
            onNodeWithTag("shopping_actions").tap()
            onNodeWithText("Your lists").tap()
            save("shopping-lists")
        },
        householdTour("shopping-list-form") { save ->
            open("shopping", "shopping_content")
            onNodeWithTag("shopping_new_list").tap()
            save("shopping-list-form")
        },
        householdTour("shopping-favourites") { save ->
            open("shopping", "shopping_content")
            onNodeWithTag("edit_Avocados").tap()
            onNodeWithTag("open_item_Avocados").tap()
            onNodeWithTag("item_actions").tap()
            onNodeWithText("Add to favourites").tap()
            onNodeWithTag("shopping_favorites").performScrollTo().tap()
            save("shopping-favourites")
        },
        householdTour("money") { save ->
            open("money", "expenses_content")
            save("money")
            onNodeWithTag("see_balances").tap()
            save("balances")
            onNodeWithContentDescription("Back").tap()
            onNodeWithTag("settle_up").tap()
            save("settle-up")
            onAllNodesWithTag("record_payment").onFirst().tap()
            awaitTag("payment_form_content")
            save("payment-form")
        },
        householdTour("pay-back") { save ->
            open("money", "expenses_content")
            onNodeWithTag("settle_up").tap()
            onAllNodesWithTag("record_payment").onFirst().tap()
            awaitTag("payment_sender")
            pickMember(row = "payment_sender", name = "You")
            pickMember(row = "payment_recipient", name = "Alex")
            onNodeWithTag("pay_alex-iban").performScrollTo()
            save("pay-back")
            onNodeWithTag("pay_alex-iban").tap()
            save("pay-back-iban-copied")
        },
        householdTour("money-accounts") { save ->
            open("money", "expenses_content")
            onNodeWithTag("balances_actions").tap()
            onNodeWithText("All accounts").tap()
            save("money-accounts")
        },
        householdTour("money-search") { save ->
            open("money", "expenses_content")
            onNodeWithTag("search_expenses").tap()
            awaitTag("expense_search_field")
            save("money-search-start")
            onNodeWithTag("expense_search_field").performTextReplacement("alex")
            awaitText("Internet")
            save("money-search")
            onNodeWithTag("expense_search_field").performTextReplacement("sushi")
            awaitText("Nothing found")
            save("money-search-nothing")
        },
        householdTour("money-trip") { save ->
            open("money", "expenses_content")
            onNodeWithTag("account_chip_Porto weekend").tap()
            awaitText("Guesthouse")
            save("money-trip")
            onNodeWithTag("see_balances").tap()
            save("balances-trip")
        },
        householdTour("trip-form") { save ->
            open("money", "expenses_content")
            onNodeWithTag("expense_new_account").performScrollTo().tap()
            awaitTag("save_expense_account")
            save("trip-form")
        },
        householdTour("expense-details") { save ->
            open("money", "expenses_content")
            onNodeWithText("The weekly shop").tap()
            awaitTag("expense_details_content")
            save("expense-details")
        },
        householdTour("expense-form") { save ->
            open("money", "expenses_content")
            onNodeWithTag("add_expense").tap()
            awaitTag("expense_amount")
            save("expense-form-empty")
            onNodeWithTag("expense_recurring").performScrollTo()
            save("expense-form-rows")
            onNodeWithTag("expense_amount").performTextInput("48.00")
            onNodeWithTag("expense_title").performTextInput("Fish market dinner")
            save("expense-form")
            onNodeWithTag("split_method_pill").performScrollTo().tap()
            save("expense-split")
        },
        Tour(
            name = "expense-receipt",
            content = { ReceiptScanForm(viewModel = receiptScan, mode = mode) },
            steps = { save ->
                receiptScan.state.value = scannedReceipt(reading = true)
                awaitTag("receipt_reading")
                save("receipt-reading")
                receiptScan.state.value = scannedReceipt()
                awaitTag("receipt_ticks")
                save("receipt-filled")
                onNodeWithTag("receipt_ticks").tap()
                awaitTag("bought_items_close")
                save("receipt-ticks")
                onNodeWithTag("bought_items_close").tap()
                receiptScan.state.value = scannedReceipt(total = "")
                awaitText("This photo couldn’t be read", substring = true)
                save("receipt-no-total")
            },
        ),
        householdTour("recurring") { save ->
            open("money", "expenses_content")
            onNodeWithTag("money_bills").tap()
            awaitTag("recurring_bill_Internet")
            save("recurring")
            onNodeWithTag("recurring_bill_Internet").tap()
            awaitTag("save_recurring")
            save("recurring-form")
        },
        householdTour("tasks") { save ->
            open("plan", "tasks_content")
            save("tasks")
            onNodeWithTag("calendar_toggle").tap()
            save("plan-month")
            onNodeWithTag("calendar_toggle").tap()
            onNodeWithTag("plan_menu").tap()
            onNodeWithText("Select chores").tap()
            onNodeWithContentDescription("Water the plants").tap()
            save("tasks-selection")
            onNodeWithTag("tasks_selection_close").tap()
            onNodeWithText("Take the recycling out").tap()
            awaitTag("task_title")
            save("task-edit")
            onNodeWithTag("task_who").tap()
            save("task-who")
            onNodeWithTag("task_assignee_Alex").tap()
            onNodeWithText("Cancel").tap()
            onNodeWithTag("add_task").tap()
            awaitTag("task_title")
            onNodeWithTag("task_title").performTextInput("Clean the bathroom")
            save("task-form")
        },
        householdTour("house") { save ->
            open("house", "house_content")
            save("house")
            onNodeWithTag("house_invite").tap()
            awaitTag("active_invitation_code")
            save("house-invitation")
        },
        householdTour("dinner") { save ->
            openTile("dinner", "dinner_content")
            save("dinner")
            onNodeWithTag("dinner_content").performScrollToNode(hasTestTag("more_dinners"))
            save("dinner-more")
            onNodeWithTag("earlier_dinners").tap()
            awaitTag("dinner_days_content")
            save("dinner-earlier")
            onNodeWithContentDescription("Back").tap()
            awaitTag("later_dinners")
            onNodeWithTag("later_dinners").tap()
            awaitTag("dinner_days_content")
            save("dinner-later")
            onNodeWithTag("dinner_day_${today("Europe/Lisbon").plus(7, DateTimeUnit.DAY)}")
                .performScrollTo()
                .tap()
            awaitTag("save_plan")
            save("dinner-plan")
        },
        householdTour("dinner-meals") { save ->
            openTile("dinner", "dinner_content")
            onNodeWithTag("dinner_content").performScrollToNode(hasTestTag("all_meals"))
            onNodeWithTag("all_meals").tap()
            awaitTag("meals_content")
            save("dinner-meals")
            onNodeWithTag("meal_Bacalhau à Brás").performScrollTo().tap()
            awaitTag("meal_content")
            save("dinner-meal")
            onNodeWithTag("record_menu").tap()
            onNodeWithText("Edit").tap()
            awaitTag("meal_form_content")
            save("dinner-meal-form")
        },
        householdTour("savings") { save ->
            openTile("savings", "savings_content")
            save("savings")
            onNodeWithTag("goal_Japan trip").tap()
            awaitTag("savings_goal_content")
            save("savings-goal")
            onNodeWithText("birthday money", substring = true).tap()
            awaitTag("savings_entry_details")
            save("savings-entry")
            onNodeWithText("Close").tap()
            onNodeWithTag("goal_add_money").tap()
            awaitTag("savings_entry_form_content")
            save("savings-add")
        },
        householdTour("savings-form") { save ->
            openTile("savings", "savings_content")
            onNodeWithTag("add_goal").tap()
            awaitTag("savings_goal_form_content")
            save("savings-form")
        },
        householdTour("wishlists") { save ->
            openTile("wishlists", "wishlists_content")
            save("wishlists")
            onNodeWithTag("wishlist_Alex").tap()
            awaitTag("person_wishlist_content")
            save("wishlist-person")
            onNodeWithTag("wish_Hiking boots").tap()
            awaitTag("wish_content")
            save("wishlist-wish")
            onNodeWithTag("chip_in").tap()
            awaitTag("save_part")
            save("wishlist-chip-in")
        },
        householdTour("wishlists-mine") { save ->
            openTile("wishlists", "wishlists_content")
            onNodeWithTag("wishlist_Mine").tap()
            awaitTag("my_wishlist_content")
            save("wishlist-mine")
            onNodeWithTag("add_wish").tap()
            awaitTag("save_wish")
            save("wishlist-form")
        },
        householdTour("wishlists-ideas") { save ->
            openTile("wishlists", "wishlists_content")
            onNodeWithTag("ideas_Alex").tap()
            awaitTag("gift_ideas_content")
            save("wishlist-ideas")
        },
        householdTour("notes") { save ->
            openTile("notes", "notes_content")
            save("notes")
            onNodeWithTag("add_note").tap()
            awaitTag("save_note")
            save("notes-form")
        },
        householdTour("notes-news") { save ->
            open("house", "house_content")
            onNodeWithTag("house_content").performTouchInput { swipeUp() }
            save("house-news")
            onNodeWithText("See all").tap()
            save("notes-news")
        },
        householdTour("house-details") { save ->
            open("house", "house_content")
            onNodeWithTag("house_menu").tap()
            save("house-menu")
            onNodeWithText("Household details").tap()
            awaitLoadedDestination("household_details_content")
            save("house-details")
            onNodeWithTag("member_${DemoHouseholdStore.ALEX}").performScrollTo().tap()
            awaitTag("member_profile")
            onNodeWithTag("member_menu").tap()
            onNodeWithText("Remove").tap()
            save("member-remove")
        },
        householdTour("member-profile") { save ->
            open("house", "house_content")
            onNodeWithTag("house_person_${DemoHouseholdStore.ALEX}").tap()
            awaitTag("member_profile")
            save("member-profile")
            onNodeWithContentDescription("Back").tap()
            onNodeWithTag("house_person_${DemoHouseholdStore.SAM}").tap()
            awaitTag("member_no_payment")
            save("member-profile-empty")
        },
        householdTour("account") { save ->
            onNodeWithTag("open_my_account").tap()
            awaitLoadedDestination("account_content")
            save("account")
            onNodeWithTag("open_payment_options").performScrollTo().tap()
            awaitText("How should people pay you?")
            save("payment-options-empty")
            addPaymentOption(value = "912 345 678")
            addPaymentOption(value = "PT50 0002 0123 1234 5678 9015 4", name = "Joint account")
            addPaymentOption(value = "DE89 3704 0044 0532 0130 00", name = "Mine")
            save("payment-options")
            onNodeWithText("Joint account").tap()
            awaitTag("payment_option_value")
            save("payment-option-edit")
            onNodeWithTag("payment_option_value")
                .performTextReplacement("PT51 0002 0123 1234 5678 9015 4")
            onNodeWithTag("save_payment_option").tap()
            awaitText("Check your IBAN", substring = true)
            save("payment-option-error")
        },
        householdTour("admin") { save ->
            onNodeWithTag("open_my_account").tap()
            awaitLoadedDestination("account_content")
            onNodeWithTag("account_content").performScrollToNode(hasTestTag("open_admin"))
            onNodeWithTag("open_admin").tap()
            awaitTag("admin_numbers")
            save("admin-numbers")
            onNodeWithTag("admin_health_tab").tap()
            awaitTag("admin_health")
            save("admin-health")
        },
        householdTour("account-bottom") { save ->
            onNodeWithTag("open_my_account").tap()
            awaitLoadedDestination("account_content")
            onNodeWithTag("account_content").performScrollToNode(hasTestTag("sign_out"))
            save("account-scrolled")
            onNodeWithTag("sign_out").tap()
            save("account-sign-out")
        },
        householdTour("privacy-choices") { save ->
            onNodeWithTag("open_my_account").tap()
            awaitLoadedDestination("account_content")
            onNodeWithTag("account_content").performScrollToNode(hasTestTag("usage_data_settings"))
            onNodeWithTag("usage_data_settings").tap()
            awaitTag("usage_data_consent")
            save("privacy-choices")
        },
    )

    private fun accessTours(mode: ThemeMode) = listOf(
        accessTour(name = "sign-in", mode = mode, host = { AuthenticationHost(onOpenLegalDocument = {}) }) { save ->
            awaitText("Welcome home")
            save("sign-in")
            onNodeWithTag("auth_email").performTextInput("member@example.com")
            onNodeWithTag("login_use_password").performScrollTo().tap()
            awaitTag("password_submit")
            save("password")
            onNodeWithTag("password_new_account").tap()
            onNodeWithTag("auth_password").performTextInput("private password")
            onNodeWithTag("accept_terms").tap()
            save("register")
            onNodeWithTag("password_submit").performScrollTo().tap()
            awaitTag("verification_code")
            onNodeWithTag("verification_code").performTextInput("481")
            save("verify-email")
        },
        accessTour(name = "household-create", mode = mode, host = { SetupHost() }) { save ->
            awaitLoadedDestination("households_content")
            save("household-chooser")
            onNodeWithTag("open_create_household").performScrollTo().tap()
            onNodeWithTag("household_name").performTextInput("The little nest")
            save("household-create")
        },
        accessTour(name = "household-join", mode = mode, host = { SetupHost() }) { save ->
            awaitLoadedDestination("households_content")
            onNodeWithTag("open_join_household").performScrollTo().tap()
            onNodeWithTag("invitation_code").performTextInput("ABC 234")
            save("household-join")
        },
    )

    private fun accessTour(
        name: String,
        mode: ThemeMode,
        host: @Composable () -> Unit,
        steps: SkikoComposeUiTest.(save: (name: String) -> Unit) -> Unit,
    ): Tour {
        val graph = accessGraph()

        return Tour(
            name = name,
            content = {
                KoinIsolatedContext(context = graph) {
                    LoomTheme(mode = mode) {
                        Surface(Modifier.fillMaxSize()) { host() }
                    }
                }
            },
            steps = steps,
        )
    }

    @Composable
    private fun SetupHost() = HouseholdSetupHost(userId = "test-member", onSelect = {})

    private fun accessGraph(): KoinApplication = koinApplication {
        modules(applicationModules())
        modules(
            module {
                single<AuthenticationDataSource> { AuthenticationFixtureDataSource() }
                single<HouseholdDataSource> { HouseholdSetupFixtureDataSource() }
            },
        )
    }

    private fun SkikoComposeUiTest.open(tab: String, content: String) {
        onNodeWithTag("navigation_$tab").tap()
        awaitLoadedDestination(content)
    }

    private fun SkikoComposeUiTest.openTile(tile: String, content: String) {
        open("house", "house_content")
        onNodeWithTag("house_content").performScrollToNode(hasTestTag("house_$tile"))
        onNodeWithTag("house_$tile").tap()
        awaitLoadedDestination(content)
    }

    private fun SkikoComposeUiTest.awaitTag(tag: String) {
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
    }

    private fun SkikoComposeUiTest.addPaymentOption(value: String, name: String? = null) {
        onNodeWithTag("add_payment_option").tap()
        awaitTag("payment_option_value")
        onNodeWithTag("payment_option_value").performTextInput(value)
        name?.let { onNodeWithTag("payment_option_name").performTextInput(it) }
        onNodeWithTag("save_payment_option").tap()
        waitUntil(timeoutMillis = 5_000) {
            onAllNodesWithTag("save_payment_option").fetchSemanticsNodes().isEmpty()
        }
    }

    private fun SkikoComposeUiTest.pickMember(row: String, name: String) {
        onNodeWithTag(row).performScrollTo().tap()
        onNode(hasText(name) and hasAnyAncestor(hasTestTag("member_menu"))).tap()
    }

    private fun SkikoComposeUiTest.awaitText(text: String, substring: Boolean = false) {
        waitUntil(timeoutMillis = 10_000) {
            onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty()
        }
        waitForIdle()
    }

    /** A touch tap: a mouse click would leave a hover highlight on the captured screen. */
    private fun SemanticsNodeInteraction.tap() {
        performTouchInput { click() }
    }

    private companion object {
        val LOADING_TAGS = listOf("loading_rows", "loading_form", "refresh_skeleton")
        const val SETTLE_MILLIS = 1_000L
    }
}
