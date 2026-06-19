package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val appDao: AppDao) {

    val allAccounts: Flow<List<Account>> = appDao.getAllAccounts()
    val allTransactions: Flow<List<Transaction>> = appDao.getAllTransactions()

    fun getTransactionsForAccount(accountId: Int): Flow<List<Transaction>> =
        appDao.getTransactionsForAccount(accountId)

    fun getAccountById(id: Int): Flow<Account?> = appDao.getAccountById(id)

    suspend fun insertAccount(account: Account): Long = withContext(Dispatchers.IO) {
        appDao.insertAccount(account)
    }

    suspend fun updateAccount(account: Account) = withContext(Dispatchers.IO) {
        appDao.updateAccount(account)
    }

    suspend fun deleteAccountById(id: Int) = withContext(Dispatchers.IO) {
        appDao.deleteAccountById(id)
    }

    suspend fun insertTransaction(transaction: Transaction): Long = withContext(Dispatchers.IO) {
        appDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) = withContext(Dispatchers.IO) {
        appDao.updateTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Int) = withContext(Dispatchers.IO) {
        appDao.deleteTransactionById(id)
    }

    suspend fun seedDataIfEmpty() = withContext(Dispatchers.IO) {
        val accounts = appDao.getAllAccounts().first()
        if (accounts.isEmpty()) {
            // Seed beautiful default accounts (Arabic commercial styling)
            val customer1 = Account(
                name = "صالح محمد سالم (عميل)",
                phone = "771882233",
                type = "CUSTOMER_DEBTOR",
                creditLimit = 250000.0,
                currency = "YER",
                status = "VIP",
                notes = "عميل سوبرماركت جملة - ملتزم بالسداد"
            )
            val customer2 = Account(
                name = "أحمد حسين الكبسي",
                phone = "773112233",
                type = "CUSTOMER_DEBTOR",
                creditLimit = 50000.0,
                currency = "YER",
                status = "STRUGGLING",
                notes = "متأخر في الدفع - يرجى عدم تجاوز السقف الائتماني"
            )
            val supplier1 = Account(
                name = "مجموعة الأمل للتجارة العامة (مورد)",
                phone = "777123456",
                type = "SUPPLIER_CREDITOR",
                creditLimit = 15000.0, // بالدولار
                currency = "USD",
                status = "ACTIVE",
                notes = "الوكيل الرئيسي للمواد الغذائية والكماليات"
            )
            val supplier2 = Account(
                name = "مؤسسة الوفاق البرمجية",
                phone = "770555444",
                type = "SUPPLIER_CREDITOR",
                creditLimit = 10000.0, // بالريال السعودي
                currency = "SAR",
                status = "ACTIVE",
                notes = "مزود الخدمات الرقمية والاستضافة"
            )

            val c1Id = appDao.insertAccount(customer1).toInt()
            val c2Id = appDao.insertAccount(customer2).toInt()
            val s1Id = appDao.insertAccount(supplier1).toInt()
            val s2Id = appDao.insertAccount(supplier2).toInt()

            // Seed beautiful historical transactions
            // For Saleh (Customer YER)
            appDao.insertTransaction(
                Transaction(
                    accountId = c1Id,
                    statement = "بضاعة مواد غذائية متنوعة (كرتون مكرونة + زيت)",
                    amount = 10.0,
                    price = 15000.0,
                    discount = 5000.0,
                    total = 145000.0,
                    paidAmount = 100000.0,
                    debtAmount = 45000.0,
                    type = "SALE",
                    currency = "YER"
                )
            )
            appDao.insertTransaction(
                Transaction(
                    accountId = c1Id,
                    statement = "سداد دفعة نقدية من الحساب لفرع تعز",
                    amount = 1.0,
                    price = 30000.0,
                    discount = 0.0,
                    total = 30000.0,
                    paidAmount = 30000.0,
                    debtAmount = 0.0,
                    type = "PAYMENT_IN",
                    currency = "YER"
                )
            )

            // For Ahmad (Customer YER struggling)
            appDao.insertTransaction(
                Transaction(
                    accountId = c2Id,
                    statement = "أجهزة كهربائية (مروحة شحن + كشاف)",
                    amount = 2.0,
                    price = 28000.0,
                    discount = 1000.0,
                    total = 55000.0,
                    paidAmount = 10000.0,
                    debtAmount = 45000.0, // تجاوز الحد
                    type = "SALE",
                    currency = "YER"
                )
            )

            // For Alamal Trading (Supplier USD)
            appDao.insertTransaction(
                Transaction(
                    accountId = s1Id,
                    statement = "توريد شحنة زيوت طبخ وسمن ماليزي",
                    amount = 5.0,
                    price = 1200.0,
                    discount = 100.0,
                    total = 5900.0,
                    paidAmount = 2500.0,
                    debtAmount = 3400.0,
                    type = "PURCHASE",
                    currency = "USD"
                )
            )
            appDao.insertTransaction(
                Transaction(
                    accountId = s1Id,
                    statement = "سداد حوالة مالية عبر الصراف الكريمي",
                    amount = 1.0,
                    price = 1500.0,
                    discount = 0.0,
                    total = 1500.0,
                    paidAmount = 1500.0,
                    debtAmount = 0.0,
                    type = "PAYMENT_OUT",
                    currency = "USD"
                )
            )

            // For Wifaq (Supplier SAR)
            appDao.insertTransaction(
                Transaction(
                    accountId = s2Id,
                    statement = "تجديد اشتراك السيرفرات السحابية",
                    amount = 1.0,
                    price = 1200.0,
                    discount = 50.0,
                    total = 1150.0,
                    paidAmount = 1150.0,
                    debtAmount = 0.0,
                    type = "PURCHASE",
                    currency = "SAR"
                )
            )
        }
    }
}
