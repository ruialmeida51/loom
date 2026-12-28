package com.eyther.lumbridge.features.receipts.data.reader

import android.graphics.BitmapFactory
import android.graphics.Point
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptLineDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.hypot
import kotlinx.coroutines.suspendCancellableCoroutine

/** ML Kit with the readers built into the app, so it works offline and from the first photo. */
internal actual suspend fun readPrint(photo: ByteArray): ReceiptPrintDomain {
    val bitmap = BitmapFactory.decodeByteArray(photo, 0, photo.size)
        ?: throw IllegalArgumentException(UNREADABLE_PHOTO)
    val image = InputImage.fromBitmap(bitmap, 0)
    val onlyQrCodes = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()
    return BarcodeScanning.getClient(onlyQrCodes).use { codeReader ->
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).use { textReader ->
            ReceiptPrintDomain(
                codes = codeReader.process(image).await().mapNotNull { it.rawValue },
                lines = textReader
                    .process(image)
                    .await()
                    .textBlocks
                    .flatMap { it.lines }
                    .mapNotNull { it.toDomain() },
            )
        }
    }
}

private fun Text.Line.toDomain(): ReceiptLineDomain? {
    val corners = cornerPoints ?: return null
    if (corners.size != CORNERS) return null
    val (topLeft, topRight, bottomRight, bottomLeft) = corners
    return ReceiptLineDomain(
        text = text,
        startX = middle(topLeft.x, bottomLeft.x),
        startY = middle(topLeft.y, bottomLeft.y),
        endX = middle(topRight.x, bottomRight.x),
        endY = middle(topRight.y, bottomRight.y),
        height = topLeft.distanceTo(bottomLeft),
    )
}

private const val CORNERS = 4

private fun middle(first: Int, second: Int): Double = (first + second) / 2.0

private fun Point.distanceTo(other: Point): Double =
    hypot(x = (x - other.x).toDouble(), y = (y - other.y).toDouble())

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { continuation.resume(it) }
    addOnFailureListener { continuation.resumeWithException(it) }
    addOnCanceledListener { continuation.cancel() }
}
