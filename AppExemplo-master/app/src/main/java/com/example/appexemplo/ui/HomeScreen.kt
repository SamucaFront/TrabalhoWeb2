package com.example.appexemplo.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appexemplo.ui.components.MetricCard
import com.example.appexemplo.ui.theme.*

@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhite)
            .verticalScroll(scrollState)
    ) {

        // ── HEADER ──────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1A3BE8), Color(0xFF2D54E8), Color(0xFF4A6DF5))
                    )
                )
                .padding(horizontal = 24.dp)
                .padding(top = 64.dp, bottom = 36.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            "Ola, Bem vindo",
                            color = White.copy(alpha = 0.75f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "Painel de Empréstimos",
                            color = White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                    }

                    // Avatar iniciais
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(White.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "GM",
                            color = White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Total em aberto em destaque
                Text(
                    "Total em aberto",
                    color = White.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "R$ ${String.format("%.2f", viewModel.totalEmAberto)}",
                    color = White,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )

                Spacer(Modifier.height(20.dp))

                // Chips de resumo rápido
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryChip(
                        label = "${viewModel.qtdAtivos} ativos",
                        color = White.copy(alpha = 0.15f)
                    )
                    SummaryChip(
                        label = "${viewModel.qtdPagos} pagos",
                        color = White.copy(alpha = 0.15f)
                    )
                }
            }
        }

        // ── CARDS DE MÉTRICAS ────────────────────────────────────
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(24.dp))

            Text(
                "Resumo financeiro",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.1.sp
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    label = "EMPRESTADO",
                    value = "R$ ${String.format("%.2f", viewModel.totalEmprestado)}",
                    tintColor = Accent,
                    faintColor = AccentFaint,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "RECEBIDO",
                    value = "R$ ${String.format("%.2f", viewModel.totalRecebido)}",
                    tintColor = Green,
                    faintColor = GreenFaint,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Card de lucro — destaque maior
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = White
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "LUCRO LÍQUIDO",
                            color = Green,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "R$ ${String.format("%.2f", viewModel.lucroTotal)}",
                            color = TextPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.5).sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GreenFaint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📈", fontSize = 22.sp)
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // ── AÇÕES RÁPIDAS ────────────────────────────────────
            Text(
                "Ações rápidas",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard(
                    icon = "➕",
                    title = "Novo empréstimo",
                    subtitle = "Registrar saída",
                    bgColor = AccentFaint,
                    onClick = { navController.navigate("adicionar") },
                    modifier = Modifier.weight(1f)
                )
                ActionCard(
                    icon = "📋",
                    title = "Ver todos",
                    subtitle = "Empréstimos ativos",
                    bgColor = Surface1,
                    onClick = { navController.navigate("extrato") },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SummaryChip(label: String, color: androidx.compose.ui.graphics.Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun ActionCard(
    icon: String,
    title: String,
    subtitle: String,
    bgColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = White,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 20.sp)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TextSecond, fontSize = 12.sp)
        }
    }
}