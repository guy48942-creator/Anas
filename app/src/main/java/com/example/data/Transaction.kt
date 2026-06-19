package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accountId: Int, // رابط بجدول الحسابات
    val date: Long = System.currentTimeMillis(),
    val statement: String, // البيان
    val amount: Double, // الكمية
    val price: Double, // السعر
    val discount: Double, // الخصم-الإضافة
    val total: Double, // الإجمالي = (الكمية * السعر) - الخصم
    val paidAmount: Double, // المدفوع نقداً
    val debtAmount: Double, // بقية الآجل
    val type: String, // "PAYMENT_IN" (قبض), "PAYMENT_OUT" (صرف), "SALE" (بيع آجل), "PURCHASE" (شراء آجل)
    val currency: String,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
