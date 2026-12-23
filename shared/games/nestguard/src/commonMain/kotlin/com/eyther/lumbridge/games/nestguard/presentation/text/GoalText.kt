package com.eyther.lumbridge.games.nestguard.presentation.text

import androidx.compose.runtime.Composable
import com.eyther.lumbridge.games.nestguard.domain.model.GoalDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_boss
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_floor
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_floor_best
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_helper_climb
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_helper_room
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_learn
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_level
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_new_best
import com.eyther.lumbridge.games.nestguard.generated.resources.goal_try_on
import org.jetbrains.compose.resources.stringResource

/** The one thing worth doing next, in words. */
@Composable
internal fun GoalDomain.text(): String = when (this) {
    is GoalDomain.PickHelper -> stringResource(
        if (climbing) Res.string.goal_helper_climb else Res.string.goal_helper_room,
    )
    is GoalDomain.TryOn ->
        stringResource(Res.string.goal_try_on, stringResource(gear.nameText))
    is GoalDomain.LearnTrick ->
        stringResource(Res.string.goal_learn, stringResource(hero.nameText))
    is GoalDomain.ReachLevel ->
        stringResource(Res.string.goal_level, stringResource(hero.nameText), level)
    is GoalDomain.BeatBoss ->
        stringResource(Res.string.goal_boss, stringResource(boss.nameText))
    is GoalDomain.ReachFloor -> if (best == 0) {
        stringResource(Res.string.goal_floor, floor)
    } else {
        stringResource(Res.string.goal_floor_best, floor, best)
    }
    is GoalDomain.NewBestFloor -> stringResource(Res.string.goal_new_best)
}
