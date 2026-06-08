package com.example.appexemplo.ui

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appexemplo.LoanDao
import com.example.appexemplo.LoanEntity
import kotlinx.coroutines.launch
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

class MainViewModel(private val loanDao: LoanDao) : ViewModel() {

    var listaDeEmprestimos by mutableStateOf<List<Loan>>(emptyList())
        private set

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    init {
        viewModelScope.launch {
            loanDao.getAllLoans().collect { entities ->
                listaDeEmprestimos = entities.map { entity ->
                    Loan(
                        id = entity.id,
                        devedor = entity.clientName,
                        valorEmprestado = entity.value,
                        valorComJuros = entity.valorComJuros,
                        juros = entity.juros,
                        dataEmprestimo = entity.date,
                        dataPagamento = entity.dataPagamento,
                        status = if (entity.isPaid) LoanStatus.PAGO else LoanStatus.ATIVO,
                        dataBaixa = entity.dataBaixa
                    )
                }
            }
        }
    }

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

    fun adicionarEmprestimo(
        devedor: String,
        valorEmprestado: String,
        jurosPercent: String,
        dataPagamento: String
    ) {
        val valor = valorEmprestado.replace(",", ".").toDoubleOrNull() ?: return
        val juros = jurosPercent.replace(",", ".").toDoubleOrNull() ?: 0.0
        val valorFinal = valor * (1 + juros / 100)

        viewModelScope.launch {
            val entity = LoanEntity(
                clientName = devedor.trim(),
                value = valor,
                valorComJuros = valorFinal,
                juros = juros,
                date = dateFormat.format(Date()),
                dataPagamento = dataPagamento,
                isPaid = false,
                dataBaixa = null
            )
            loanDao.insertLoan(entity)
        }
    }

    fun darBaixa(id: Int) {
        val loan = listaDeEmprestimos.find { it.id == id } ?: return
        viewModelScope.launch {
            val entity = LoanEntity(
                id = loan.id,
                clientName = loan.devedor,
                value = loan.valorEmprestado,
                valorComJuros = loan.valorComJuros,
                juros = loan.juros,
                date = loan.dataEmprestimo,
                dataPagamento = loan.dataPagamento,
                isPaid = true,
                dataBaixa = dateFormat.format(Date())
            )
            loanDao.insertLoan(entity)
        }
    }

    fun removerEmprestimo(id: Int) {
        val loan = listaDeEmprestimos.find { it.id == id } ?: return
        viewModelScope.launch {
            val entity = LoanEntity(
                id = loan.id,
                clientName = loan.devedor,
                value = loan.valorEmprestado,
                valorComJuros = loan.valorComJuros,
                juros = loan.juros,
                date = loan.dataEmprestimo,
                dataPagamento = loan.dataPagamento,
                isPaid = loan.status == LoanStatus.PAGO,
                dataBaixa = loan.dataBaixa
            )
            loanDao.deleteLoan(entity)
        }
    }

    fun getLoanById(id: Int): Loan? = listaDeEmprestimos.find { it.id == id }
}