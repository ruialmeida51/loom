package com.eyther.lumbridge.app.household

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import com.eyther.lumbridge.app.authentication.data.AuthenticationFixtureDataSource
import com.eyther.lumbridge.app.household.data.HouseholdSetupFixtureDataSource
import com.eyther.lumbridge.app.navigation.AuthenticationHost
import com.eyther.lumbridge.app.navigation.HouseholdSetupHost
import com.eyther.lumbridge.app.testutil.awaitLoadedDestination
import com.eyther.lumbridge.app.testutil.capture
import com.eyther.lumbridge.core.presentation.theme.LoomTheme
import com.eyther.lumbridge.core.presentation.theme.ThemeMode
import com.eyther.lumbridge.di.applicationModules
import com.eyther.lumbridge.features.authentication.domain.datasource.AuthenticationDataSource
import com.eyther.lumbridge.features.household.domain.datasource.HouseholdDataSource
import com.eyther.lumbridge.features.settings.domain.model.NotificationPermissionDomain
import com.eyther.lumbridge.features.settings.presentation.components.bottomsheet.NotificationsPrimeBottomSheet
import kotlin.test.Test
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/** Every step before the first household, on a narrow phone with large text. */
@OptIn(ExperimentalTestApi::class)
class GettingInScreenshotsTest {

    @Test
    fun signingInKeepsEveryActionInReach() =
        narrow(content = { AuthenticationHost(onOpenLegalDocument = {}) }) {
            onNodeWithTag("auth_email").performTextInput("member@example.com")
            capture("getting-in-welcome-narrow")
            onNodeWithTag("login_use_password").performScrollTo().performClick()
            onNodeWithTag("password_new_account").performClick()
            onNodeWithTag("auth_password").performTextInput("private password")
            onNodeWithTag("accept_terms").performScrollTo().performClick()
            capture("getting-in-password-narrow")
            onNodeWithTag("password_submit").performScrollTo().performClick()
            waitForIdle()
            onNodeWithTag("verification_code").performTextInput("481")
            capture("getting-in-code-narrow")
        }

    @Test
    fun theFirstHomeAndTheChooserOfferTheSameTwoWaysIn() =
        narrow(content = { HouseholdSetupHost(userId = "member", onSelect = {}) }) {
            awaitLoadedDestination("households_content")
            capture("getting-in-first-home-narrow")
            onNodeWithTag("open_join_household").performScrollTo().performClick()
            onNodeWithTag("invitation_code").performTextInput("abc 234")
            capture("getting-in-join-narrow")
            onNodeWithTag("join_household_submit").performClick()
            waitForIdle()
            awaitLoadedDestination("households_content")
            onNodeWithTag("household_choice_Joined home").assertIsDisplayed()
            onNodeWithTag("open_create_household").performScrollTo().assertIsDisplayed()
            capture("getting-in-chooser-narrow")
        }

    @Test
    fun theNotificationQuestionFitsWithBothAnswers() =
        narrow(
            content = {
                NotificationsPrimeBottomSheet(
                    permission = NotificationPermissionDomain.NOT_REQUESTED,
                    busy = false,
                    error = null,
                    onEnable = {},
                    onNotNow = {},
                )
            },
        ) {
            onNodeWithTag("notifications_enable").assertIsDisplayed()
            capture("getting-in-notifications-narrow")
        }

    private fun narrow(
        content: @Composable () -> Unit,
        steps: SkikoComposeUiTest.() -> Unit,
    ) =
        runSkikoComposeUiTest(size = Size(360f, 740f), density = Density(1f, fontScale = 1.3f)) {
            val graph = koinApplication {
                modules(applicationModules())
                modules(
                    module {
                        single<AuthenticationDataSource> { AuthenticationFixtureDataSource() }
                        single<HouseholdDataSource> { HouseholdSetupFixtureDataSource() }
                    },
                )
            }
            try {
                setContent {
                    KoinIsolatedContext(context = graph) {
                        LoomTheme(mode = ThemeMode.LIGHT) { Surface { content() } }
                    }
                }
                steps()
            } finally {
                graph.close()
            }
        }
}
