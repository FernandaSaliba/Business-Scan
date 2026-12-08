package com.rodertech.businessscan.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rodertech.businessscan.model.Business
import com.rodertech.businessscan.util.RewardedAdManager
import com.rodertech.businessscan.data.UserPreferences
import com.rodertech.businessscan.viewmodel.SearchUiState
import com.rodertech.businessscan.viewmodel.SearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onLogout: () -> Unit = {},
    onOpenPremium: (Business?) -> Unit = {},
    onNavigateToSignature: () -> Unit = {},
    onNavigateToCnpjSearch: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToOcr: () -> Unit = {},
    searchViewModel: SearchViewModel = viewModel()
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val userPreferences = remember { UserPreferences(context) }

    // Leitura correta do fluxo ou estado premium do UserPreferences
    val isPremium by userPreferences.isPremiumFlow.collectAsState(initial = false)

    val rewardedManager = remember { RewardedAdManager(context) }

    var showUnlockDialogFor by remember { mutableStateOf<String?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        showExitDialog = true
    }

    LaunchedEffect(Unit) {
        rewardedManager.loadAd()
    }

    val uiState by searchViewModel.uiState.collectAsState()
    val currentBusiness = (uiState as? SearchUiState.Success)?.business

    val backgroundColor = Color(0xFF1B1F38)
    val cardBackgroundColor = Color(0xFF282D4F)
    val buttonPurpleColor = Color(0xFF6C5CE7)
    val premiumCardBg = Color(0xFF1E223D)
    val goldColor = Color(0xFFFFC107)
    val orangeButtonColor = Color(0xFFE67E22)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botão Sair com efeito de escala ao tocar
                    val logoutInteraction = remember { MutableInteractionSource() }
                    val isLogoutPressed by logoutInteraction.collectIsPressedAsState()
                    val logoutScale by animateFloatAsState(targetValue = if (isLogoutPressed) 0.94f else 1f, label = "logoutScale")

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC3545)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.scale(logoutScale),
                        interactionSource = logoutInteraction
                    ) {
                        Text("Sair", color = Color.White, fontWeight = FontWeight.Normal, fontSize = 13.sp)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BusinessScan",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            if (isPremium) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = goldColor.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "PRO",
                                        color = goldColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Consulta e Inteligência Cadastral",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }

                    // Botão de Configurações com efeito de escala ao tocar
                    val settingsInteraction = remember { MutableInteractionSource() }
                    val isSettingsPressed by settingsInteraction.collectIsPressedAsState()
                    val settingsScale by animateFloatAsState(targetValue = if (isSettingsPressed) 0.92f else 1f, label = "settingsScale")

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .scale(settingsScale)
                            .background(cardBackgroundColor, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = settingsInteraction,
                                indication = null,
                                onClick = onNavigateToSettings
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configurações",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "🏢 Consulta de CNPJ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Pesquise dados cadastrais, situação e QSA de empresas.",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Botão Acessar Consulta de CNPJ com efeito de escala
                        val cnpjInteraction = remember { MutableInteractionSource() }
                        val isCnpjPressed by cnpjInteraction.collectIsPressedAsState()
                        val cnpjScale by animateFloatAsState(targetValue = if (isCnpjPressed) 0.96f else 1f, label = "cnpjScale")

                        Button(
                            onClick = onNavigateToCnpjSearch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .scale(cnpjScale),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = buttonPurpleColor),
                            interactionSource = cnpjInteraction
                        ) {
                            Text(
                                text = "ACESSAR CONSULTA DE CNPJ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                                text = "📷 Digitalização Inteligente (OCR)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            if (!isPremium) {
                                Surface(
                                    color = goldColor.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "PRO",
                                        color = goldColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Extraia textos e dados de documentos instantaneamente.",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botão OCR com efeito de escala
                        val ocrInteraction = remember { MutableInteractionSource() }
                        val isOcrPressed by ocrInteraction.collectIsPressedAsState()
                        val ocrScale by animateFloatAsState(targetValue = if (isOcrPressed) 0.96f else 1f, label = "ocrScale")

                        Button(
                            onClick = {
                                if (isPremium) {
                                    onNavigateToOcr()
                                } else {
                                    showUnlockDialogFor = "OCR Inteligente"
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .scale(ocrScale),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = buttonPurpleColor),
                            interactionSource = ocrInteraction
                        ) {
                            Text(
                                text = if (isPremium) "SELECIONAR DOCUMENTO PARA OCR" else "Reconhecimento Óptico de Caracteres",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }

                        if (searchViewModel.isProcessingOcr) {
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = goldColor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Lendo documento...", color = Color.LightGray, fontSize = 11.sp)
                        }

                        if (searchViewModel.textoOcrResult.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Texto extraído:",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = backgroundColor,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = searchViewModel.textoOcrResult,
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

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
                                text = "✍️ Assinatura Digital via RG",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            if (!isPremium) {
                                Surface(
                                    color = goldColor.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "PRO",
                                        color = goldColor,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cadastre sua assinatura para anexá-la automaticamente em relatórios.",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Botão Assinatura Digital com efeito de escala
                        val signInteraction = remember { MutableInteractionSource() }
                        val isSignPressed by signInteraction.collectIsPressedAsState()
                        val signScale by animateFloatAsState(targetValue = if (isSignPressed) 0.96f else 1f, label = "signScale")

                        Button(
                            onClick = {
                                if (isPremium) {
                                    onNavigateToSignature()
                                } else {
                                    showUnlockDialogFor = "Assinatura Digital"
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .scale(signScale),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = buttonPurpleColor),
                            interactionSource = signInteraction
                        ) {
                            Text(
                                text = if (isPremium) "CONFIGURAR ASSINATURA" else "Assinatura Digital",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!isPremium) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = premiumCardBg),
                        border = BorderStroke(1.dp, goldColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "✨ Vantagens do Plano Premium",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = goldColor
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            val vantagens = listOf(
                                "Digitalização e Leitura Inteligente (OCR)",
                                "Assinatura Digital de documentos via RG",
                                "Análise completa de quadro sócio-administrador (QSA)",
                                "Estimativa de faturamento e faixa de capital social",
                                "Consultas ilimitadas sem anúncios"
                            )

                            vantagens.forEach { vantagem ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "✓ ",
                                        color = Color(0xFF2ECC71),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = vantagem,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botão Seja Premium com efeito de escala
                    val premiumInteraction = remember { MutableInteractionSource() }
                    val isPremiumPressed by premiumInteraction.collectIsPressedAsState()
                    val premiumScale by animateFloatAsState(targetValue = if (isPremiumPressed) 0.96f else 1f, label = "premiumScale")

                    Button(
                        onClick = { onOpenPremium(currentBusiness) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .scale(premiumScale),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = orangeButtonColor),
                        interactionSource = premiumInteraction
                    ) {
                        Text(
                            text = "👑 SEJA PREMIUM AGORA",
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                containerColor = cardBackgroundColor,
                title = {
                    Text(
                        text = "Sair do aplicativo",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Você deseja sair do aplicativo?",
                        color = Color.LightGray
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showExitDialog = false
                            activity?.finish()
                        }
                    ) {
                        Text("Sair", color = goldColor, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showExitDialog = false }
                    ) {
                        Text("Cancelar", color = Color.LightGray)
                    }
                }
            )
        }

        if (showUnlockDialogFor != null) {
            UnlockDialog(
                featureTitle = showUnlockDialogFor!!,
                onDismiss = { showUnlockDialogFor = null },
                onWatchAd = { showUnlockDialogFor = null },
                onWatchAdForOcr = {
                    showUnlockDialogFor = null
                    rewardedManager.showAd {
                        onNavigateToOcr()
                    }
                },
                onWatchAdForSignature = {
                    showUnlockDialogFor = null
                    rewardedManager.showAd {
                        onNavigateToSignature()
                    }
                },
                onGoPremium = {
                    showUnlockDialogFor = null
                    onOpenPremium(currentBusiness)
                }
            )
        }
    }
}