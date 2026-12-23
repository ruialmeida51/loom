package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eyther.lumbridge.core.presentation.components.drawing.HouseScene
import com.eyther.lumbridge.core.presentation.components.drawing.HouseSky
import com.eyther.lumbridge.core.presentation.resources.weekdayDateText
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_chores_left
import com.eyther.lumbridge.features.home.generated.resources.home_chores_none
import com.eyther.lumbridge.features.home.generated.resources.home_first_summary
import com.eyther.lumbridge.features.home.generated.resources.home_first_summary_two
import com.eyther.lumbridge.features.home.generated.resources.home_first_title
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_afternoon
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_evening
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_morning
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val HeroMinimumHeight = 176.dp

// Keeps the words clear of the house beside them and the hills below them.
private val HouseClearance = 120.dp
private val HillClearance = 60.dp

// From here the greeting can reach the corner where the sun or moon sits.
private const val LARGE_TEXT_SCALE = 1.25f

/**
 * The day at a glance: the sky follows the clock and [choresLeft] sums up what is due. A household
 * with [firstStepCount] things to set up is welcomed instead.
 */
@Composable
internal fun HomeHero(
    greeting: HomeGreetingUi,
    date: LocalDate,
    choresLeft: Int?,
    firstStepCount: Int,
    modifier: Modifier = Modifier,
) {
    val sky = if (greeting == HomeGreetingUi.EVENING) HouseSky.NIGHT else HouseSky.DAY
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = HeroMinimumHeight)
            .clip(MaterialTheme.shapes.extraLarge),
    ) {
        HouseScene(
            modifier = Modifier.matchParentSize(),
            sky = sky,
            showLights = LocalDensity.current.fontScale < LARGE_TEXT_SCALE,
        )
        Column(
            modifier = Modifier
                .padding(start = 18.dp, top = 14.dp, end = 18.dp, bottom = HillClearance)
                .testTag("home_greeting")
                .semantics(mergeDescendants = true) {},
        ) {
            Text(
                text = weekdayDateText(date),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = sky.ink,
            )
            Text(
                text = if (firstStepCount > 0) {
                    stringResource(Res.string.home_first_title)
                } else {
                    greetingText(greeting)
                },
                style = MaterialTheme.typography.displaySmall,
                color = sky.ink,
            )
            Text(
                modifier = Modifier.padding(end = HouseClearance),
                text = if (firstStepCount > 0) {
                    stringResource(
                        if (firstStepCount == 2) Res.string.home_first_summary_two
                        else Res.string.home_first_summary,
                    )
                } else {
                    choresText(choresLeft)
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = sky.ink,
            )
        }
    }
}

@Composable
private fun greetingText(greeting: HomeGreetingUi): String =
    stringResource(
        when (greeting) {
            HomeGreetingUi.MORNING -> Res.string.home_greeting_morning
            HomeGreetingUi.AFTERNOON -> Res.string.home_greeting_afternoon
            HomeGreetingUi.EVENING -> Res.string.home_greeting_evening
        },
    )

/** An unknown count keeps its line empty, so the card does not grow when it arrives. */
@Composable
private fun choresText(count: Int?): String =
    when (count) {
        null -> ""
        0 -> stringResource(Res.string.home_chores_none)
        else -> pluralStringResource(Res.plurals.home_chores_left, count, count)
    }
