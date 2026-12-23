package com.eyther.lumbridge.games.nestguard.domain.battle

import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.nestguard.domain.NestTuning
import com.eyther.lumbridge.games.nestguard.domain.model.ClimbDomain
import com.eyther.lumbridge.games.nestguard.domain.model.GearDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HelperDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HeroDomain
import com.eyther.lumbridge.games.nestguard.domain.model.HouseFixDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestNewsDomain
import com.eyther.lumbridge.games.nestguard.domain.model.NestProgressDomain
import com.eyther.lumbridge.games.nestguard.domain.model.RoomDomain
import com.eyther.lumbridge.games.nestguard.domain.model.StorySceneDomain
import com.eyther.lumbridge.games.nestguard.domain.model.TwistDomain
import kotlin.math.roundToInt

/** How the house changes: rooms won and lost, floors climbed, and what comes next. */
internal object NestStory {
    private const val OFFERED = 3

    fun won(progress: NestProgressDomain, rules: NestRules, dice: Dice): NestStep {
        val paid = progress.copy(
            buttons = progress.buttons +
                (NestTuning.BUTTONS_PER_WAVE * rules.buttonWorth).roundToInt(),
        )
        val climb = progress.climb
        return if (climb != null && climb.climbing) {
            floorWon(progress = paid, climb = climb, dice = dice)
        } else {
            waveWon(progress = paid, dice = dice)
        }
    }

    fun lost(progress: NestProgressDomain): NestStep {
        val climb = progress.climb
        if (climb != null && climb.climbing) {
            val tens = (climb.floor - 1) / NestTuning.FLOORS_PER_LANDING
            val lowest = tens * NestTuning.FLOORS_PER_LANDING + 1
            val floor = (climb.floor - 1).coerceAtLeast(lowest)
            return NestStep(
                progress = progress.copy(climb = climb.copy(floor = floor)),
                news = listOf(NestNewsDomain.FloorLost(floor)),
            )
        }
        val wave = (progress.wave - 1).coerceAtLeast(1)
        return NestStep(
            progress = progress.copy(wave = wave),
            news = listOf(NestNewsDomain.WaveLost(wave)),
        )
    }

    /** Mends one thing and opens the next room. */
    fun mended(progress: NestProgressDomain, fix: HouseFixDomain): NestProgressDomain {
        val clean = progress.copy(
            fixes = progress.fixes + fix,
            choosingFix = false,
            helpers = emptyList(),
            offer = emptyList(),
        )
        return when (progress.room) {
            RoomDomain.KITCHEN -> clean.copy(
                room = RoomDomain.LIVING_ROOM,
                wave = 1,
                scene = StorySceneDomain.LIVING_ROOM_START,
            )
            RoomDomain.LIVING_ROOM -> clean.copy(
                room = RoomDomain.ATTIC,
                wave = 1,
                scene = StorySceneDomain.ATTIC_START,
            )
            RoomDomain.ATTIC -> clean.copy(finished = true)
        }
    }

    /** Starts the house again, harder. Tricks, finds and the climb stay. */
    fun springCleaned(progress: NestProgressDomain, twist: TwistDomain): NestProgressDomain =
        progress.copy(
            springCleans = progress.springCleans + 1,
            twist = twist,
            climb = progress.climb?.copy(climbing = false),
            finished = false,
            room = RoomDomain.KITCHEN,
            wave = 1,
            helpers = emptyList(),
            offer = emptyList(),
            heroes = progress.heroes.mapValues { (_, hero) ->
                hero.copy(level = NestTuning.SPRING_CLEAN_LEVEL)
            },
            buttons = 0.0,
            fixes = emptySet(),
            scene = StorySceneDomain.SPRING_CLEAN,
        )

    /** Goes up the stairs or back to the rooms. Whichever was left waits as it was. */
    fun climbed(progress: NestProgressDomain, climbing: Boolean): NestProgressDomain {
        val climb = progress.climb ?: ClimbDomain()
        if (climb.climbing == climbing) return progress
        val firstTime = climbing && climb.best == 0
        return progress.copy(
            climb = climb.copy(climbing = climbing),
            offer = emptyList(),
            scene = if (firstTime) StorySceneDomain.STAIRS else progress.scene,
        )
    }

    private fun floorWon(
        progress: NestProgressDomain,
        climb: ClimbDomain,
        dice: Dice,
    ): NestStep {
        val next = climb.floor + 1
        val landing = climb.floor % NestTuning.FLOORS_PER_LANDING == 0
        val helper = climb.floor % NestTuning.FLOORS_PER_HELPER == 0
        return NestStep(
            progress = progress.copy(
                climb = climb.copy(floor = next, best = maxOf(climb.best, climb.floor)),
                offer = if (helper) offer(progress, dice) else progress.offer,
            ),
            news = if (landing) {
                val reached = NestRules.landingOf(next)
                listOf(NestNewsDomain.LandingReached(floor = next, landing = reached))
            } else {
                emptyList()
            },
        )
    }

    private fun waveWon(progress: NestProgressDomain, dice: Dice): NestStep {
        val news = mutableListOf<NestNewsDomain>()
        val gear = GearDomain.entries.firstOrNull { gear ->
            gear.room == progress.room && gear.wave == progress.wave && gear !in progress.found
        }
        if (gear != null) news += NestNewsDomain.GearFound(gear)
        val joining = joining(progress)
        if (joining != null) news += NestNewsDomain.HeroJoined(joining)
        val found = progress.copy(
            found = progress.found + listOfNotNull(gear),
            team = progress.team + listOfNotNull(joining),
        )
        if (progress.wave == NestTuning.WAVES) {
            return NestStep(
                progress = found.copy(scene = clean(progress.room), choosingFix = true),
                news = news,
            )
        }
        val next = progress.wave + 1
        val helper = progress.wave % 2 == 1
        return NestStep(
            progress = found.copy(
                wave = next,
                offer = if (helper) offer(found, dice) else progress.offer,
                scene = if (next == NestTuning.WAVES) boss(progress.room) else progress.scene,
            ),
            news = news,
        )
    }

    // Wick and Bram turn up early in the first room.
    private fun joining(progress: NestProgressDomain): HeroDomain? {
        val hero = when (progress.wave) {
            2 -> HeroDomain.WICK
            4 -> HeroDomain.BRAM
            else -> return null
        }
        val joins = progress.room == RoomDomain.KITCHEN && hero !in progress.team
        return if (joins) hero else null
    }

    // An offer nobody has answered yet stays as it is.
    private fun offer(progress: NestProgressDomain, dice: Dice): List<HelperDomain> {
        if (progress.offer.isNotEmpty()) return progress.offer
        val useful = HelperDomain.entries.filter { it.hero == null || it.hero in progress.team }
        return dice.shuffle(useful).take(OFFERED)
    }

    private fun boss(room: RoomDomain): StorySceneDomain = when (room) {
        RoomDomain.KITCHEN -> StorySceneDomain.KITCHEN_BOSS
        RoomDomain.LIVING_ROOM -> StorySceneDomain.LIVING_ROOM_BOSS
        RoomDomain.ATTIC -> StorySceneDomain.ATTIC_BOSS
    }

    private fun clean(room: RoomDomain): StorySceneDomain = when (room) {
        RoomDomain.KITCHEN -> StorySceneDomain.KITCHEN_CLEAN
        RoomDomain.LIVING_ROOM -> StorySceneDomain.LIVING_ROOM_CLEAN
        RoomDomain.ATTIC -> StorySceneDomain.ATTIC_CLEAN
    }
}
