package com.example.appexemplo.ui

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class LoanStatus { ATIVO, PAGO }

data class Loan(
    val id: Int,
    val devedor: String,
    val valorEmprestado: Double,
    val valorComJuros: Double,
    val juros: Double,
    val dataEmprestimo: String,
    val dataPagamento: String,
    var status: LoanStatus = LoanStatus.ATIVO,
    var dataBaixa: String? = null
)

class MainViewModel : ViewModel() {

    val listaDeEmprestimos = mutableStateListOf<Loan>()

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    // ── DERIVADOS ────────────────────────────────────────────────
    val totalEmprestado by derivedStateOf {
        listaDeEmprestimos.sumOf { it.valorEmprestado }
    }

    val totalRecebido by derivedStateOf {
        listaDeEmprestimos
            .filter { it.status == LoanStatus.PAGO }
            .sumOf { it.valorComJuros }
    }

    val totalEmAberto by derivedStateOf {
        listaDeEmprestimos
            .filter { it.status == LoanStatus.ATIVO }
            .sumOf { it.valorComJuros }
    }

    val lucroTotal by derivedStateOf {
        listaDeEmprestimos
            .filter { it.status == LoanStatus.PAGO }
            .sumOf { it.valorComJuros - it.valorEmprestado }
    }

    val qtdAtivos by derivedStateOf {
        listaDeEmprestimos.count { it.status == LoanStatus.ATIVO }
    }

    val qtdPagos by derivedStateOf {
        listaDeEmprestimos.count { it.status == LoanStatus.PAGO }
    }

    // ── OPERAÇÕES ────────────────────────────────────────────────
    fun adicionarEmprestimo(
        devedor: String,
        valorEmprestado: String,
        jurosPercent: String,
        dataPagamento: String
    ) {
        val valor = valorEmprestado.replace(",", ".").toDoubleOrNull() ?: return
        val juros = jurosPercent.replace(",", ".").toDoubleOrNull() ?: 0.0
        val valorFinal = valor * (1 + juros / 100)

        val novoId = if (listaDeEmprestimos.isEmpty()) 1
        else (listaDeEmprestimos.maxOfOrNull { it.id } ?: 0) + 1

        listaDeEmprestimos.add(
            Loan(
                id = novoId,
                devedor = devedor.trim(),
                valorEmprestado = valor,
                valorComJuros = valorFinal,
                juros = juros,
                dataEmprestimo = dateFormat.format(Date()),
                dataPagamento = dataPagamento,
                status = LoanStatus.ATIVO
            )
        )
    }

    fun darBaixa(id: Int) {
        val index = listaDeEmprestimos.indexOfFirst { it.id == id }
        if (index != -1) {
            val loan = listaDeEmprestimos[index]
            listaDeEmprestimos[index] = loan.copy(
                status = LoanStatus.PAGO,
                dataBaixa = dateFormat.format(Date())
            )
        }
    }

    fun removerEmprestimo(id: Int) {
        listaDeEmprestimos.removeAll { it.id == id }
    }

    fun getLoanById(id: Int): Loan? = listaDeEmprestimos.find { it.id == id }
}