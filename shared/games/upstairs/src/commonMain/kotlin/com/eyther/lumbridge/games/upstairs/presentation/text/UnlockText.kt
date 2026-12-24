package com.eyther.lumbridge.games.upstairs.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.upstairs.domain.model.GoalDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.number.WholeNumber
import com.eyther.lumbridge.games.upstairs.domain.number.wholeNumber
import org.jetbrains.compose.resources.stringResource

private const val TEN = 10

@Composable
internal fun unlockName(unlock: UnlockDomain): String {
    val name = unlock.charm?.words?.name ?: unlock.hero?.words?.name
    return name?.let { stringResource(it) }.orEmpty()
}

/** What has to be done for it. */
@Composable
internal fun goalText(unlock: UnlockDomain): String {
    // A score is counted in digits, and five of them start at ten thousand.
    val amount: WholeNumber = if (unlock.goal == GoalDomain.DIGITS_IN_ONE_HAND) {
        (1 until unlock.amount).fold(wholeNumber(1)) { score, _ -> score * TEN }
    } else {
        wholeNumber(unlock.amount)
    }
    return stringResource(unlock.goal.nameText, bigNumber(amount))
}
