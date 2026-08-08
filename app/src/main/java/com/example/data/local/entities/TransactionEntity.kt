package com.example.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.models.Category
import com.example.domain.models.PaymentMethod
import com.example.domain.models.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: Category,
    val date: Long,
    val paymentMethod: PaymentMethod,
    val notes: String? = null
)
