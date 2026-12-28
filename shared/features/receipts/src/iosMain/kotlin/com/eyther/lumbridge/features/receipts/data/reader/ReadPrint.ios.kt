package com.eyther.lumbridge.features.receipts.data.reader

import com.eyther.lumbridge.features.receipts.domain.model.ReceiptLineDomain
import com.eyther.lumbridge.features.receipts.domain.model.ReceiptPrintDomain
import kotlin.math.hypot
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.CValue
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreGraphics.CGPoint
import platform.CoreGraphics.CGSize
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.create
import platform.UIKit.UIImage
import platform.Vision.VNBarcodeObservation
import platform.Vision.VNBarcodeSymbologyQR
import platform.Vision.VNDetectBarcodesRequest
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNRecognizeTextRequest
import platform.Vision.VNRecognizedText
import platform.Vision.VNRecognizedTextObservation
import platform.Vision.VNRequestTextRecognitionLevelAccurate

/** Apple's own Vision reader, which is part of the phone. */
@OptIn(ExperimentalForeignApi::class)
internal actual suspend fun readPrint(photo: ByteArray): ReceiptPrintDomain {
    val data = photo.toData()
    val size = UIImage.imageWithData(data)?.size
        ?: throw IllegalArgumentException(UNREADABLE_PHOTO)
    val text = VNRecognizeTextRequest().apply {
        recognitionLevel = VNRequestTextRecognitionLevelAccurate
        recognitionLanguages = listOf("pt-BR", "en-US")
        // Tills shorten words, and correcting "DETERG" to a real word would lose it.
        usesLanguageCorrection = false
    }
    val codes = VNDetectBarcodesRequest().apply { symbologies = listOf(VNBarcodeSymbologyQR) }
    VNImageRequestHandler(data = data, options = emptyMap<Any?, Any?>())
        .perform(requests = listOf(codes, text))
    return ReceiptPrintDomain(
        codes = codes.results.orEmpty()
            .filterIsInstance<VNBarcodeObservation>()
            .mapNotNull { it.payloadStringValue },
        lines = text.results.orEmpty()
            .filterIsInstance<VNRecognizedTextObservation>()
            .mapNotNull { it.toDomain(size = size) },
    )
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun VNImageRequestHandler.perform(requests: List<Any>) {
    memScoped {
        val error = alloc<ObjCObjectVar<NSError?>>()
        if (!performRequests(requests, error.ptr))
            throw IllegalStateException(error.value?.localizedDescription)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun VNRecognizedTextObservation.toDomain(size: CValue<CGSize>): ReceiptLineDomain? {
    val best = topCandidates(1u).firstOrNull() as VNRecognizedText? ?: return null
    val (topLeftX, topLeftY) = topLeft.inPicture(size = size)
    val (topRightX, topRightY) = topRight.inPicture(size = size)
    val (bottomLeftX, bottomLeftY) = bottomLeft.inPicture(size = size)
    val (bottomRightX, bottomRightY) = bottomRight.inPicture(size = size)
    return ReceiptLineDomain(
        text = best.string,
        startX = (topLeftX + bottomLeftX) / 2,
        startY = (topLeftY + bottomLeftY) / 2,
        endX = (topRightX + bottomRightX) / 2,
        endY = (topRightY + bottomRightY) / 2,
        height = hypot(x = topLeftX - bottomLeftX, y = topLeftY - bottomLeftY),
    )
}

/** Vision counts from the bottom, and from 0 to 1 both ways whatever the picture's shape. */
@OptIn(ExperimentalForeignApi::class)
private fun CValue<CGPoint>.inPicture(size: CValue<CGSize>): Pair<Double, Double> {
    val (width, height) = size.useContents { width to height }
    return useContents { x * width to (1 - y) * height }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toData(): NSData {
    if (isEmpty()) return NSData()
    return usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }
}
