package com.eyther.lumbridge.games.upstairs.domain.climb

import com.eyther.lumbridge.core.domain.wrapper.getOrNull
import com.eyther.lumbridge.games.common.domain.chance.Dice
import com.eyther.lumbridge.games.upstairs.domain.StairsTuning
import com.eyther.lumbridge.games.upstairs.domain.choices
import com.eyther.lumbridge.games.upstairs.domain.fight.StairsFight
import com.eyther.lumbridge.games.upstairs.domain.model.CardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.ClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DailyClimbDomain
import com.eyther.lumbridge.games.upstairs.domain.model.DoorDomain
import com.eyther.lumbridge.games.upstairs.domain.model.FightResultDomain
import com.eyther.lumbridge.games.upstairs.domain.model.HeldCardDomain
import com.eyther.lumbridge.games.upstairs.domain.model.KeepsakeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OddOutcomeDomain
import com.eyther.lumbridge.games.upstairs.domain.model.OddRoomDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsPageDomain
import com.eyther.lumbridge.games.upstairs.domain.model.StairsRecordDomain
import com.eyther.lumbridge.games.upstairs.domain.model.UnlockDomain
import com.eyther.lumbridge.games.upstairs.domain.model.WareDomain
import kotlin.math.roundToInt

/**
 * One climb from the hall up: which doors are open, what is behind them, and what was picked up.
 * A fight behind a door is played by [fight].
 */
class StairsClimb(record: StairsRecordDomain, climb: ClimbDomain) {
    private val dice = Dice(seed = climb.seed)
    private val house = HouseBuilder(dice)

    var record = record
        private set
    var climb = climb
        private set
    var page: StairsPageDomain = StairsPageDomain.Doors
        private set
    var fight: StairsFight? = null
        private set

    // What this climb made the house give up.
    var unlocked: List<UnlockDomain> = emptyList()
        private set

    // The climb as it was at the last door, which is where leaving it comes back to.
    var doorstep: ClimbDomain
        private set

    init {
        if (climb.rooms.isEmpty()) this.climb = climb.copy(rooms = house.rooms())
        doorstep = this.climb.copy(seed = dice.seed)
    }

    /** Opens the door in [lane] of the row the climb has reached. */
    fun onDoor(lane: Int) {
        val row = climb.row
        if (page != StairsPageDomain.Doors || !climb.canOpen(row = row, lane = lane)) return
        val door = if (climb.atBoss) DoorDomain.BOSS else climb.rooms[row][lane]
        climb = climb.copy(path = climb.path + lane)
        page = when (door) {
            DoorDomain.PLAIN, DoorDomain.BREATHING, DoorDomain.BOSS -> startFight(door)
            DoorDomain.COFFIN -> find(count = 1) ?: return onRoomLeft()
            DoorDomain.AJAR -> StairsPageDomain.Odd(room = dice.pick(OddRoomDomain.entries))
            DoorDomain.TEA -> StairsPageDomain.Tea(heals = teaHeals())
            DoorDomain.WORKBENCH -> StairsPageDomain.Workbench
            DoorDomain.SWAP_TABLE ->
                StairsPageDomain.SwapTable(items = house.stall(climb = climb, record = record))
        }
    }

    /** Collects what the fight earned, or ends the climb. */
    fun onFightOver() {
        val fight = fight ?: return
        val result = fight.result ?: return
        climb = climb.copy(life = fight.life, photographUsed = fight.photographUsed)
        record = record.copy(
            beaten = record.beaten + fight.beaten,
            hardestHit = maxOf(record.hardestHit, fight.hardestHit),
            highestMultiplier = maxOf(record.highestMultiplier, fight.highestMultiplier),
        )
        this.fight = null
        if (result == FightResultDomain.LOST) {
            endClimb()
            return
        }
        val door = door()
        val buttons = pay(door)
        val jam = if (climb.has(KeepsakeDomain.JAM_JAR)) StairsTuning.JAM_HEALS else 0
        climb = climb.healed(jam).copy(buttons = climb.buttons + buttons)
        if (door == DoorDomain.BOSS) record = record.copy(bosses = record.bosses + 1)
        val more = if (climb.has(KeepsakeDomain.MAGNIFYING_GLASS)) 1 else 0
        page = StairsPageDomain.Reward(
            cards = house.cards(count = StairsTuning.CARDS_OFFERED + more, hero = climb.hero),
            buttons = buttons,
            hardestHit = fight.hardestHit,
            boss = door == DoorDomain.BOSS,
        )
    }

    /** Takes one of the cards a fight left behind, or none. */
    fun onRewardTaken(card: CardDomain?) {
        if (page !is StairsPageDomain.Reward) return
        if (card != null) climb = climb.copy(deck = climb.deck + HeldCardDomain(card))
        val door = door()
        val lastBoss = climb.floor == StairsTuning.FLOORS_IN_STORY - 1 && !climb.endless
        when (door) {
            DoorDomain.BOSS -> if (lastBoss) win() else openFind(StairsTuning.BOSS_FINDS)
            DoorDomain.BREATHING -> openFind(count = 1)
            else -> onRoomLeft()
        }
    }

    fun onFound(keepsake: KeepsakeDomain) {
        val current = page
        if (current !is StairsPageDomain.Find || keepsake !in current.keepsakes) return
        own(keepsake)
        onRoomLeft()
    }

    /** Takes the first or the second way out of an odd room. */
    fun onChosen(choice: Int) {
        val current = page
        if (current !is StairsPageDomain.Odd) return
        val outcomes = current.room.choices[choice]
        for (outcome in outcomes) happen(outcome)
        when {
            OddOutcomeDomain.Keepsake in outcomes -> openFind(count = 1)
            OddOutcomeDomain.LoseCard in outcomes ->
                page = StairsPageDomain.LoseCard(from = current)
            else -> onRoomLeft()
        }
    }

    fun onTeaDrunk() {
        val current = page
        if (current !is StairsPageDomain.Tea) return
        climb = climb.healed(current.heals)
        onRoomLeft()
    }

    fun onSharpenOpened() {
        if (page !is StairsPageDomain.Tea && page !is StairsPageDomain.Workbench) return
        page = StairsPageDomain.Sharpen(from = page)
    }

    fun onLoseCardOpened() {
        if (page !is StairsPageDomain.Workbench) return
        page = StairsPageDomain.LoseCard(from = page)
    }

    /** Sharpens the card at [index] of the deck. */
    fun onSharpened(index: Int) {
        if (page !is StairsPageDomain.Sharpen) return
        sharpen(index)
        onRoomLeft()
    }

    /** Takes the card at [index] out of the deck. */
    fun onCardLost(index: Int) {
        val current = page
        if (current !is StairsPageDomain.LoseCard) return
        climb = climb.copy(deck = climb.deck.filterIndexed { other, _ -> other != index })
        val from = current.from
        if (from is StairsPageDomain.SwapTable) {
            page = from
            pay(from.items.indexOfFirst { it.ware == WareDomain.LoseCard })
        } else {
            onRoomLeft()
        }
    }

    /** Goes back to the room without choosing a card. */
    fun onNeverMind() {
        page = when (val current = page) {
            is StairsPageDomain.Sharpen -> current.from
            is StairsPageDomain.LoseCard -> current.from
            else -> return
        }
    }

    fun onBought(index: Int) {
        val current = page
        if (current !is StairsPageDomain.SwapTable) return
        val item = current.items[index]
        if (item.sold || item.price > climb.buttons) return
        when (val ware = item.ware) {
            is WareDomain.LoseCard -> {
                page = StairsPageDomain.LoseCard(from = current)
                return
            }
            is WareDomain.Card ->
                climb = climb.copy(deck = climb.deck + HeldCardDomain(ware.card))
            is WareDomain.Keepsake -> own(ware.keepsake)
        }
        pay(index)
    }

    /** Closes the room and goes on to the next row, or to the next floor after a boss. */
    fun onRoomLeft() {
        climb = climb.copy(stairs = climb.stairs + 1)
        record = record.copy(best = maxOf(record.best, climb.stairs))
        if (climb.row > climb.rooms.size) {
            val floor = climb.floor + 1
            climb = climb
                .healed((climb.mostLife * StairsTuning.BOSS_HEALS).roundToInt())
                .copy(floor = floor, rooms = house.rooms(), path = emptyList())
            record = record.copy(highestFloor = maxOf(record.highestFloor, floor + 1))
        }
        page = StairsPageDomain.Doors
        doorstep = climb.copy(seed = dice.seed)
        unlock()
    }

    /** The story is over, and the stairs are not. */
    fun onKeptGoing() {
        if (page !is StairsPageDomain.TopOfTheStairs) return
        climb = climb.copy(endless = true)
        openFind(StairsTuning.BOSS_FINDS)
    }

    fun onWentToBed() {
        if (page !is StairsPageDomain.TopOfTheStairs) return
        climb = climb.copy(stairs = climb.stairs + 1)
        endClimb()
    }

    private fun startFight(door: DoorDomain): StairsPageDomain {
        val row = climb.path.lastIndex
        fight = StairsFight(
            climb = climb,
            foes = house.foes(door = door, floor = climb.floor, row = row),
            dice = dice,
        )
        return StairsPageDomain.Fight
    }

    private fun door(): DoorDomain {
        val row = climb.path.lastIndex
        return climb.rooms.getOrNull(row)?.get(climb.path[row]) ?: DoorDomain.BOSS
    }

    private fun pay(door: DoorDomain): Int {
        val luck = dice.between(from = StairsTuning.PAY_FROM, to = StairsTuning.PAY_TO)
        return (StairsTuning.pay(door) * luck).roundToInt()
    }

    private fun win() {
        val story = climb.day == null && climb.creaks == record.creaks
        val harder = if (story) climb.creaks + 1 else record.creaks
        record = record.copy(
            wins = record.wins + 1,
            creaks = harder.coerceAtMost(StairsTuning.CREAKS),
        )
        unlock()
        page = StairsPageDomain.TopOfTheStairs
    }

    private fun endClimb() {
        val day = climb.day
        val before = record.daily
        val daily = if (day == null) {
            before
        } else {
            val best = if (before?.day == day) before.stairs else 0
            DailyClimbDomain(day = day, stairs = maxOf(climb.stairs, best))
        }
        record = record.copy(best = maxOf(record.best, climb.stairs), daily = daily)
        unlock()
        page = StairsPageDomain.Over
    }

    private fun openFind(count: Int) {
        page = find(count) ?: return onRoomLeft()
    }

    // Null when every keepsake is already carried. Buttons take its place.
    private fun find(count: Int): StairsPageDomain? {
        val keepsakes = house.keepsakes(count = count, climb = climb, record = record)
        if (keepsakes.isNotEmpty()) return StairsPageDomain.Find(keepsakes)
        climb = climb.copy(buttons = climb.buttons + StairsTuning.NOTHING_LEFT_BUTTONS)
        return null
    }

    private fun own(keepsake: KeepsakeDomain) {
        record = record.copy(keepsakesFound = record.keepsakesFound + 1)
        climb = climb.copy(keepsakes = climb.keepsakes + keepsake)
        if (keepsake != KeepsakeDomain.SOMEBODYS_TOOTH) return
        val mostLife = climb.mostLife - StairsTuning.TOOTH_LIFE
        climb = climb.copy(mostLife = mostLife, life = climb.life.coerceAtMost(mostLife))
    }

    private fun happen(outcome: OddOutcomeDomain) {
        climb = when (outcome) {
            is OddOutcomeDomain.Life -> climb.healed(outcome.amount)
            is OddOutcomeDomain.MostLife -> climb.copy(
                mostLife = climb.mostLife + outcome.amount,
                life = climb.life + outcome.amount,
            )
            is OddOutcomeDomain.Buttons -> climb.copy(buttons = climb.buttons + outcome.amount)
            is OddOutcomeDomain.Fluff -> climb.copy(
                deck = climb.deck + List(outcome.cards) { HeldCardDomain(CardDomain.FLUFF) },
            )
            is OddOutcomeDomain.StrongCard -> climb.copy(
                deck = climb.deck +
                    HeldCardDomain(card = dice.pick(StairsTuning.StrongCards), sharp = true),
            )
            is OddOutcomeDomain.SharpenAny -> {
                repeat(outcome.cards) { sharpenAny() }
                return
            }
            is OddOutcomeDomain.Keepsake, is OddOutcomeDomain.LoseCard -> return
        }
    }

    private fun sharpenAny() {
        val blunt = climb.deck.indices.filter { climb.deck[it].canSharpen }
        if (blunt.isNotEmpty()) sharpen(dice.pick(blunt))
    }

    private fun sharpen(index: Int) {
        climb = climb.copy(
            deck = climb.deck.mapIndexed { other, card ->
                if (other == index) card.copy(sharp = true) else card
            },
        )
    }

    private fun pay(index: Int) {
        val table = page
        if (table !is StairsPageDomain.SwapTable) return
        climb = climb.copy(buttons = climb.buttons - table.items[index].price)
        page = table.copy(
            items = table.items.mapIndexed { other, item ->
                if (other == index) item.copy(sold = true) else item
            },
        )
    }

    private fun teaHeals(): Int {
        val lessTea = climb.creaks >= StairsTuning.CREAK_LESS_TEA
        val part = if (lessTea) StairsTuning.LESS_TEA_HEALS else StairsTuning.TEA_HEALS
        return (climb.mostLife * part).roundToInt()
    }

    private fun unlock() {
        val earned = Unlocks.earned(record)
        if (earned.isEmpty()) return
        unlocked = unlocked + earned
        record = record.copy(unlocked = record.unlocked + earned)
    }

    // Harm in a room never ends a climb. Only fights do.
    private fun ClimbDomain.healed(amount: Int) =
        copy(life = (life + amount).coerceIn(1, mostLife))
}
