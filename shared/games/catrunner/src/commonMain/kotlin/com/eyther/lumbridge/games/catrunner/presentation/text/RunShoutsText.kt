package com.eyther.lumbridge.games.catrunner.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.catrunner.domain.model.LootDomain
import com.eyther.lumbridge.games.catrunner.domain.model.level.LessonDomain
import com.eyther.lumbridge.games.catrunner.generated.resources.Res
import com.eyther.lumbridge.games.catrunner.generated.resources.carry_on
import com.eyther.lumbridge.games.catrunner.generated.resources.chase_lines
import com.eyther.lumbridge.games.catrunner.generated.resources.lesson_dash
import com.eyther.lumbridge.games.catrunner.generated.resources.lesson_hold
import com.eyther.lumbridge.games.catrunner.generated.resources.lesson_slam
import com.eyther.lumbridge.games.catrunner.generated.resources.lesson_slide
import com.eyther.lumbridge.games.catrunner.generated.resources.lesson_tap
import com.eyther.lumbridge.games.catrunner.generated.resources.level
import com.eyther.lumbridge.games.catrunner.generated.resources.secret
import com.eyther.lumbridge.games.catrunner.generated.resources.tap_to_start
import com.eyther.lumbridge.games.catrunner.presentation.board.RunShouts
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun runShouts(level: Int): RunShouts = RunShouts(
    lessons = mapOf(
        LessonDomain.TAP to stringResource(Res.string.lesson_tap),
        LessonDomain.HOLD to stringResource(Res.string.lesson_hold),
        LessonDomain.SLIDE to stringResource(Res.string.lesson_slide),
        LessonDomain.DASH to stringResource(Res.string.lesson_dash),
        LessonDomain.SLAM to stringResource(Res.string.lesson_slam),
    ),
    loot = LootDomain.entries.associateWith { stringResource(it.nameText) },
    chases = stringArrayResource(Res.array.chase_lines),
    level = stringResource(Res.string.level, level),
    secret = stringResource(Res.string.secret),
    start = stringResource(Res.string.tap_to_start),
    carryOn = stringResource(Res.string.carry_on),
)
