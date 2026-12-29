package com.eyther.lumbridge.features.receipts.domain

import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemMatchingDomain
import com.eyther.lumbridge.features.receipts.domain.model.GroceryWordsDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingItemDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingListDomain
import com.eyther.lumbridge.features.shopping.domain.model.ShoppingSnapshotDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BoughtItemsTest {
    private val receipt = listOf(
        "MERCADO DA VILA",
        "ABACATE HASS KG",
        "TOM CHERRY 250G",
        "PAO MISTURA",
        "OVOS SOLO M 12",
        "BEB AVEIA BARISTA",
        "DETERG LOICA LIMAO",
        "CAFE GRAO 250G",
        "QJ FLAMENGO FATIAS",
        "IOG GREGO 4X",
        "CHOC LEITE AVELA",
        "CHAMPO CAMOMILA",
        "MANT AMENDOIM CROC",
        "PAPEL HIG 12 ROLOS",
    )

    @Test
    fun aPortugueseListFindsItsThings() {
        val names = listOf("Abacates", "Tomate cherry", "Pão", "Ovos", "Leite de aveia", "Queijo")

        assertEquals(names.toSet(), sure(names = names))
    }

    @Test
    fun anEnglishListFindsTheSameThings() {
        val names = listOf(
            "Avocados", "Cherry tomatoes", "bread", "12 eggs", "Oat milk", "Dish soap", "Coffee",
            "Yoghurts", "Shampoo", "Peanut butter", "Toilet paper",
        )

        assertEquals(names.toSet(), sure(names = names))
    }

    @Test
    fun whatIsNotOnTheReceiptStaysOnTheList() {
        val names = listOf(
            "Papel de cozinha", "Vinho tinto", "Tea", "Chá", "Sal", "Salmão", "Batteries",
            "Gift for Ana", "https://example.com/lamp", "🎉", "12",
        )

        assertEquals(emptyList(), find(names = names).map { it.item.name to it.printed })
    }

    @Test
    fun aGuessIsOfferedButNotSure() {
        val found = find(names = listOf("Leite", "Pão de forma integral", "Butter"))

        assertTrue(found.none { it.sure }, found.toString())
        assertEquals("CHOC LEITE AVELA", found.first { it.item.name == "Leite" }.printed)
    }

    @Test
    fun noNameStandsForTwoThings() {
        val things = GroceryWordsDomain.names.groupBy(
            keySelector = { (name) -> name },
            valueTransform = { (_, thing) -> thing },
        )

        assertEquals(emptyMap(), things.filterValues { it.distinct().size > 1 })
    }

    @Test
    fun saltIsNotSausagesNorBreadBreadcrumbs() {
        val rows = listOf("SALS FRANK 1,99", "SALSICHA PERU", "PAO RALADO")

        assertEquals(emptyList(), find(names = listOf("Sal", "Salt", "Bread"), rows = rows))
        assertEquals(1, find(names = listOf("Sausages"), rows = rows).size)
        assertTrue(find(names = listOf("Salt"), rows = listOf("SAL MARINHO")).single().sure)
    }

    @Test
    fun aWordManyThingsBeginWithIsOnlyAGuess() {
        val names = listOf("Toothbrush", "Toilet paper", "Dish soap")
        val rows = listOf("ESCOVA CABELO", "PAPEL A4", "DETERG ROUP")

        assertTrue(find(names = names, rows = rows).none { it.sure })
        assertEquals(emptyList(), find(names = listOf("Toilet paper"), rows = listOf("PAPEL COZ")))
    }

    @Test
    fun englishPluralsAreTheSameThings() {
        val names = listOf("Cookies", "Peaches", "Mangoes", "Potatoes", "Cherries", "Toothbrushes")
        val rows = listOf("BOLACHA MARIA", "PESSEGO", "MANGA", "BATATA", "CEREJA", "ESCOVA DENTES")

        val found = find(names = names, rows = rows).filter { it.sure }
        assertEquals(names, found.map { it.item.name })
    }

    @Test
    fun oneRowIsNeverTwoThings() {
        val found = find(names = listOf("Eggs", "Ovos", "Free range eggs"))

        assertEquals(1, found.size)
        assertTrue(found.single().sure)
    }

    @Test
    fun onlyWhatIsStillToBuyIsLookedFor() {
        val shopping = ShoppingSnapshotDomain(
            lists = listOf(
                ShoppingListDomain(id = "home", name = "Groceries"),
                ShoppingListDomain(id = "old", name = "Old", archived = true),
            ),
            items = listOf(
                item(id = "ticked", name = "Ovos").copy(checked = true),
                item(id = "archived", name = "Abacate").copy(listId = "old"),
                item(id = "heading", name = "Café"),
                item(id = "under", name = "Pão").copy(parentId = "heading"),
            ),
        )

        val found = BoughtItemMatchingDomain.find(shopping = shopping, rows = receipt)

        assertEquals(listOf("under"), found.map { it.item.id })
    }

    private fun sure(names: List<String>): Set<String> =
        find(names = names).filter { it.sure }.map { it.item.name }.toSet()

    private fun find(
        names: List<String>,
        rows: List<String> = receipt,
    ): List<BoughtItemDomain> =
        BoughtItemMatchingDomain.find(
            shopping = ShoppingSnapshotDomain(
                lists = listOf(ShoppingListDomain(id = "home", name = "Groceries")),
                items = names.mapIndexed { index, name -> item(id = "$index", name = name) },
            ),
            rows = rows,
        )

    private fun item(id: String, name: String): ShoppingItemDomain =
        ShoppingItemDomain(
            id = id,
            name = name,
            quantity = "",
            category = "Other",
            checked = false,
            listId = "home",
            version = 1,
        )
}
