package com.rodertech.businessscan.util

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.core.graphics.scale

object DocumentStamper {

    fun stampSignature(
        documentBitmap: Bitmap,
        signatureBitmap: Bitmap,
        screenOffsetX: Float,
        screenOffsetY: Float,
        displayedWidth: Float,
        displayedHeight: Float,
        signatureVisualWidthPx: Float? = null
    ): Bitmap {
        val resultBitmap = documentBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(resultBitmap)

        val safeDisplayedWidth = displayedWidth.coerceAtLeast(1f)
        val safeDisplayedHeight = displayedHeight.coerceAtLeast(1f)

        // Proporção entre o bitmap real do documento e a área exata exibida na tela
        val scaleX = documentBitmap.width.toFloat() / safeDisplayedWidth
        val scaleY = documentBitmap.height.toFloat() / safeDisplayedHeight

        // Usa a mesma largura visual em pixels renderizada na tela (ou fallback pela densidade do sistema)
        val visualSignatureWidthPx = signatureVisualWidthPx
            ?: (220f * android.content.res.Resources.getSystem().displayMetrics.density)

        val targetSignatureWidth = (visualSignatureWidthPx * scaleX)
            .toInt()
            .coerceIn(1, documentBitmap.width.coerceAtLeast(1))

        // Mesma proporção de aspecto usada na SignaturePlacementScreen
        val safeSigWidth = signatureBitmap.width.coerceAtLeast(1).toFloat()
        val safeSigHeight = signatureBitmap.height.coerceAtLeast(1).toFloat()
        val clampedAspectRatio = (safeSigWidth / safeSigHeight).coerceIn(0.5f, 4f)

        val targetSignatureHeight = (targetSignatureWidth / clampedAspectRatio)
            .toInt()
            .coerceIn(1, documentBitmap.height.coerceAtLeast(1))

        val maxRealX = (documentBitmap.width - targetSignatureWidth).coerceAtLeast(0).toFloat()
        val maxRealY = (documentBitmap.height - targetSignatureHeight).coerceAtLeast(0).toFloat()

        val realX = (screenOffsetX * scaleX).coerceIn(0f, maxRealX)
        val realY = (screenOffsetY * scaleY).coerceIn(0f, maxRealY)

        val scaledSignature = signatureBitmap.scale(
            width = targetSignatureWidth,
            height = targetSignatureHeight,
            filter = true
        )

        canvas.drawBitmap(scaledSignature, realX, realY, null)

        if (scaledSignature !== signatureBitmap && !scaledSignature.isRecycled) {
            scaledSignature.recycle()
        }

        return resultBitmap
    }
}