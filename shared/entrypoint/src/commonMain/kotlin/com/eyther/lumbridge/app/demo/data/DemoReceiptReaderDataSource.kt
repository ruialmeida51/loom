package com.eyther.lumbridge.app.demo.data

import com.eyther.lumbridge.core.domain.today
import com.eyther.lumbridge.core.domain.wrapper.AppResult
import com.eyther.lumbridge.features.receipts.domain.datasource.ReceiptReaderDataSource
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptLineDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlinx.coroutines.delay
import kotlinx.io.bytestring.ByteString

private const val READING_MILLIS = 1_200L
private const val LINE_HEIGHT = 20.0
private const val PAPER_WIDTH = 300.0

/** Whatever the photo shows, the sample house has just been to the market. */
internal class DemoReceiptReaderDataSource : ReceiptReaderDataSource {
    override suspend fun read(photo: ByteString): AppResult<ReceiptPrintDomain> {
        delay(READING_MILLIS)
        val rows = listOf(
            "MERCADO DA VILA",
            today().toString(),
            "BEB AVEIA BARISTA 2,19",
            "CAFE GRAO 250G 4,99",
            "TOM CHERRY 250G 1,79",
            "PAO MISTURA 1,95",
            "DETERG LOICA 3,29",
            "OVOS SOLO M 12 2,49",
            "QUEIJO FATIAS 2,89",
            "TOTAL A PAGAR 19,59",
        )
        return AppResult.Success(
            ReceiptPrintDomain(
                lines = rows.mapIndexed { index, text ->
                    val y = index * LINE_HEIGHT * 2
                    ReceiptLineDomain(
                        text = text,
                        startX = 0.0,
                        startY = y,
                        endX = PAPER_WIDTH,
                        endY = y,
                        height = LINE_HEIGHT,
                    )
                },
            ),
        )
    }
}
