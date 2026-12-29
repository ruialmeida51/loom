package com.eyther.lumbridge.features.receipts.domain

import com.eyther.lumbridge.features.receipts.domain.model.ReceiptDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptLineDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate

class ReceiptTest {
    private val today = LocalDate(2026, 12, 28)

    @Test
    fun theCodeGivesTheExactTotalAndDay() {
        val receipt = receipt(
            "PADARIA CENTRAL, LDA",
            "TOTAL 99,99",
            code = "A:123456789*B:999999990*C:PT*D:FS*E:N*F:20261227*G:FS 1/2*H:ABCD-2*I1:PT" +
                "*N:1.20*O:23.47*Q:abcd*R:1234",
        )

        assertEquals(2347, receipt.totalMinor)
        assertEquals(LocalDate(2026, 12, 27), receipt.day)
    }

    @Test
    fun aRefundIsNotAPurchase() {
        val receipt = receipt(
            "Loja",
            "PAO MISTURA 5,00",
            "TOTAL 5,00",
            code = "A:123456789*D:NC*F:20261227*O:5.00",
        )

        assertTrue(receipt.refund)
        assertNull(receipt.totalMinor)
        assertEquals(emptyList(), receipt.itemRows)
    }

    @Test
    fun theWordTotalAmongTheThingsBoughtDoesNotEndThem() {
        val receipt = receipt(
            "QTD DESCRICAO PRECO TOTAL",
            "COLGATE TOTAL 2,99",
            "PAO MISTURA 1,95",
            "TOTAL 4,94",
            "OBRIGADO PELA VISITA",
        )

        assertEquals(494, receipt.totalMinor)
        assertTrue("PAO MISTURA" in receipt.itemRows)
        assertFalse("OBRIGADO PELA VISITA" in receipt.itemRows)
    }

    @Test
    fun aStreetIsNotTheShopItIsNamedAfter() {
        val cafe = receipt("CAFE CENTRAL", "Rua de Santa Apolonia 12", "SUMO 2,00", "TOTAL 2,00")
        assertEquals("Cafe Central", cafe.shop)
        assertFalse("CAFE CENTRAL" in cafe.itemRows)
        assertTrue("SUMO" in cafe.itemRows)
        assertEquals("Lidl", receipt("Lidl & Cia, Av. da Liberdade").shop)
    }

    @Test
    fun anotherCodeSaysNothing() {
        listOf("https://example.com/win", "", "A:1*F:*O:").forEach { code ->
            assertNull(receipt("Loja", code = code).totalMinor, code)
        }
    }

    @Test
    fun aPrintedReceiptIsReadWithoutItsCode() {
        val receipt = receipt(
            "Pingo Doce - Distribuicao Alimentar, S.A.",
            "NIF 500000000  Tel. 210000000",
            "27/12/2026 18:42",
            "C ABACATE HASS KG 2,38",
            "TOM CHERRY 250G 1,79",
            "2 X 0,99",
            "SUBTOTAL 25,17",
            "TOTAL POUPANCA 1,70",
            "TOTAL A PAGAR 23, 47",
            "TOTAL IVA 1,33",
            "MULTIBANCO 23,47",
            "Trocas ate 27/01/2027",
        )

        assertEquals(2347, receipt.totalMinor)
        assertEquals(LocalDate(2026, 12, 27), receipt.day)
        assertEquals("Pingo Doce", receipt.shop)
        assertTrue(receipt.groceries)
        assertTrue("ABACATE HASS KG" in receipt.itemRows, receipt.itemRows.toString())
        assertTrue("TOM CHERRY 250G" in receipt.itemRows)
        assertFalse(receipt.itemRows.any { "PAGAR" in it || "MULTIBANCO" in it })
    }

    @Test
    fun aTotalBeforeADiscountGivesWayToWhatWasPaid() {
        val discounted = receipt("TOTAL 20,00", "DESCONTO 2,00", "TOTAL A PAGAR 18,00")
        assertEquals(1800, discounted.totalMinor)
        assertEquals(123_450, receipt("T0TAL 1.234,50").totalMinor)
        assertEquals(1250, receipt("TOTAL", "12.50").totalMinor)
        assertEquals(990, receipt("CARTAO VISA 9,90").totalMinor)
    }

    @Test
    fun whatAPhoneReallyReadsIsUnderstood() {
        // As ML Kit read a photo held a little crooked, with a space missing in the total.
        val lines = listOf(
            ReceiptLineDomain("MERCADO DA VILA", 136.0, 144.0, 578.0, 159.0, 40.0),
            ReceiptLineDomain("Data 27/12/2026", 131.0, 276.0, 518.0, 287.0, 44.0),
            ReceiptLineDomain("ABACATE HASS", 123.0, 404.5, 492.0, 415.5, 39.1),
            ReceiptLineDomain("PAO MISTURA", 141.5, 534.0, 449.5, 547.0, 46.1),
            ReceiptLineDomain("TOTALA PAGAR", 115.0, 663.5, 492.0, 677.5, 39.1),
            ReceiptLineDomain("2,38", 906.0, 436.0, 996.0, 436.0, 44.0),
            ReceiptLineDomain("1,95", 901.5, 565.0, 991.5, 566.0, 46.0),
            ReceiptLineDomain("4,33", 894.5, 694.5, 985.5, 694.5, 45.0),
        )
        val receipt = ReceiptDomain.from(print = ReceiptPrintDomain(lines = lines), today = today)

        assertEquals(433, receipt.totalMinor)
        assertEquals(LocalDate(2026, 12, 27), receipt.day)
        assertEquals("Mercado da Vila", receipt.shop)
        assertEquals(listOf("ABACATE HASS", "PAO MISTURA"), receipt.itemRows.takeLast(2))
    }

    @Test
    fun aTotalIsFoundWithoutItsSpaces() {
        listOf("TOTALAPAGAR 4,33", "VALORA PAGAR 4,33", "TOTAL EUR 4,33", "TOTALEUR 4,33")
            .forEach { row -> assertEquals(433, receipt(row).totalMinor, row) }
        assertNull(receipt("TOTALIVA 1,20").totalMinor)
    }

    @Test
    fun aMissingTotalStaysMissing() {
        val receipt = receipt("Cafe da Esquina", "IVA 23% 1,20", "TOTAL IVA 1,20", "2 cafes 1,40")

        assertNull(receipt.totalMinor)
        assertNull(receipt.day)
        assertEquals("Cafe da Esquina", receipt.shop)
    }

    @Test
    fun aSmallShopIsNamedAtTheTopOfThePaper() {
        assertEquals("Mercado da Vila", receipt("*** MERCADO DA VILA ***", "Rua Nova 3").shop)
        assertEquals("Padaria Central", receipt("PADARIA CENTRAL, LDA.", "Fatura").shop)
        assertEquals("Quiosque do Rio", receipt("FATURA FS 1/2", "QUIOSQUE DO RIO").shop)
        assertNull(receipt("NIF 500000000", "FATURA", "www.example.pt").shop)
    }

    @Test
    fun aThingWithAPriceIsNotTheShop() {
        val receipt = receipt("NIF 500000000", "PAO MISTURA 1,95", "TOTAL 1,95")

        assertNull(receipt.shop)
        assertEquals("PAO MISTURA", receipt.itemRows.last())
    }

    @Test
    fun onlyAPossibleDayIsUsed() {
        assertEquals(LocalDate(2026, 12, 3), receipt("Data: 2026-12-03 10:00").day)
        assertEquals(LocalDate(2026, 12, 3), receipt("03.12.26").day)
        assertNull(receipt("31/02/2026").day)
        assertNull(receipt("Validade 01/03/2027").day)
        assertNull(receipt("27/12/2019").day)
    }

    @Test
    fun aTiltedPhotoKeepsEachPriceBesideItsName() {
        val names = listOf("ABACATE HASS", "PAO MISTURA", "OVOS SOLO M", "TOTAL A PAGAR")
        val prices = listOf("2,38", "1,95", "2,49", "6,82")
        listOf(-0.35, -0.1, 0.0, 0.1, 0.35).forEach { angle ->
            // Read in no particular order.
            val lines = names.mapIndexed { row, name -> line(name, 40.0, row * 30.0, 200.0, angle) } +
                prices.mapIndexed { row, price -> line(price, 600.0, row * 30.0, 60.0, angle) }
            val rows = ReceiptPrintDomain(lines = lines.reversed()).rows()

            assertEquals(names.zip(prices) { name, price -> "$name $price" }, rows, "$angle")
        }
    }

    private fun line(
        text: String,
        x: Double,
        y: Double,
        width: Double,
        angle: Double,
    ): ReceiptLineDomain =
        ReceiptLineDomain(
            text = text,
            startX = x * cos(angle) - y * sin(angle),
            startY = x * sin(angle) + y * cos(angle),
            endX = (x + width) * cos(angle) - y * sin(angle),
            endY = (x + width) * sin(angle) + y * cos(angle),
            height = 22.0,
        )

    private fun receipt(vararg rows: String, code: String? = null): ReceiptDomain =
        ReceiptDomain.from(
            print = ReceiptPrintDomain(
                lines = rows.mapIndexed { row, text -> line(text, 0.0, row * 30.0, 300.0, 0.0) },
                codes = listOfNotNull(code),
            ),
            today = today,
        )
}
