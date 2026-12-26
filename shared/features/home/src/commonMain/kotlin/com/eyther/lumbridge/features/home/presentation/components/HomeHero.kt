package com.eyther.lumbridge.features.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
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
import com.eyther.lumbridge.core.presentation.theme.LoomSpacing
import com.eyther.lumbridge.features.home.generated.resources.Res
import com.eyther.lumbridge.features.home.generated.resources.home_first_summary
import com.eyther.lumbridge.features.home.generated.resources.home_first_summary_two
import com.eyther.lumbridge.features.home.generated.resources.home_first_title
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_afternoon
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_evening
import com.eyther.lumbridge.features.home.generated.resources.home_greeting_morning
import com.eyther.lumbridge.features.home.presentation.model.HomeGreetingUi
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val HeroMinimumHeight = 112.dp
private val HeroInset = 18.dp

// The words stand beside the house, or above it once the text is too large for that.
private val HouseClearance = 138.dp
private val HouseHeadroom = 88.dp
private const val LARGE_TEXT_SCALE = 1.25f

/**
 * A short hello under a sky that follows the clock. A household with [firstStepCount] things to
 * set up is welcomed instead.
 */
@Composable
internal fun HomeHero(
    greeting: HomeGreetingUi,
    date: LocalDate,
    firstStepCount: Int,
    modifier: Modifier = Modifier,
) {
    val sky = if (greeting == HomeGreetingUi.EVENING) HouseSky.NIGHT else HouseSky.DAY
    val largeText = LocalDensity.current.fontScale >= LARGE_TEXT_SCALE
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = HeroMinimumHeight)
            .clip(MaterialTheme.shapes.extraLarge),
    ) {
        HouseScene(
            modifier = Modifier.matchParentSize(),
            sky = sky,
            showLights = !largeText,
        )
        Column(
            modifier = Modifier
                .padding(
                    start = HeroInset,
                    top = HeroInset,
                    end = if (largeText) HeroInset else HouseClearance,
                    bottom = if (largeText) HouseHeadroom else HeroInset,
                )
                .testTag("home_greeting")
                .semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(LoomSpacing.extraSmall),
        ) {
            Text(
                text = if (firstStepCount > 0) {
                    stringResource(Res.string.home_first_title)
                } else {
                    greetingText(greeting)
                },
                style = MaterialTheme.typography.headlineSmall,
                color = sky.ink,
            )
            Text(
                text = when (firstStepCount) {
                    0 -> weekdayDateText(date)
                    2 -> stringResource(Res.string.home_first_summary_two)
                    else -> stringResource(Res.string.home_first_summary)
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
