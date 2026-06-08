package com.example.appexemplo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "loans")
data class LoanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val value: Double,
    val valorComJuros: Double,
    val juros: Double,
    val date: String,
    val dataPagamento: String,
    val isPaid: Boolean = false,
    val dataBaixa: String? = null
)