package com.eyther.lumbridge.games.buttonbox.domain.play

import com.eyther.lumbridge.games.buttonbox.domain.BoxTuning
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxBossDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxCellDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxGoalDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxMoveDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxPieceDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxRoundDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxToolDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.BoxWrapDomain
import com.eyther.lumbridge.games.buttonbox.domain.model.ButtonKindDomain
import com.eyther.lumbridge.games.common.domain.chance.Dice

/** Plays one move out to the end. Nothing here waits: the board shows the steps in its own time. */
internal class BoxPlay(start: BoxRoundDomain) {
    private val dice = Dice(seed = start.luck)
    private val dealer = BoxDealer(dice = dice, nextId = start.nextId)
    private val steps = mutableListOf<BoxStep>()
    private val jarsBefore = start.jars
    private var round = start
    private var chain = 0

    private val kinds: List<ButtonKindDomain>
        get() = round.drawer?.kinds
            ?: ButtonKindDomain.entries.take(BoxTuning.kindsAfter(round.jars))

    fun play(move: BoxMoveDomain): List<BoxStep> {
        val started = when (move) {
            is BoxMoveDomain.Swap -> swap(from = move.from, to = move.to)
            is BoxMoveDomain.Use -> use(move.at)
        }
        if (!started) return steps
        matchOn(moved = emptySet())
        if (round.finished) {
            useWhatIsLeft()
        } else {
            moveBoss()
            flutter()
            layNextKey()
            fillJars()
            if (round.board.findMoves().isEmpty()) {
                change(dealer.shake(board = round.board, kinds = kinds))
                steps += BoxStep.Shaken(round)
            }
            tieMissingKnots()
        }
        return steps
    }

    private fun swap(from: BoxCellDomain, to: BoxCellDomain): Boolean {
        val board = round.board
        if (!from.isBeside(to) || !board.canMove(from) || !board.canMove(to)) return false
        val swapped = board.swapped(from = from, to = to)
        val blasts = blastsAfter(swapped = swapped, from = from, to = to)
        if (blasts.isEmpty() && !swapped.hasMatchAt(from) && !swapped.hasMatchAt(to)) {
            steps += BoxStep.Refused(round = round, from = from, to = to)
            return false
        }
        round = round.copy(board = swapped, swaps = round.swaps + 1)
        steps += BoxStep.Swapped(round = round, from = from, to = to)
        if (blasts.isEmpty()) {
            matchOn(moved = setOf(to, from))
        } else {
            clear(cells = setOf(from, to).filterTo(mutableSetOf()) { swapped.isTool(it) }, blasts)
            settle()
        }
        return true
    }

    private fun use(at: BoxCellDomain): Boolean {
        val piece = round.board[at]
        if (piece !is BoxPieceDomain.Tool) return false
        round = round.copy(swaps = round.swaps + 1)
        val blast = BoxBlasts(board = round.board, targets = targets())
            .alone(at = at, tool = piece.tool)
        clear(cells = setOf(at), blasts = listOf(blast))
        settle()
        return true
    }

    private fun BoxBoard.isTool(cell: BoxCellDomain): Boolean = this[cell] is BoxPieceDomain.Tool

    private fun blastsAfter(
        swapped: BoxBoard,
        from: BoxCellDomain,
        to: BoxCellDomain,
    ): List<BoxBlast> {
        val moved = swapped[to]
        val other = swapped[from]
        val blasts = BoxBlasts(board = swapped, targets = targets())
        return when {
            moved is BoxPieceDomain.Tool && other is BoxPieceDomain.Tool ->
                blasts.together(at = to, first = moved.tool, second = other.tool)
            moved is BoxPieceDomain.Tool ->
                listOf(blasts.with(at = to, tool = moved.tool, kind = swapped.kind(from)))
            other is BoxPieceDomain.Tool ->
                listOf(blasts.with(at = from, tool = other.tool, kind = swapped.kind(to)))
            else -> emptyList()
        }
    }

    // A thimble takes the button it was swapped with as its order.
    private fun BoxBlasts.with(
        at: BoxCellDomain,
        tool: BoxToolDomain,
        kind: ButtonKindDomain?,
    ): BoxBlast =
        if (tool == BoxToolDomain.THIMBLE) {
            thimble(at = at, kind = kind)
        } else {
            alone(at = at, tool = tool)
        }

    private fun BoxBoard.isUnderKey(cell: BoxCellDomain): Boolean =
        !isKey(cell) && !isFixed(cell) &&
            shape.cells.any { it.column == cell.column && it.row < cell.row && isKey(it) }

    // Needles go for what is still missing first.
    private fun targets(): List<BoxCellDomain> {
        val board = round.board
        val wanted = round.drawer?.goals.orEmpty().filterIndexed { index, _ ->
            round.left[index] > 0
        }
        return dice.shuffle(board.shape.cells).sortedByDescending { cell ->
            wanted.count { goal ->
                when (goal) {
                    is BoxGoalDomain.Collect -> board.kind(cell) == goal.kind
                    is BoxGoalDomain.Unpick -> board.patch(cell) > 0
                    is BoxGoalDomain.Untie -> board.holds(cell = cell, wrap = BoxWrapDomain.KNOT)
                    is BoxGoalDomain.CatchMoths ->
                        board.holds(cell = cell, wrap = BoxWrapDomain.MOTH)
                    is BoxGoalDomain.OpenTins -> board.isTin(cell)
                    is BoxGoalDomain.BringDown -> board.isUnderKey(cell)
                    is BoxGoalDomain.Beat -> board.isBoss(cell)
                }
            }
        }
    }

    private fun matchOn(moved: Set<BoxCellDomain>) {
        var hint = moved
        while (true) {
            val matches = round.board.findMatches()
            if (matches.isEmpty()) return
            val made = matches.mapNotNull { match ->
                match.tool?.let { tool ->
                    val at = hint.firstOrNull(match.cells::contains) ?: match.middle
                    at to BoxPieceDomain.Tool(id = dealer.takeId(), tool = tool)
                }
            }
            clear(
                cells = matches.flatMap(BoxMatch::cells).toSet(),
                blasts = emptyList(),
                made = made.toMap(),
            )
            settle()
            hint = emptySet()
        }
    }

    private val BoxMatch.middle: BoxCellDomain
        get() = cells.sortedWith(compareBy({ it.row }, { it.column }))[cells.size / 2]

    private fun clear(
        cells: Set<BoxCellDomain>,
        blasts: List<BoxBlast>,
        made: Map<BoxCellDomain, BoxPieceDomain> = emptyMap(),
    ) {
        val board = round.board
        val everyBlast = blasts + blastsSetOffBy(cells = cells, blasts = blasts)
        val hit = cells + everyBlast.flatMap(BoxBlast::cells)
        val reached = board.shape.cells.filter { cell -> cell.isReachedBy(hit) }
        val untied = reached.filterTo(mutableSetOf()) { cell ->
            board.holds(cell = cell, wrap = BoxWrapDomain.KNOT)
        }
        val opened = reached.filter(board::isTin)
            .associateWith { cell -> board[cell].withoutALid() }
        val struck = reached.count(board::isBoss)
        val gone = hit.filterTo(mutableSetOf()) { cell ->
            board[cell] != null && cell !in untied && cell !in opened &&
                !board.isKey(cell) && !board.isBoss(cell)
        }
        chain++
        val points = hit.size * BoxTuning.POINTS * chain
        val left = goalsLeft { goal ->
            when (goal) {
                is BoxGoalDomain.Collect -> gone.count { board.kind(it) == goal.kind }
                is BoxGoalDomain.Unpick -> gone.count { board.patch(it) > 0 }
                is BoxGoalDomain.Untie -> untied.size
                is BoxGoalDomain.CatchMoths ->
                    gone.count { board.holds(cell = it, wrap = BoxWrapDomain.MOTH) }
                is BoxGoalDomain.OpenTins -> opened.count { (_, tin) -> tin == null }
                is BoxGoalDomain.BringDown -> 0
                is BoxGoalDomain.Beat -> struck
            }
        }
        val bossIsBeaten = round.drawer?.goals.orEmpty().zip(left).any { (goal, missing) ->
            goal is BoxGoalDomain.Beat && missing == 0
        }
        val leaves = if (bossIsBeaten) board.shape.cells.filter(board::isBoss) else emptyList()
        val changes = (gone + leaves).associateWith<BoxCellDomain, BoxPieceDomain?> { null } +
            untied.associateWith { cell -> board[cell].unwrapped() } + opened + made
        round = round.copy(
            board = board.with(changes).unpicked(gone),
            left = left,
            points = round.points + points,
            buttons = round.buttons + gone.size,
        )
        steps += BoxStep.Cleared(
            round = round,
            cells = hit,
            blasts = everyBlast,
            points = points,
            chain = chain,
        )
    }

    // A tool that is hit goes off too, and so does one that is hit by that.
    private fun blastsSetOffBy(cells: Set<BoxCellDomain>, blasts: List<BoxBlast>): List<BoxBlast> {
        val board = round.board
        val reach = BoxBlasts(board = board, targets = targets())
        val more = mutableListOf<BoxBlast>()
        val used = cells + blasts.map(BoxBlast::at)
        val seen = (used + blasts.flatMap(BoxBlast::cells)).toMutableSet()
        val waiting = ArrayDeque(seen - used)
        while (waiting.isNotEmpty()) {
            val cell = waiting.removeFirst()
            val piece = board[cell]
            if (piece !is BoxPieceDomain.Tool) continue
            val blast = reach.alone(at = cell, tool = piece.tool)
            more += blast
            waiting += blast.cells.filter(seen::add)
        }
        return more
    }

    /** What every goal still asks for once [done] of it is taken off. */
    private fun goalsLeft(done: (goal: BoxGoalDomain) -> Int): List<Int> =
        round.drawer?.goals.orEmpty().zip(round.left) { goal, missing ->
            (missing - done(goal)).coerceAtLeast(0)
        }

    private fun BoxPieceDomain?.unwrapped(): BoxPieceDomain? =
        if (this is BoxPieceDomain.Button) copy(wrap = null) else this

    private fun BoxPieceDomain?.withoutALid(): BoxPieceDomain? =
        if (this is BoxPieceDomain.Tin && lids > 1) copy(lids = lids - 1) else null

    private fun settle() {
        change(dealer.settle(board = round.board, kinds = kinds))
        steps += BoxStep.Fell(round)
        val out = round.board.keysAtTheBottom()
        if (out.isEmpty()) return
        val left = goalsLeft { goal -> if (goal is BoxGoalDomain.BringDown) out.size else 0 }
        round = round.copy(board = round.board.with(out.associateWith { null }), left = left)
        steps += BoxStep.KeysOut(round = round, cells = out)
        settle()
    }

    // The next key comes in at the top when there are fewer on the board than it still asks for.
    private fun layNextKey() {
        val index = round.drawer?.goals.orEmpty().indexOfFirst { it is BoxGoalDomain.BringDown }
        if (index < 0) return
        val board = round.board
        val lying = board.shape.cells.count(board::isKey)
        if (lying >= minOf(round.left[index], BoxTuning.MOST_KEYS)) return
        val highest = board.shape.cells.filter(board::canMove).minOf { it.row }
        val free = board.shape.cells.filter { cell ->
            val piece = board[cell]
            cell.row == highest && piece is BoxPieceDomain.Button && piece.wrap == null
        }
        if (free.isEmpty()) return
        change(board.with(mapOf(dice.pick(free) to BoxPieceDomain.Key(id = dealer.takeId()))))
        steps += BoxStep.Fluttered(round)
    }

    private fun moveBoss() {
        when (round.board.boss) {
            BoxBossDomain.GIANT_KNOT -> {
                val board = round.board
                if (board.wraps(BoxWrapDomain.KNOT) >= BoxTuning.MOST_BOSS_KNOTS) return
                change(board.wrapped(count = 1, wrap = BoxWrapDomain.KNOT, dice = dice))
                steps += BoxStep.Fluttered(round)
            }
            BoxBossDomain.MOTH_QUEEN -> {
                change(round.board.withBossElsewhere(dice))
                steps += BoxStep.BossMoved(round)
            }
            null -> return
        }
    }

    private fun flutter() {
        val goals = round.drawer?.goals.orEmpty()
        val index = goals.indexOfFirst { it is BoxGoalDomain.CatchMoths }
        if (index < 0) return
        val hopped = round.board.fluttered(dice)
        val wanted = minOf(round.left[index], BoxTuning.MOST_MOTHS)
        change(hopped.wrappedUpTo(count = wanted, wrap = BoxWrapDomain.MOTH, dice = dice))
        steps += BoxStep.Fluttered(round)
    }

    // A drawer kept from before a shake dealt its knots again can ask for more than it holds.
    private fun tieMissingKnots() {
        val index = round.drawer?.goals.orEmpty().indexOfFirst { it is BoxGoalDomain.Untie }
        if (index < 0) return
        val tied = round.board.wrappedUpTo(
            count = round.left[index],
            wrap = BoxWrapDomain.KNOT,
            dice = dice,
        )
        if (tied == round.board) return
        change(tied)
        steps += BoxStep.Fluttered(round)
    }

    private fun fillJars() {
        if (round.drawer != null) return
        repeat(round.jars - jarsBefore) {
            val plain = round.board.shape.cells.filter { cell -> round.board.kind(cell) != null }
            val at = dice.pick(plain)
            val present = BoxPieceDomain.Tool(
                id = dealer.takeId(),
                tool = dice.pick(BoxToolDomain.entries),
            )
            change(round.board.with(mapOf(at to present)))
            steps += BoxStep.JarFilled(round = round, at = at)
        }
    }

    private fun useWhatIsLeft() {
        val board = round.board
        val reach = BoxBlasts(board = board, targets = targets())
        val tools = board.shape.cells.mapNotNull { cell ->
            when (val piece = board[cell]) {
                is BoxPieceDomain.Tool -> reach.alone(at = cell, tool = piece.tool)
                is BoxPieceDomain.Button,
                is BoxPieceDomain.Tin,
                is BoxPieceDomain.Key,
                is BoxPieceDomain.Boss,
                null,
                -> null
            }
        }
        if (tools.isEmpty()) return
        clear(cells = tools.map(BoxBlast::at).toSet(), blasts = tools)
        settle()
        matchOn(moved = emptySet())
    }

    private fun change(board: BoxBoard) {
        round = round.copy(board = board, nextId = dealer.id, luck = dice.seed)
    }
}
