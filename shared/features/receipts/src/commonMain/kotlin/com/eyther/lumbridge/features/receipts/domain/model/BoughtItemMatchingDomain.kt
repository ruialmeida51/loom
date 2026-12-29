package com.eyther.lumbridge.features.receipts.domain.model

import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain

/** Pairs what is still to buy with the rows of a receipt. Nothing is ever added to a list. */
internal object BoughtItemMatchingDomain {
    // Cut short by the till: "IOGUR" is surely yoghurt, "TOM" could be a few things.
    private const val CLEAR_LETTERS = 5
    private const val FEWEST_LETTERS = 3

    // How alike two words are.
    private const val SAME = 4
    private const val CLEAR_BEGINNING = 3
    private const val SHORT_BEGINNING = 1

    fun find(shopping: ShoppingSnapshotDomain, rows: List<String>): List<BoughtItemDomain> {
        val printed = rows.map { PrintedRow(text = it, things = GroceryWordsDomain.thingsIn(it)) }
        val matches = shopping.toBuy().flatMap { item ->
            val things = GroceryWordsDomain.thingsIn(item.displayName())
            printed.mapNotNull { row -> match(item = item, things = things, row = row) }
        }
        val listNames = shopping.lists.associate { it.id to it.name }
        return matches.bestOfEach().map { match ->
            BoughtItemDomain(
                item = match.item,
                listName = listNames[match.item.listId].orEmpty(),
                printed = match.row.text,
                sure = match.sure,
            )
        }
    }

    // The heading of a group is not a thing to buy; what is under it is.
    private fun ShoppingSnapshotDomain.toBuy(): List<ShoppingItemDomain> {
        val headings = activeItems.mapNotNull { it.parentId }.toSet()
        return activeItems.filter { !it.checked && it.id !in headings }
    }

    private fun match(
        item: ShoppingItemDomain,
        things: List<String>,
        row: PrintedRow,
    ): Match? {
        val likeness = things.map { thing -> row.things.maxOfOrNull { it.likeness(thing) } ?: 0 }
        val matched = likeness.count { it > 0 }
        val halfMatched = matched > 0 && matched * 2 >= things.size
        if (!halfMatched) return null
        // Tills print what a thing is first: "LEITE MG" is milk, "CHOC LEITE" is chocolate.
        val leads = things.any { it.likeness(row.things.first()) > 0 }
        val onlyGuessed = likeness.max() == SHORT_BEGINNING
        return Match(
            item = item,
            row = row,
            sure = matched == things.size && leads && !onlyGuessed,
            percentAlike = likeness.sum() * 100 / (things.size * SAME),
        )
    }

    private fun String.likeness(other: String): Int {
        val shorter = if (length < other.length) this else other
        val longer = if (length < other.length) other else this
        return when {
            this == other -> SAME
            !longer.startsWith(shorter) || shorter.length < FEWEST_LETTERS -> 0
            // Tea is no short way to write shampoo, though "cha" begins "champo".
            GroceryWordsDomain.isKnown(shorter) && GroceryWordsDomain.isKnown(longer) -> 0
            // "Papel" begins toilet paper, but also paper to write on.
            ' ' in longer -> SHORT_BEGINNING
            shorter.length >= CLEAR_LETTERS -> CLEAR_BEGINNING
            else -> SHORT_BEGINNING
        }
    }

    /** Each row explains one item and each item needs one row, best pairs first. */
    private fun List<Match>.bestOfEach(): List<Match> {
        val chosen = mutableListOf<Match>()
        sortedWith(compareByDescending<Match> { it.sure }.thenByDescending { it.percentAlike })
            .forEach { match ->
                val taken = chosen.any { it.item.id == match.item.id || it.row == match.row }
                if (!taken) chosen += match
            }
        return chosen
    }

    private data class PrintedRow(val text: String, val things: List<String>)

    private data class Match(
        val item: ShoppingItemDomain,
        val row: PrintedRow,
        val sure: Boolean,
        val percentAlike: Int,
    )
}
