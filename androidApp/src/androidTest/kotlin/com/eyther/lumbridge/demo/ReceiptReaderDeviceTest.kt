package com.eyther.lumbridge.demo

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.eyther.lumbridge.core.domain.wrapper.getOrThrow
import com.eyther.lumbridge.features.receipts.data.reader.PhoneReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptDomain
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import kotlinx.io.bytestring.ByteString
import org.junit.Assert.assertEquals
import org.junit.Test

/** The preview app only pretends to read, so this is where ML Kit itself runs. */
class ReceiptReaderDeviceTest {
    @Test
    fun aPrintedReceiptIsReadOnThePhone() = runBlocking {
        val photo = photoOf(
            "MERCADO DA VILA" to "",
            "Data 27/12/2026" to "",
            "ABACATE HASS" to "2,38",
            "PAO MISTURA" to "1,95",
            "TOTAL A PAGAR" to "4,33",
        )
        val print = PhoneReceiptReaderDataSource().read(photo = photo).getOrThrow()
        val receipt = ReceiptDomain.from(print = print, today = LocalDate(2026, 12, 28))
        // The receipt is made up, so a failure may say what was read on it.
        val read = print.lines.joinToString(separator = "\n")

        assertEquals(read, 433L, receipt.totalMinor)
        assertEquals(read, LocalDate(2026, 12, 27), receipt.day)
        assertEquals(read, "Mercado da Vila", receipt.shop)
        assertEquals(read, listOf("ABACATE HASS", "PAO MISTURA"), receipt.itemRows.takeLast(2))
    }

    /** Names on the left and prices far to the right, held a little crooked. */
    private fun photoOf(vararg rows: Pair<String, String>): ByteString {
        val bitmap = Bitmap.createBitmap(1200, 1000, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        canvas.rotate(2f, 600f, 500f)
        val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 52f
            typeface = Typeface.SANS_SERIF
        }
        rows.forEachIndexed { index, (name, price) ->
            val y = 180f + index * 130f
            canvas.drawText(name, 120f, y, ink)
            canvas.drawText(price, 900f, y, ink)
        }
        val jpeg = ByteArrayOutputStream().use { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
            output.toByteArray()
        }
        bitmap.recycle()
        return ByteString(jpeg)
    }
}
