package com.eyther.lumbridge.features.receipts.domain

import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemDomain
import com.eyther.lumbridge.features.receipts.domain.model.BoughtItemsDomain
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
            "Papel de cozinha", "Vinho tinto", "Tea", "Chá", "Sal", "Salmão", "Batteries", "Gift for Ana",
            "https://example.com/lamp", "🎉", "12",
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

        val found = BoughtItemsDomain.find(shopping = shopping, rows = receipt)

        assertEquals(listOf("under"), found.map { it.item.id })
    }

    private fun sure(names: List<String>): Set<String> =
        find(names = names).filter { it.sure }.map { it.item.name }.toSet()

    private fun find(names: List<String>): List<BoughtItemDomain> =
        BoughtItemsDomain.find(
            shopping = ShoppingSnapshotDomain(
                lists = listOf(ShoppingListDomain(id = "home", name = "Groceries")),
                items = names.mapIndexed { index, name -> item(id = "$index", name = name) },
            ),
            rows = receipt,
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
