package com.rodertech.businessscan.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class OnboardingStep(
    val badge: String,
    val title: String,
    val description: String,
    val tip: String
)

@Composable
fun OnboardingScreen(
    onFinishOnboarding: () -> Unit
) {
    val steps = remember {
        listOf(
            OnboardingStep(
                badge = "🏢 CONSULTA EMPRESARIAL",
                title = "Dados de Empresas em Segundos",
                description = "Consulte situação cadastral, quadro societário (QSA) e informações essenciais diretamente pelo CNPJ.",
                tip = "Dica: ideal para validar parceiros, fornecedores e clientes antes de fechar negócio."
            ),
            OnboardingStep(
                badge = "📷 DIGITALIZAÇÃO & OCR",
                title = "Extraia Textos de Documentos",
                description = "Capture ou selecione imagens de documentos e extraia o conteúdo de forma rápida e prática.",
                tip = "Dica: garanta boa iluminação e foco nítido para melhorar a leitura do texto."
            ),
            OnboardingStep(
                badge = "✍️ ASSINATURA DIGITAL",
                title = "Assine e Posicione com Precisão",
                description = "Desenhe sua assinatura na tela, arraste até o ponto exato do documento e gere o arquivo final.",
                tip = "Dica: ajuste o posicionamento com calma antes de confirmar a assinatura."
            )
        )
    }

    var currentStep by remember { mutableIntStateOf(0) }
    val step = steps[currentStep]
    val isLastStep = currentStep == steps.lastIndex

    val backgroundColor = Color(0xFF1B1F38)
    val cardBackgroundColor = Color(0xFF282D4F)
    val buttonPurpleColor = Color(0xFF6C5CE7)
    val goldColor = Color(0xFFFFC107)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Topo: botão Pular
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Pular",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onFinishOnboarding() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Centro: Card do passo atual
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = goldColor.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = step.badge,
                        color = goldColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBackgroundColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = step.title,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = step.description,
                            color = Color.LightGray,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = backgroundColor,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = step.tip,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Indicadores de página
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        val active = index == currentStep
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) goldColor else Color.Gray.copy(alpha = 0.4f))
                        )
                    }
                }
            }

            // Rodapé: botões Voltar / Próximo ou Começar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Anterior", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                val actionInteraction = remember { MutableInteractionSource() }
                val isActionPressed by actionInteraction.collectIsPressedAsState()
                val actionScale by animateFloatAsState(
                    targetValue = if (isActionPressed) 0.96f else 1f,
                    label = "onboardingActionScale"
                )

                Button(
                    onClick = {
                        if (!isLastStep) {
                            currentStep++
                        } else {
                            onFinishOnboarding()
                        }
                    },
                    modifier = Modifier
                        .weight(if (currentStep > 0) 1.4f else 1f)
                        .height(50.dp)
                        .scale(actionScale),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLastStep) Color(0xFF2ECC71) else buttonPurpleColor
                    ),
                    interactionSource = actionInteraction
                ) {
                    Text(
                        text = if (isLastStep) "COMEÇAR AGORA" else "PRÓXIMO",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

