package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiApiClient
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())

    // --- State Streams ---
    val allAccounts: StateFlow<List<Account>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Exchange Rates (Base YER) ---
    private val _usdToYerRate = MutableStateFlow(1500.0)
    val usdToYerRate: StateFlow<Double> = _usdToYerRate.asStateFlow()

    private val _sarToYerRate = MutableStateFlow(400.0)
    val sarToYerRate: StateFlow<Double> = _sarToYerRate.asStateFlow()

    // --- Security PIN / Lock ---
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    private val _userPin = MutableStateFlow("1234")
    val userPin: StateFlow<String> = _userPin.asStateFlow()

    val isPinRequired = MutableStateFlow(false) // Whether biometric/PIN lock is active

    // --- Custom Invoice Header Configurations (RTL Arabic) ---
    val logoTitle = MutableStateFlow("مؤسسة المحرابي للتجارة")
    val merchantName = MutableStateFlow("المحاسب الشامل برو")
    val merchantPhone = MutableStateFlow("+967 771 882 233")
    val merchantAddress = MutableStateFlow("اليمن - صنعاء - شارع الستين")
    val invoiceTerms = MutableStateFlow("البضاعة المباعة لا تُستبدل ولا تُرد بعد مرور ٣ أيام. شكراً لثقتكم.")

    // --- Active Role (Admin vs Cashier) ---
    private val _currentRole = MutableStateFlow("ADMIN") // "ADMIN" or "CASHIER"
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    // --- Gemini AI Assistant state ---
    private val _aiResponse = MutableStateFlow("")
    val aiResponse: StateFlow<String> = _aiResponse.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // --- Scanning/Simulations state ---
    val scannedItemCode = MutableStateFlow("")

    init {
        viewModelScope.launch {
            // Seed database with beautiful commercial transactions on first launching
            repository.seedDataIfEmpty()
        }
    }

    // --- Main Calculations with Accounts with Balances ---
    val accountsWithBalances: StateFlow<List<AccountWithBalance>> = combine(
        allAccounts,
        allTransactions
    ) { accounts, transactions ->
        accounts.map { account ->
            val accountTransactions = transactions.filter { it.accountId == account.id }
            
            var totalDebt = 0.0  // مستحقات العملاء
            var totalCredit = 0.0 // ديون الموردين

            accountTransactions.forEach { tx ->
                when (tx.type) {
                    "SALE" -> {
                        // بيع آجل: العميل مدين بالقيمة المتبقية
                        totalDebt += tx.debtAmount
                    }
                    "PAYMENT_IN" -> {
                        // قبض سداد من عميل: يقلل ديونه
                        totalDebt -= tx.paidAmount
                    }
                    "PURCHASE" -> {
                        // شراء آجل: للمورد دائنية بالباقي
                        totalCredit += tx.debtAmount
                    }
                    "PAYMENT_OUT" -> {
                        // صرف سداد للمورد: يقلل ديننا له
                        totalCredit -= tx.paidAmount
                    }
                }
            }

            // Ensure we don't display negative values arbitrarily, net positive is standard
            val netVal = if (account.type == "CUSTOMER_DEBTOR") totalDebt else totalCredit

            AccountWithBalance(
                account = account,
                totalDebt = if (account.type == "CUSTOMER_DEBTOR") maxOf(0.0, totalDebt) else 0.0,
                totalCredit = if (account.type == "SUPPLIER_CREDITOR") maxOf(0.0, totalCredit) else 0.0,
                netBalance = netVal,
                transactionsCount = accountTransactions.size
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Operations ---
    fun addAccount(
        name: String,
        phone: String,
        type: String,
        creditLimit: Double,
        currency: String,
        status: String,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val samePhone = allAccounts.value.any { it.phone == phone && it.currency == currency }
            if (name.trim().isNotEmpty()) {
                val newAccount = Account(
                    name = name.trim(),
                    phone = phone.trim(),
                    type = type,
                    creditLimit = creditLimit,
                    currency = currency,
                    status = status,
                    notes = notes.trim()
                )
                repository.insertAccount(newAccount)
            }
        }
    }

    fun modifyAccount(account: Account) {
        viewModelScope.launch {
            repository.updateAccount(account.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun deleteAccount(accountId: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (_currentRole.value == "ADMIN") {
                repository.deleteAccountById(accountId)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun addTransaction(
        accountId: Int,
        statement: String,
        amount: Double,
        price: Double,
        discount: Double,
        paid: Double,
        type: String,
        currency: String
    ) {
        viewModelScope.launch {
            val total = (amount * price) - discount
            val remainder = total - paid
            val transaction = Transaction(
                accountId = accountId,
                statement = statement.trim(),
                amount = amount,
                price = price,
                discount = discount,
                total = total,
                paidAmount = paid,
                debtAmount = if (remainder > 0) remainder else 0.0,
                type = type,
                currency = currency
            )
            repository.insertTransaction(transaction)
            
            // Auto update Account updatedAt timestamp
            val account = allAccounts.value.find { it.id == accountId }
            if (account != null) {
                repository.updateAccount(account.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun deleteTransaction(transactionId: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            if (_currentRole.value == "ADMIN") {
                repository.deleteTransactionById(transactionId)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun setExchangeRates(usdRate: Double, sarRate: Double) {
        _usdToYerRate.value = usdRate
        _sarToYerRate.value = sarRate
    }

    fun setRole(role: String) {
        _currentRole.value = role
    }

    fun submitPin(pin: String): Boolean {
        return if (pin == _userPin.value) {
            _isAppLocked.value = false
            true
        } else {
            false
        }
    }

    fun setPin(newPin: String) {
         _userPin.value = newPin
    }

    fun setLockActive(active: Boolean) {
        isPinRequired.value = active
        if (!active) {
            _isAppLocked.value = false
        }
    }

    fun lockApp() {
        if (isPinRequired.value) {
            _isAppLocked.value = true
        }
    }

    // --- Gemini Financial Assistant ---
    fun askAiAssistant(userMessage: String = "") {
        _isAiLoading.value = true
        _aiResponse.value = ""
        viewModelScope.launch {
            try {
                // Compile beautiful localized JSON payload summarizing the finances
                val accountsList = accountsWithBalances.value
                val transactionsList = allTransactions.value

                val accountsArray = JSONArray()
                accountsList.forEach { item ->
                    val obj = JSONObject().apply {
                        put("id", item.account.id)
                        put("name", item.account.name)
                        put("type", item.account.type)
                        put("currency", item.account.currency)
                        put("creditLimit", item.account.creditLimit)
                        put("status", item.account.status)
                        put("computedDebt", item.totalDebt)
                        put("computedCredit", item.totalCredit)
                    }
                    accountsArray.put(obj)
                }

                val transactionsArray = JSONArray()
                // Take latest 15 transactions
                transactionsList.take(15).forEach { item ->
                    val obj = JSONObject().apply {
                        put("accountId", item.accountId)
                        put("statement", item.statement)
                        put("total", item.total)
                        put("paid", item.paidAmount)
                        put("debt", item.debtAmount)
                        put("type", item.type)
                        put("currency", item.currency)
                    }
                    transactionsArray.put(obj)
                }

                val response = GeminiApiClient.analyzeFinancials(
                    accountsDataJson = accountsArray.toString(2),
                    transactionsDataJson = transactionsArray.toString(2),
                    userMessage = userMessage
                )
                _aiResponse.value = response
            } catch (e: Exception) {
                _aiResponse.value = "فشل تحليل البيانات: ${e.message}"
            } finally {
                _isAiLoading.value = false
            }
        }
    }
}

// --- Data class representing accounts with evaluated stats ---
data class AccountWithBalance(
    val account: Account,
    val totalDebt: Double, // المبلغ المطلوب منه (مستحقاتنا لديه) للعملاء
    val totalCredit: Double, // مستحقاته علينا للموردين
    val netBalance: Double, // الرصيد الصافي بالعملة الخاصة بالحساب
    val transactionsCount: Int
)
