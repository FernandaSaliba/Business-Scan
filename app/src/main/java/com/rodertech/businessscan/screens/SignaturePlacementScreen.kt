package com.rodertech.businessscan.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun SignaturePlacementScreen(
    documentBitmap: Bitmap,
    signatureBitmap: Bitmap,
    onConfirmPosition: (offsetX: Float, offsetY: Float, displayedWidth: Float, displayedHeight: Float) -> Unit
) {
    val density = LocalDensity.current

    var displayedWidth by remember { mutableFloatStateOf(1f) }
    var displayedHeight by remember { mutableFloatStateOf(1f) }
    var imageOffsetX by remember { mutableFloatStateOf(0f) }
    var imageOffsetY by remember { mutableFloatStateOf(0f) }

    var offsetX by remember { mutableFloatStateOf(100f) }
    var offsetY by remember { mutableFloatStateOf(100f) }
    var initializedPosition by remember { mutableStateOf(false) }

    val sigWidthPx = 220.dp
    val sigWidthInPixels = with(density) { sigWidthPx.toPx() }
    val sigAspectRatio = remember(signatureBitmap) {
        val w = signatureBitmap.width.coerceAtLeast(1).toFloat()
        val h = signatureBitmap.height.coerceAtLeast(1).toFloat()
        (w / h).coerceIn(0.5f, 4f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {
        // 1. Exibe o documento escaneado ao fundo com cálculo correto das dimensões e posição visíveis
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { containerSize ->
                    val containerW = containerSize.width.toFloat()
                    val containerH = containerSize.height.toFloat()

                    val bitmapW = documentBitmap.width.coerceAtLeast(1).toFloat()
                    val bitmapH = documentBitmap.height.coerceAtLeast(1).toFloat()

                    val containerRatio = containerW / containerH
                    val bitmapRatio = bitmapW / bitmapH

                    if (containerRatio > bitmapRatio) {
                        displayedHeight = containerH
                        displayedWidth = containerH * bitmapRatio
                        imageOffsetX = (containerW - displayedWidth) / 2f
                        imageOffsetY = 0f
                    } else {
                        displayedWidth = containerW
                        displayedHeight = containerW / bitmapRatio
                        imageOffsetX = 0f
                        imageOffsetY = (containerH - displayedHeight) / 2f
                    }

                    if (!initializedPosition) {
                        offsetX = imageOffsetX + (displayedWidth * 0.25f)
                        offsetY = imageOffsetY + (displayedHeight * 0.65f)
                        initializedPosition = true
                    } else {
                        val minX = imageOffsetX
                        val maxX = (imageOffsetX + displayedWidth - sigWidthInPixels).coerceAtLeast(minX)
                        val minY = imageOffsetY
                        val maxY = (imageOffsetY + displayedHeight - 40f).coerceAtLeast(minY)
                        offsetX = offsetX.coerceIn(minX, maxX)
                        offsetY = offsetY.coerceIn(minY, maxY)
                    }
                }
        ) {
            Image(
                bitmap = documentBitmap.asImageBitmap(),
                contentDescription = "Documento Escaneado",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // 2. Exibe a assinatura arrastável posicionada sobre o documento
            Image(
                bitmap = signatureBitmap.asImageBitmap(),
                contentDescription = "Assinatura Arrastável",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                    .width(sigWidthPx)
                    .aspectRatio(sigAspectRatio)
                    .pointerInput(imageOffsetX, imageOffsetY, displayedWidth, displayedHeight) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            val minX = imageOffsetX
                            val maxX = (imageOffsetX + displayedWidth - 40f).coerceAtLeast(minX)
                            val minY = imageOffsetY
                            val maxY = (imageOffsetY + displayedHeight - 40f).coerceAtLeast(minY)

                            offsetX = (offsetX + dragAmount.x).coerceIn(minX, maxX)
                            offsetY = (offsetY + dragAmount.y).coerceIn(minY, maxY)
                        }
                    }
            )
        }

        // 3. Botão de confirmação
        Button(
            onClick = {
                val relativeX = (offsetX - imageOffsetX).coerceIn(0f, displayedWidth)
                val relativeY = (offsetY - imageOffsetY).coerceIn(0f, displayedHeight)
                onConfirmPosition(relativeX, relativeY, displayedWidth, displayedHeight)
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(24.dp)
                .fillMaxWidth()
        ) {
            Text("Confirmar Posição e Assinar")
        }
    }
}