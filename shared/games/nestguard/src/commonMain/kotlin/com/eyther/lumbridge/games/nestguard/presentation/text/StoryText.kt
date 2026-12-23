package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.BossDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.generated.resources.Res
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_boss_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_boss_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_boss_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_boss_4
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_clean_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_clean_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_clean_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_start_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_attic_start_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_kitchen_boss_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_kitchen_boss_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_kitchen_boss_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_kitchen_clean_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_kitchen_clean_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_boss_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_boss_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_boss_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_clean_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_clean_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_start_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_living_room_start_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_opening_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_opening_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_opening_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_opening_4
import com.eyther.lumbridge.games.nestguard.generated.resources.story_opening_5
import com.eyther.lumbridge.games.nestguard.generated.resources.story_opening_6
import com.eyther.lumbridge.games.nestguard.generated.resources.story_spring_clean_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_spring_clean_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_spring_clean_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_spring_clean_4
import com.eyther.lumbridge.games.nestguard.generated.resources.story_stairs_1
import com.eyther.lumbridge.games.nestguard.generated.resources.story_stairs_2
import com.eyther.lumbridge.games.nestguard.generated.resources.story_stairs_3
import com.eyther.lumbridge.games.nestguard.generated.resources.story_stairs_4
import com.eyther.lumbridge.games.nestguard.generated.resources.story_stairs_5
import com.eyther.lumbridge.games.nestguard.generated.resources.story_stairs_6

// The whole story, a scene at a time.
internal val StorySceneDomain.lines: List<StoryLine>
    get() = when (this) {
        StorySceneDomain.OPENING -> listOf(
            StoryLine(text = Res.string.story_opening_1, hero = HeroDomain.MOSS),
            StoryLine(text = Res.string.story_opening_2, boss = BossDomain.DUKE),
            StoryLine(text = Res.string.story_opening_3, hero = HeroDomain.MOSS),
            StoryLine(text = Res.string.story_opening_4, boss = BossDomain.DUKE),
            StoryLine(text = Res.string.story_opening_5, hero = HeroDomain.PIP),
            StoryLine(text = Res.string.story_opening_6, hero = HeroDomain.MOSS),
        )
        StorySceneDomain.KITCHEN_BOSS -> listOf(
            StoryLine(text = Res.string.story_kitchen_boss_1, boss = BossDomain.BIG_BUN),
            StoryLine(text = Res.string.story_kitchen_boss_2, hero = HeroDomain.PIP),
            StoryLine(text = Res.string.story_kitchen_boss_3, hero = HeroDomain.BRAM),
        )
        StorySceneDomain.KITCHEN_CLEAN -> listOf(
            StoryLine(text = Res.string.story_kitchen_clean_1, boss = BossDomain.BIG_BUN),
            StoryLine(text = Res.string.story_kitchen_clean_2, boss = BossDomain.DUKE),
        )
        StorySceneDomain.LIVING_ROOM_START -> listOf(
            StoryLine(text = Res.string.story_living_room_start_1, hero = HeroDomain.WICK),
            StoryLine(text = Res.string.story_living_room_start_2, hero = HeroDomain.BRAM),
        )
        StorySceneDomain.LIVING_ROOM_BOSS -> listOf(
            StoryLine(text = Res.string.story_living_room_boss_1, boss = BossDomain.LEFT_SOCK),
            StoryLine(text = Res.string.story_living_room_boss_2, hero = HeroDomain.PIP),
            StoryLine(text = Res.string.story_living_room_boss_3, hero = HeroDomain.MOSS),
        )
        StorySceneDomain.LIVING_ROOM_CLEAN -> listOf(
            StoryLine(text = Res.string.story_living_room_clean_1, boss = BossDomain.LEFT_SOCK),
            StoryLine(text = Res.string.story_living_room_clean_2, hero = HeroDomain.MOSS),
        )
        StorySceneDomain.ATTIC_START -> listOf(
            StoryLine(text = Res.string.story_attic_start_1, boss = BossDomain.DUKE),
            StoryLine(text = Res.string.story_attic_start_2, hero = HeroDomain.BRAM),
        )
        StorySceneDomain.ATTIC_BOSS -> listOf(
            StoryLine(text = Res.string.story_attic_boss_1, boss = BossDomain.DUKE),
            StoryLine(text = Res.string.story_attic_boss_2, hero = HeroDomain.PIP),
            StoryLine(text = Res.string.story_attic_boss_3, boss = BossDomain.DUKE),
            StoryLine(text = Res.string.story_attic_boss_4, boss = BossDomain.DUKE),
        )
        StorySceneDomain.ATTIC_CLEAN -> listOf(
            StoryLine(
                text = Res.string.story_attic_clean_1,
                boss = BossDomain.DUKE,
                asleep = true,
            ),
            StoryLine(text = Res.string.story_attic_clean_2, hero = HeroDomain.WICK),
            StoryLine(text = Res.string.story_attic_clean_3, hero = HeroDomain.BRAM),
        )
        StorySceneDomain.STAIRS -> listOf(
            StoryLine(text = Res.string.story_stairs_1, hero = HeroDomain.WICK),
            StoryLine(text = Res.string.story_stairs_2, hero = HeroDomain.BRAM),
            StoryLine(text = Res.string.story_stairs_3, hero = HeroDomain.WICK),
            StoryLine(text = Res.string.story_stairs_4, hero = HeroDomain.BRAM),
            StoryLine(text = Res.string.story_stairs_5, boss = BossDomain.DUKE, asleep = true),
            StoryLine(text = Res.string.story_stairs_6, hero = HeroDomain.PIP),
        )
        StorySceneDomain.SPRING_CLEAN -> listOf(
            StoryLine(text = Res.string.story_spring_clean_1, boss = BossDomain.DUKE),
            StoryLine(text = Res.string.story_spring_clean_2, hero = HeroDomain.MOSS),
            StoryLine(text = Res.string.story_spring_clean_3, hero = HeroDomain.PIP),
            StoryLine(text = Res.string.story_spring_clean_4, hero = HeroDomain.MOSS),
        )
    }
