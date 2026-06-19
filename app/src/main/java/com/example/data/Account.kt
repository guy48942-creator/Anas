package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val type: String, // "CUSTOMER_DEBTOR" (عميل - مدين) or "SUPPLIER_CREDITOR" (مورد - دائن)
    val creditLimit: Double, // سقف الدين
    val currency: String, // "YER" (ريال يمني), "SAR" (ريال سعودي), "USD" (دولار أمريكي)
    val status: String, // "ACTIVE" (نشط), "VIP" (هام جداً), "STRUGGLING" (متعثر)
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
