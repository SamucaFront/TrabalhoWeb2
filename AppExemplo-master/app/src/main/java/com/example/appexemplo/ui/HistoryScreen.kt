package com.example.appexemplo.ui

import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appexemplo.ui.components.*
import com.example.appexemplo.ui.theme.*

@Composable
fun HistoryScreen(navController: NavController, viewModel: MainViewModel) {

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Ativos", "Pagos", "Todos")

    val listaFiltrada = remember(selectedTab, viewModel.listaDeEmprestimos.toList()) {
        when (selectedTab) {
            0 -> viewModel.listaDeEmprestimos.filter { it.status == LoanStatus.ATIVO }
            1 -> viewModel.listaDeEmprestimos.filter { it.status == LoanStatus.PAGO }
            else -> viewModel.listaDeEmprestimos.toList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(OffWhite)
    ) {

        // ── TOP BAR ─────────────────────────────────────────────
        LoanTopBar(
            title = "Empréstimos",
            onBack = { navController.popBackStack() },
            backIcon = Icons.AutoMirrored.Filled.ArrowBack,
            action = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentFaint)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "${viewModel.listaDeEmprestimos.size} total",
                        color = Accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )

        // ── ABAS ────────────────────────────────────────────────
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.padding(horizontal = 20.dp),
            containerColor = Surface1,
            contentColor = Accent,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier
                        .tabIndicatorOffset(tabPositions[selectedTab])
                        .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)),
                    color = Accent,
                    height = 3.dp
                )
            },
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    },
                    selectedContentColor = Accent,
                    unselectedContentColor = TextSecond
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── SUMÁRIO DA ABA ───────────────────────────────────────
        if (listaFiltrada.isNotEmpty()) {
            val totalAba = listaFiltrada.sumOf { it.valorComJuros }
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${listaFiltrada.size} empréstimo(s)",
                    color = TextSecond,
                    fontSize = 13.sp
                )
                Text(
                    "Total: R$ ${String.format("%.2f", totalAba)}",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // ── LISTA ────────────────────────────────────────────────
        if (listaFiltrada.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📭", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Nenhum empréstimo aqui",
                        color = TextSecond,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(listaFiltrada, key = { it.id }) { loan ->
                    LoanCard(
                        loan = loan,
                        onDarBaixa = { viewModel.darBaixa(loan.id) },
                        onRemover = { viewModel.removerEmprestimo(loan.id) }
                    )
                }
            }
        }
    }
}

// ── CARD DE EMPRÉSTIMO ───────────────────────────────────────────
@Composable
private fun LoanCard(
    loan: Loan,
    onDarBaixa: () -> Unit,
    onRemover: () -> Unit
) {
    val isPaid = loan.status == LoanStatus.PAGO

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = White,
        shadowElevation = 0.dp
    ) {
        Column {
            // Linha superior
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(top = 18.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar inicial do devedor
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isPaid) GreenFaint else AccentFaint),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = loan.devedor.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        color = if (isPaid) Green else Accent,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        loan.devedor,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Emprestado em ${loan.dataEmprestimo}",
                        color = TextHint,
                        fontSize = 11.sp
                    )
                }

                StatusChip(isPaid = isPaid)
            }

            SubtleDivider()

            // Valores
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LoanValueItem(
                    label = "Emprestado",
                    value = "R$ ${String.format("%.2f", loan.valorEmprestado)}",
                    color = TextSecond
                )
                LoanValueItem(
                    label = "Juros",
                    value = "${String.format("%.1f", loan.juros)}%",
                    color = Amber
                )
                LoanValueItem(
                    label = "A receber",
                    value = "R$ ${String.format("%.2f", loan.valorComJuros)}",
                    color = if (isPaid) Green else Accent
                )
            }

            if (loan.dataPagamento.isNotEmpty() || loan.dataBaixa != null) {
                SubtleDivider()
                Row(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (loan.dataPagamento.isNotEmpty()) {
                        Text(
                            "Vencimento: ${loan.dataPagamento}",
                            color = TextHint,
                            fontSize = 11.sp
                        )
                    }
                    if (loan.dataBaixa != null) {
                        Text(
                            "✅ Pago em ${loan.dataBaixa}",
                            color = Green,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            SubtleDivider()

            // Ações
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isPaid) {
                    Button(
                        onClick = onDarBaixa,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GreenFaint,
                            contentColor = Green
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Text(
                            "Dar Baixa",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                IconButton(
                    onClick = onRemover,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RedFaint)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Excluir",
                        tint = Red,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LoanValueItem(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(label, color = TextHint, fontSize = 10.sp, letterSpacing = 0.3.sp)
        Spacer(Modifier.height(2.dp))
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}