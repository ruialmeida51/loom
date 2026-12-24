package com.eyther.lumbridge.games.nestguard.presentation.text

import com.eyther.lumbridge.games.nestguard.domain.model.DustDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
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
            StoryLine(text = Res.string.story_opening_1, helper = HelperDomain.MOSS),
            StoryLine(text = Res.string.story_opening_2, boss = DustDomain.DUKE),
            StoryLine(text = Res.string.story_opening_3, helper = HelperDomain.MOSS),
            StoryLine(text = Res.string.story_opening_4, boss = DustDomain.DUKE),
            StoryLine(text = Res.string.story_opening_5, helper = HelperDomain.PIP),
            StoryLine(text = Res.string.story_opening_6, helper = HelperDomain.MOSS),
        )
        StorySceneDomain.KITCHEN_BOSS -> listOf(
            StoryLine(text = Res.string.story_kitchen_boss_1, boss = DustDomain.BIG_BUN),
            StoryLine(text = Res.string.story_kitchen_boss_2, helper = HelperDomain.PIP),
            StoryLine(text = Res.string.story_kitchen_boss_3, helper = HelperDomain.BRAM),
        )
        StorySceneDomain.KITCHEN_CLEAN -> listOf(
            StoryLine(text = Res.string.story_kitchen_clean_1, boss = DustDomain.BIG_BUN),
            StoryLine(text = Res.string.story_kitchen_clean_2, boss = DustDomain.DUKE),
        )
        StorySceneDomain.LIVING_ROOM_START -> listOf(
            StoryLine(text = Res.string.story_living_room_start_1, helper = HelperDomain.WICK),
            StoryLine(text = Res.string.story_living_room_start_2, helper = HelperDomain.BRAM),
        )
        StorySceneDomain.LIVING_ROOM_BOSS -> listOf(
            StoryLine(text = Res.string.story_living_room_boss_1, boss = DustDomain.LEFT_SOCK),
            StoryLine(text = Res.string.story_living_room_boss_2, helper = HelperDomain.PIP),
            StoryLine(text = Res.string.story_living_room_boss_3, helper = HelperDomain.MOSS),
        )
        StorySceneDomain.LIVING_ROOM_CLEAN -> listOf(
            StoryLine(text = Res.string.story_living_room_clean_1, boss = DustDomain.LEFT_SOCK),
            StoryLine(text = Res.string.story_living_room_clean_2, helper = HelperDomain.MOSS),
        )
        StorySceneDomain.ATTIC_START -> listOf(
            StoryLine(text = Res.string.story_attic_start_1, boss = DustDomain.DUKE),
            StoryLine(text = Res.string.story_attic_start_2, helper = HelperDomain.BRAM),
        )
        StorySceneDomain.ATTIC_BOSS -> listOf(
            StoryLine(text = Res.string.story_attic_boss_1, boss = DustDomain.DUKE),
            StoryLine(text = Res.string.story_attic_boss_2, helper = HelperDomain.PIP),
            StoryLine(text = Res.string.story_attic_boss_3, boss = DustDomain.DUKE),
            StoryLine(text = Res.string.story_attic_boss_4, boss = DustDomain.DUKE),
        )
        StorySceneDomain.ATTIC_CLEAN -> listOf(
            StoryLine(
                text = Res.string.story_attic_clean_1,
                boss = DustDomain.DUKE,
                asleep = true,
            ),
            StoryLine(text = Res.string.story_attic_clean_2, helper = HelperDomain.WICK),
            StoryLine(text = Res.string.story_attic_clean_3, helper = HelperDomain.BRAM),
        )
        StorySceneDomain.STAIRS -> listOf(
            StoryLine(text = Res.string.story_stairs_1, helper = HelperDomain.WICK),
            StoryLine(text = Res.string.story_stairs_2, helper = HelperDomain.BRAM),
            StoryLine(text = Res.string.story_stairs_3, helper = HelperDomain.WICK),
            StoryLine(text = Res.string.story_stairs_4, helper = HelperDomain.BRAM),
            StoryLine(text = Res.string.story_stairs_5, boss = DustDomain.DUKE, asleep = true),
            StoryLine(text = Res.string.story_stairs_6, helper = HelperDomain.PIP),
        )
    }
