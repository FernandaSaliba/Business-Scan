package com.rodertech.businessscan.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import androidx.exifinterface.media.ExifInterface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignatureCaptureScreen(
    onNavigateBack: () -> Unit,
    onProceedToPlacement: (Bitmap, Bitmap) -> Unit
) {
    val context = LocalContext.current

    var documentUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    // Controle do desenho da assinatura e tamanho real do Canvas em pixels
    val path = remember { Path() }
    var pathVersion by remember { mutableIntStateOf(0) }
    var isSignatureDrawn by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 300)) }

    // Launcher para escolher o documento base na galeria
    val documentGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            documentUri = uri
            Toast.makeText(context, "Documento selecionado!", Toast.LENGTH_SHORT).show()
        }
    }

    val backgroundColor = Color(0xFF1B1F38)
    val cardBackgroundColor = Color(0xFF282D4F)
    val buttonPurpleColor = Color(0xFF6C5CE7)
    val goldColor = Color(0xFFFFC107)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Cabeçalho com botão de voltar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val backInteraction = remember { MutableInteractionSource() }
                val isBackPressed by backInteraction.collectIsPressedAsState()
                val backScale by animateFloatAsState(targetValue = if (isBackPressed) 0.92f else 1f, label = "backScale")

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .scale(backScale)
                        .background(cardBackgroundColor, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            interactionSource = backInteraction,
                            indication = null,
                            onClick = onNavigateBack
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Assinatura Digital de Documentos",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Card 1: Desenhar Assinatura na Tela
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1. Desenhe sua Assinatura",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = goldColor
                        )

                        // Botão para limpar a assinatura
                        IconButton(
                            onClick = {
                                path.reset()
                                pathVersion++
                                isSignatureDrawn = false
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Limpar",
                                tint = Color.LightGray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Use o dedo ou caneta stylus para assinar no quadro branco abaixo.",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Quadro de Desenho (Canvas)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .background(Color.White, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .onSizeChanged { size ->
                                    if (size.width > 0 && size.height > 0) {
                                        canvasSize = size
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            path.moveTo(offset.x, offset.y)
                                            pathVersion++
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            path.lineTo(change.position.x, change.position.y)
                                            pathVersion++
                                            isSignatureDrawn = true
                                        }
                                    )
                                }
                        ) {
                            @Suppress("UNUSED_EXPRESSION")
                            pathVersion
                            drawPath(
                                path = path,
                                color = Color.Black,
                                style = Stroke(width = 6f)
                            )
                        }
                    }
                }
            }

            // Card 2: Selecionar Documento Destino
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "2. Selecionar Documento", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = goldColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Escolha o documento na galeria onde a assinatura será aplicada.", fontSize = 12.sp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    val docInteraction = remember { MutableInteractionSource() }
                    val isDocPressed by docInteraction.collectIsPressedAsState()
                    val docScale by animateFloatAsState(targetValue = if (isDocPressed) 0.96f else 1f, label = "docScale")

                    Button(
                        onClick = { documentGalleryLauncher.launch("image/*") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .scale(docScale),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = buttonPurpleColor),
                        interactionSource = docInteraction
                    ) {
                        Text("📁 Escolher Documento da Galeria", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Card 3: Avançar para Posicionamento
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "3. Posicionar e Assinar", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = goldColor)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Avance para posicionar a assinatura exatamente onde desejar no documento.", fontSize = 12.sp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))

                    val saveInteraction = remember { MutableInteractionSource() }
                    val isSavePressed by saveInteraction.collectIsPressedAsState()
                    val saveScale by animateFloatAsState(targetValue = if (isSavePressed) 0.96f else 1f, label = "saveScale")

                    Button(
                        onClick = {
                            val currentUri = documentUri

                            if (!isSignatureDrawn || currentUri == null) {
                                Toast.makeText(context, "Desenhe a assinatura e escolha um documento primeiro.", Toast.LENGTH_LONG).show()
                                return@Button
                            }

                            try {
                                val signatureBitmap = generateBitmapFromPath(
                                    path = path,
                                    width = canvasSize.width,
                                    height = canvasSize.height
                                )

                                val docBitmap = decodeSampledBitmapFromUri(context, currentUri)

                                if (docBitmap != null) {
                                    onProceedToPlacement(signatureBitmap, docBitmap)
                                } else {
                                    Toast.makeText(context, "Erro ao carregar o documento.", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Erro: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .scale(saveScale),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71)),
                        interactionSource = saveInteraction
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AVANÇAR PARA POSICIONAR", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// Carrega imagens grandes da galeria sem estourar a memória RAM e respeitando a orientação EXIF
private fun decodeSampledBitmapFromUri(
    context: android.content.Context,
    uri: Uri
): Bitmap? {
    val maxDimension = 2048
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }

    var inSampleSize = 1
    if (options.outHeight > maxDimension || options.outWidth > maxDimension) {
        while ((options.outHeight / inSampleSize) > maxDimension || (options.outWidth / inSampleSize) > maxDimension) {
            inSampleSize *= 2
        }
    }

    val finalOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
    val rawBitmap = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, finalOptions)
    } ?: return null

    val orientation = context.contentResolver.openInputStream(uri)?.use {
        ExifInterface(it).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
    } ?: ExifInterface.ORIENTATION_NORMAL

    val matrix = android.graphics.Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
    }

    return if (!matrix.isIdentity) {
        val rotatedBitmap = Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
        if (rotatedBitmap !== rawBitmap && !rawBitmap.isRecycled) {
            rawBitmap.recycle()
        }
        rotatedBitmap
    } else {
        rawBitmap
    }
}

// Função auxiliar para converter o desenho em um Bitmap limpo e transparente
private fun generateBitmapFromPath(
    path: Path,
    width: Int,
    height: Int
): Bitmap {
    val safeWidth = width.coerceAtLeast(1)
    val safeHeight = height.coerceAtLeast(1)

    val bitmap = createBitmap(safeWidth, safeHeight, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)

    val paint = Paint().apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 6f
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    val androidPath = path.asAndroidPath()
    val bounds = android.graphics.RectF()
    androidPath.computeBounds(bounds, true)

    canvas.drawPath(androidPath, paint)

    if (!bounds.isEmpty && bounds.width() > 0 && bounds.height() > 0) {
        val padding = 20f
        val left = (bounds.left - padding).coerceAtLeast(0f).toInt()
        val top = (bounds.top - padding).coerceAtLeast(0f).toInt()
        val right = (bounds.right + padding).coerceAtMost(safeWidth.toFloat()).toInt()
        val bottom = (bounds.bottom + padding).coerceAtMost(safeHeight.toFloat()).toInt()

        val cropWidth = (right - left).coerceAtLeast(1)
        val cropHeight = (bottom - top).coerceAtLeast(1)

        val croppedBitmap = Bitmap.createBitmap(bitmap, left, top, cropWidth, cropHeight)
        if (croppedBitmap !== bitmap && !bitmap.isRecycled) {
            bitmap.recycle()
        }
        return croppedBitmap
    }

    return bitmap
}