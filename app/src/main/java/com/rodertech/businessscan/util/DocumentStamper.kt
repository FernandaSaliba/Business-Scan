package com.rodertech.businessscan.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.content.res.Resources
import androidx.core.graphics.scale

object DocumentStamper {

    fun stampSignature(
        documentBitmap: Bitmap,
        signatureBitmap: Bitmap,
        screenOffsetX: Float,
        screenOffsetY: Float,
        displayedWidth: Float,
        displayedHeight: Float
    ): Bitmap {
        val resultBitmap = documentBitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(resultBitmap)

        val safeDisplayedWidth = displayedWidth.coerceAtLeast(1f)
        val safeDisplayedHeight = displayedHeight.coerceAtLeast(1f)

        // Calcula a proporção entre a imagem real de alta resolução e o tamanho exibido na tela
        val scaleX = documentBitmap.width.toFloat() / safeDisplayedWidth
        val scaleY = documentBitmap.height.toFloat() / safeDisplayedHeight

        // Redimensiona a assinatura proporcionalmente à largura visual (220dp) e ao documento real
        val density = Resources.getSystem().displayMetrics.density
        val visualSignatureWidthPx = 220f * density
        val targetSignatureWidth = (visualSignatureWidthPx * scaleX).toInt().coerceAtLeast(1)
        val safeSigWidth = signatureBitmap.width.coerceAtLeast(1).toFloat()
        val ratio = targetSignatureWidth.toFloat() / safeSigWidth
        val targetSignatureHeight = (signatureBitmap.height * ratio).toInt().coerceAtLeast(1)

        // Mapeia a posição da tela para a coordenada real mantendo dentro dos limites do documento
        val maxRealX = (documentBitmap.width - targetSignatureWidth).coerceAtLeast(0).toFloat()
        val maxRealY = (documentBitmap.height - targetSignatureHeight).coerceAtLeast(0).toFloat()
        val realX = (screenOffsetX * scaleX).coerceIn(0f, maxRealX)
        val realY = (screenOffsetY * scaleY).coerceIn(0f, maxRealY)

        val scaledSignature = signatureBitmap.scale(
            width = targetSignatureWidth,
            height = targetSignatureHeight,
            filter = true
        )

        // Carimba a assinatura no Canvas
        canvas.drawBitmap(scaledSignature, realX, realY, null)

        return resultBitmap
    }
}