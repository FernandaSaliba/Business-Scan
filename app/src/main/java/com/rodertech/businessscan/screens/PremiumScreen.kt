package com.rodertech.businessscan.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rodertech.businessscan.util.BillingManager
import com.rodertech.businessscan.data.UserPreferences
import kotlinx.coroutines.launch
import com.rodertech.businessscan.model.Business

enum class PlanoType { MENSAL, ANUAL }

@Composable
fun PremiumScreen(
    business: Business? = null,
    onBackClick: () -> Unit = {},
    onSubscribeSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val userPreferences = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()
    val isAlreadyPremium by userPreferences.isPremiumFlow.collectAsState(initial = false)

    val billingManager = remember {
        BillingManager(context) { isSubscribed: Boolean ->
            scope.launch {
                userPreferences.setPremiumStatus(isSubscribed)
            }
            if (isSubscribed) {
                onSubscribeSuccess()
            }
        }
    }

    LaunchedEffect(Unit) {
        billingManager.checkActiveSubscriptions()
    }

    DisposableEffect(Unit) {
        onDispose {
            billingManager.endConnection()
        }
    }

    var planoSelecionado by remember { mutableStateOf(PlanoType.ANUAL) }
    var isLoading by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0F172A))) {
        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp).verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(42.dp).background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
            ) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Desbloqueie o BusinessScan Pro 👑", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)

            if (business != null && business.name.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "A consultar relatório de: ${business.name}",
                    fontSize = 12.sp,
                    color = Color(0xFF818CF8),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            PlanOptionCard(
                title = "Plano Mensal",
                subtitle = "Cancele a qualquer momento",
                price = "R$ 29,90/mês",
                isSelected = planoSelecionado == PlanoType.MENSAL,
                onClick = { planoSelecionado = PlanoType.MENSAL }
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlanOptionCard(
                title = "Plano Anual (Economize 35%)",
                subtitle = "Faturado R$ 238,80 anualmente",
                price = "R$ 19,90/mês",
                subPrice = "Total: R$ 238,80/ano",
                badgeText = "MAIS POPULAR",
                isSelected = planoSelecionado == PlanoType.ANUAL,
                onClick = { planoSelecionado = PlanoType.ANUAL }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Tudo o que você terá acesso:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    BenefitRow(text = "Digitalização e Leitura Inteligente (OCR)")
                    BenefitRow(text = "Assinatura Digital automática via RG")
                    BenefitRow(text = "Quadro de Sócios e Administradores (QSA)")
                    BenefitRow(text = "Capital Social e Faturamento Estimado")
                    BenefitRow(text = "Score de Risco Fiscal e Histórico de Alertas")
                    BenefitRow(text = "Segurança Criptografada e Backup em Nuvem")
                    BenefitRow(text = "Exportação ilimitada de relatórios em PDF")
                    BenefitRow(text = "Consultas ilimitadas sem anúncios")
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            Button(
                onClick = {
                    if (isAlreadyPremium) {
                        Toast.makeText(context, "Você já possui o BusinessScan Pro ativo!", Toast.LENGTH_SHORT).show()
                        onSubscribeSuccess()
                    } else if (activity != null) {
                        isLoading = true
                        billingManager.launchPurchaseFlow(activity, planoSelecionado)
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ isLoading = false }, 2000)
                    }
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(),
                modifier = Modifier.fillMaxWidth().height(54.dp).background(brush = Brush.horizontalGradient(colors = listOf(Color(0xFFD97706), Color(0xFFB45309))), shape = RoundedCornerShape(14.dp))
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                else Text(
                    text = if (isAlreadyPremium) "PLANO PRO JÁ ATIVO" else "ASSINAR AGORA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PlanOptionCard(
    title: String,
    subtitle: String,
    price: String,
    subPrice: String? = null,
    badgeText: String? = null,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFF818CF8) else Color.Transparent
    val backgroundColor = if (isSelected) Color(0xFF312E81).copy(alpha = 0.5f) else Color(0xFF1E293B)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier
            .fillMaxWidth()
            .border(width = if (isSelected) 2.dp else 0.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (badgeText != null) {
                Surface(color = Color(0xFFD97706), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(6.dp, 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Text(text = subtitle, fontSize = 11.sp, color = Color.LightGray)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = price, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFFFBBF24))
                    if (subPrice != null) {
                        Text(text = subPrice, fontSize = 10.sp, color = Color.LightGray, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun BenefitRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, fontSize = 12.sp, color = Color.LightGray)
    }
}