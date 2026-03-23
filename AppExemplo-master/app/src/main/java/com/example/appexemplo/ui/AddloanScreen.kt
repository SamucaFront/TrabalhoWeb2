package com.example.appexemplo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanScreen(navController: NavController, viewModel: MainViewModel) {
    var devedor by remember { mutableStateOf("") }
    var valor by remember { mutableStateOf("") }
    var juros by remember { mutableStateOf("10") }
    var dataPagamento by remember { mutableStateOf("") }

    // CÁLCULO EM TEMPO REAL PARA A CAIXINHA
    val valorNum = valor.replace(",", ".").toDoubleOrNull() ?: 0.0
    val jurosNum = juros.replace(",", ".").toDoubleOrNull() ?: 0.0
    val valorTotal = valorNum * (1 + jurosNum / 100)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Novo Empréstimo", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()) // Resolve o botão sumindo
        ) {
            // CAIXINHA AZUL (CARD DE RESUMO)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(130.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3D7BFF)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Valor a receber", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text(
                        text = "R$ ${String.format("%.2f", valorTotal)}",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text("Inclui $juros% de juros", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }

            Text("Dados do empréstimo", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))

            // CAMPOS DO FORMULÁRIO
            OutlinedTextField(
                value = devedor,
                onValueChange = { devedor = it },
                label = { Text("NOME DO DEVEDOR") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = valor,
                onValueChange = { valor = it },
                label = { Text("VALOR EMPRESTADO (R$)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = juros,
                onValueChange = { juros = it },
                label = { Text("JUROS (%)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = dataPagamento,
                onValueChange = { dataPagamento = it },
                label = { Text("DATA PREVISTA (DD/MM/AAAA)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // BOTÃO DE REGISTRO
            Button(
                onClick = {
                    if (devedor.isNotEmpty() && valor.isNotEmpty()) {
                        // Usa a sua função da ViewModel com os 4 campos
                        viewModel.adicionarEmprestimo(devedor, valor, juros, dataPagamento)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3D7BFF))
            ) {
                Text("Registrar Empréstimo", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            // Espaço extra para o teclado não cobrir o botão ao digitar no último campo
            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}