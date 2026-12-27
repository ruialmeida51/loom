package com.eyther.lumbridge.app

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick

/** Shows one person's plan, or everyone's with "no_person". */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.choosePerson(name: String) {
    onNodeWithTag("plan_people").performClick()
    onNodeWithTag("plan_person_$name").performClick()
}

/** Starts choosing chores from Plan's own dots, with none chosen yet. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.startSelecting() {
    onNodeWithTag("plan_menu").performClick()
    onNodeWithText("Select chores").performClick()
}
