package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Account
import com.example.data.Transaction
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AccountsScreen(
    viewModel: AppViewModel,
    initialSelectedAccountId: Int? = null
) {
    val accountsWithBal by viewModel.accountsWithBalances.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val context = LocalContext.current
    val currentRole by viewModel.currentRole.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedTypeFilter by remember { mutableStateOf("ALL") } // "ALL", "CUSTOMER", "SUPPLIER"
    var selectedStatusFilter by remember { mutableStateOf("ALL") } // "ALL", "VIP", "ACTIVE", "STRUGGLING"
    var selectedCurrencyFilter by remember { mutableStateOf("ALL") } // "ALL", "YER", "USD", "SAR"

    var isAddingAccount by remember { mutableStateOf(false) }
    var selectedAccountForDetail by remember { mutableStateOf<AccountWithBalance?>(null) }

    // Form states for new Account
    var newAccName by remember { mutableStateOf("") }
    var newAccPhone by remember { mutableStateOf("") }
    var newAccType by remember { mutableStateOf("CUSTOMER_DEBTOR") } // "CUSTOMER_DEBTOR" or "SUPPLIER_CREDITOR"
    var newAccCreditLimit by remember { mutableStateOf("100000") }
    var newAccCurrency by remember { mutableStateOf("YER") } // YER, USD, SAR
    var newAccStatus by remember { mutableStateOf("ACTIVE") } // ACTIVE, VIP, STRUGGLING
    var newAccNotes by remember { mutableStateOf("") }

    // Automatically open account if passed from navigation
    LaunchedEffect(initialSelectedAccountId, accountsWithBal) {
        if (initialSelectedAccountId != null && initialSelectedAccountId > 0) {
            val matched = accountsWithBal.find { it.account.id == initialSelectedAccountId }
            if (matched != null) {
                selectedAccountForDetail = matched
            }
        }
    }

    // Filter accounts based on query and filters
    val filteredAccounts = accountsWithBal.filter { item ->
        val matchesSearch = item.account.name.contains(searchQuery, ignoreCase = true) || 
                            item.account.phone.contains(searchQuery)
        val matchesType = when (selectedTypeFilter) {
            "CUSTOMER" -> item.account.type == "CUSTOMER_DEBTOR"
            "SUPPLIER" -> item.account.type == "SUPPLIER_CREDITOR"
            else -> true
        }
        val matchesStatus = when (selectedStatusFilter) {
            "VIP" -> item.account.status == "VIP"
            "ACTIVE" -> item.account.status == "ACTIVE"
            "STRUGGLING" -> item.account.status == "STRUGGLING"
            else -> true
        }
        val matchesCurrency = when (selectedCurrencyFilter) {
            "YER" -> item.account.currency == "YER"
            "USD" -> item.account.currency == "USD"
            "SAR" -> item.account.currency == "SAR"
            else -> true
        }
        matchesSearch && matchesType && matchesStatus && matchesCurrency
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("accounts_screen"),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Spacer(modifier = Modifier.height(28.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إدارة الحسابات والجهات",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { isAddingAccount = true }
                    ) {
                        Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add account", tint = Color.White)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // --- Search and Filters Panel ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Search field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth().testTag("account_search_field"),
                        placeholder = { Text("ابحث باسم العميل أو رقم الهاتف...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    // Filters sliders (Horizontal scrolls)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Type filters
                        FilterChip(
                            selected = selectedTypeFilter == "ALL",
                            onClick = { selectedTypeFilter = "ALL" },
                            label = { Text("الكل", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedTypeFilter == "CUSTOMER",
                            onClick = { selectedTypeFilter = "CUSTOMER" },
                            label = { Text("عملاء (مدين)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedTypeFilter == "SUPPLIER",
                            onClick = { selectedTypeFilter = "SUPPLIER" },
                            label = { Text("موردين (دائن)", fontSize = 11.sp) }
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Currencies filters
                        FilterChip(
                            selected = selectedCurrencyFilter == "ALL",
                            onClick = { selectedCurrencyFilter = "ALL" },
                            label = { Text("كل العملات", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedCurrencyFilter == "YER",
                            onClick = { selectedCurrencyFilter = "YER" },
                            label = { Text("YER", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedCurrencyFilter == "USD",
                            onClick = { selectedCurrencyFilter = "USD" },
                            label = { Text("USD", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedCurrencyFilter == "SAR",
                            onClick = { selectedCurrencyFilter = "SAR" },
                            label = { Text("SAR", fontSize = 11.sp) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Status filters
                        FilterChip(
                            selected = selectedStatusFilter == "ALL",
                            onClick = { selectedStatusFilter = "ALL" },
                            label = { Text("كل الحالات", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedStatusFilter == "VIP",
                            onClick = { selectedStatusFilter = "VIP" },
                            label = { Text("VIP ⭐", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedStatusFilter == "ACTIVE",
                            onClick = { selectedStatusFilter = "ACTIVE" },
                            label = { Text("نشط ✅", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedStatusFilter == "STRUGGLING",
                            onClick = { selectedStatusFilter = "STRUGGLING" },
                            label = { Text("متعثر ⚠️", fontSize = 11.sp) }
                        )
                    }
                }
            }

            // --- Accounts List ---
            if (filteredAccounts.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1.0f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No accounts content",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(60.dp)
                        )
                        Text(
                            text = "لا توجد حسابات مطابقة للفلترة الحالية.",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1.0f).fillMaxWidth().padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredAccounts) { item ->
                        AccountItemCard(
                            item = item,
                            onClick = { selectedAccountForDetail = item }
                        )
                    }
                }
            }
        }
    }

    // --- DIALOG: Add New Account ---
    if (isAddingAccount) {
        AlertDialog(
            onDismissRequest = { isAddingAccount = false },
            title = {
                Text(
                    text = "إنشاء حساب تجاري جديد",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newAccName,
                        onValueChange = { newAccName = it },
                        label = { Text("اسم الحساب (مثال: محلات النور التجريبية)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = newAccPhone,
                        onValueChange = { newAccPhone = it },
                        label = { Text("رقم الهاتف (الواتساب)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true
                    )

                    Text("نوع الحساب:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { newAccType = "CUSTOMER_DEBTOR" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (newAccType == "CUSTOMER_DEBTOR") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (newAccType == "CUSTOMER_DEBTOR") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("عميل (مدين)", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { newAccType = "SUPPLIER_CREDITOR" },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (newAccType == "SUPPLIER_CREDITOR") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (newAccType == "SUPPLIER_CREDITOR") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مورد (دائن)", fontSize = 11.sp)
                        }
                    }

                    OutlinedTextField(
                        value = newAccCreditLimit,
                        onValueChange = { newAccCreditLimit = it },
                        label = { Text("السقف الائتماني (الحد الأقصى للدين)") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )

                    Text("عملة الحساب الأساسية:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("YER", "USD", "SAR").forEach { curr ->
                            Button(
                                onClick = { newAccCurrency = curr },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (newAccCurrency == curr) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(curr, fontSize = 11.sp)
                            }
                        }
                    }

                    Text("تصنيف العميل/الجهة:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "ACTIVE" to "نشط ✅",
                            "VIP" to "VIP ⭐",
                            "STRUGGLING" to "متعثر ⚠️"
                        ).forEach { (statusKey, label) ->
                            Button(
                                onClick = { newAccStatus = statusKey },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (newAccStatus == statusKey) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, fontSize = 10.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newAccNotes,
                        onValueChange = { newAccNotes = it },
                        label = { Text("ملاحظات إضافية") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limit = newAccCreditLimit.toDoubleOrNull() ?: 100000.0
                        viewModel.addAccount(
                            name = newAccName,
                            phone = newAccPhone,
                            type = newAccType,
                            creditLimit = limit,
                            currency = newAccCurrency,
                            status = newAccStatus,
                            notes = newAccNotes
                        )
                        // Clear form
                        newAccName = ""
                        newAccPhone = ""
                        newAccCreditLimit = "100000"
                        newAccNotes = ""
                        isAddingAccount = false
                    }
                ) {
                    Text("حفظ الحساب")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddingAccount = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    // --- BOTTOM SHEET / DIALOG: كشف حساب تفصيلي ومفصل (Account Detailed Statement) ---
    if (selectedAccountForDetail != null) {
        val detail = selectedAccountForDetail!!
        val acc = detail.account
        val listTransactions = transactions.filter { it.accountId == acc.id }

        // Local state for searching transactions inside statement
        var txSearchQuery by remember { mutableStateOf("") }
        var txTypeFilter by remember { mutableStateOf("ALL") }
        var showOfficialPrintable by remember { mutableStateOf(false) }

        val filteredTransactions = listTransactions.filter { tx ->
            val matchesText = tx.statement.contains(txSearchQuery, ignoreCase = true)
            val matchesType = when (txTypeFilter) {
                "SALE" -> tx.type == "SALE"
                "PAY" -> tx.type == "PAYMENT_IN" || tx.type == "PAYMENT_OUT"
                else -> true
            }
            matchesText && matchesType
        }

        AlertDialog(
            onDismissRequest = { selectedAccountForDetail = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedAccountForDetail = null }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close detailed")
                    }
                    Text(
                        text = "كشف حساب: ${acc.name}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1.0f)
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick stats banner on top
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                val label = if (acc.type == "CUSTOMER_DEBTOR") "إجمالي الرصيد المدين المطالب به" else "إجمالي الرصيد الدائن المستحق له"
                                Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                Text(
                                    text = "${NumberFormat.getIntegerInstance().format(detail.netBalance)} ${acc.currency}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (acc.type == "CUSTOMER_DEBTOR") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "رقم الهاتف: ${acc.phone}", fontSize = 11.sp)
                                val statusLabel = when (acc.status) {
                                    "VIP" -> "عضوية VIP ⭐"
                                    "STRUGGLING" -> "متعثر بالسداد ⚠️"
                                    else -> "حساب نشط ✅"
                                }
                                Text(text = statusLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Floating action for Call and Whatsapp directly
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val u = Uri.parse("tel:${acc.phone}")
                                val intent = Intent(Intent.ACTION_DIAL, u)
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("اتصال هاتفي", fontSize = 10.sp, color = Color.Black)
                        }

                        Button(
                            onClick = {
                                try {
                                    val url = "https://api.whatsapp.com/send?phone=${acc.phone}&text=مرحباً ${acc.name}، نود تذكيركم بأن رصيد حسابكم الحالي في نظام المحاسب الشامل برو هو ${detail.netBalance} ${acc.currency}."
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "الواتساب غير مثبت أو غير مدعوم.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تذكير واتساب", fontSize = 10.sp, color = Color.White)
                        }
                    }

                    Button(
                        onClick = { showOfficialPrintable = !showOfficialPrintable },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (showOfficialPrintable) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (showOfficialPrintable) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (showOfficialPrintable) Icons.Default.List else Icons.Default.Description,
                            contentDescription = "Toggle print view"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (showOfficialPrintable) "العودة للجدول التفاعلي للقيود" else "كشف الحساب المطبوع الرسمي (صورة المرفق) 📄",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    if (showOfficialPrintable) {
                        // Official replicas style matching user invoice screenshot
                        Card(
                            modifier = Modifier
                                .weight(1.0f)
                                .fillMaxWidth()
                                .border(1.dp, Color.Black, RoundedCornerShape(4.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Double frame effect inside for printable paper vibe
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, Color.Black)
                                        .padding(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // 1. Classical Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            // Left Block: Date/Year
                                            Column(horizontalAlignment = Alignment.Start) {
                                                val dateToday = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                                Text("التاريخ: $dateToday", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                Text("العام: ٢٠٢٦ م", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                            }

                                            // Center Logo + statement type box
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Image(
                                                    painter = painterResource(id = com.example.R.drawable.img_business_logo),
                                                    contentDescription = "Business Logo",
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .border(1.5.dp, Color.Black, RoundedCornerShape(6.dp)),
                                                    contentScale = ContentScale.Crop
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .border(1.dp, Color.Black)
                                                        .background(Color(0xFFF2F2F2))
                                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "كشف حساب شهر",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.Black
                                                    )
                                                }
                                            }

                                            // Right Block: Corporate credentials
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text("مؤسسة ابو انس واخوان", fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Black)
                                                Text("لجميع انواع القات البلوط", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                Text("ت / 774911983", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Medium)
                                                Text("ت / 77802621", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Medium)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider(thickness = 2.dp, color = Color.Black)
                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Customer Particular details
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "العميل / الحساب: ${acc.name}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "العملة: ${acc.currency}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // 2. Custom Draw Table Header Row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFFE0E0E0))
                                                .border(1.dp, Color.Black),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TableCell(text = "اليوم", weight = 1.0f, isHeader = true)
                                            TableCell(text = "التاريخ", weight = 1.3f, isHeader = true)
                                            TableCell(text = "التفاصيل (البيان)", weight = 3.5f, isHeader = true)
                                            TableCell(text = "العدد", weight = 0.9f, isHeader = true)
                                            TableCell(text = "السعر", weight = 1.2f, isHeader = true)
                                            TableCell(text = "الاجمالي", weight = 1.5f, isHeader = true)
                                        }

                                        // 3. Transactions data loop
                                        filteredTransactions.forEachIndexed { idx, tx ->
                                            val nativeDay = SimpleDateFormat("EEEE", Locale("ar")).format(Date(tx.date))
                                            val dayName = when {
                                                nativeDay.contains("Saturday") || nativeDay.contains("السبت") -> "السبت"
                                                nativeDay.contains("Sunday") || nativeDay.contains("الأحد") || nativeDay.contains("الاحد") -> "الأحد"
                                                nativeDay.contains("Monday") || nativeDay.contains("الإثنين") || nativeDay.contains("الاثنين") -> "الإثنين"
                                                nativeDay.contains("Tuesday") || nativeDay.contains("الثلاثاء") -> "الثلاثاء"
                                                nativeDay.contains("Wednesday") || nativeDay.contains("الأربعاء") || nativeDay.contains("الاربعاء") -> "الأربعاء"
                                                nativeDay.contains("Thursday") || nativeDay.contains("الخميس") -> "الخميس"
                                                nativeDay.contains("Friday") || nativeDay.contains("الجمعة") -> "الجمعة"
                                                else -> nativeDay
                                            }
                                            val datePart = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date(tx.date))
                                            val rowBg = if (idx % 2 == 0) Color.White else Color(0xFFF9F9F9)

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(rowBg)
                                                    .border(0.5.dp, Color.Black),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TableCell(text = dayName, weight = 1.0f)
                                                TableCell(text = datePart, weight = 1.3f)
                                                TableCell(text = tx.statement, weight = 3.5f)
                                                
                                                val (qtyStr, priceStr) = if (tx.type == "PAYMENT_IN" || tx.type == "PAYMENT_OUT") {
                                                    "-" to "-"
                                                } else {
                                                    NumberFormat.getIntegerInstance().format(tx.amount) to NumberFormat.getIntegerInstance().format(tx.price)
                                                }
                                                TableCell(text = qtyStr, weight = 0.9f)
                                                TableCell(text = priceStr, weight = 1.2f)
                                                
                                                val isPayment = tx.type == "PAYMENT_IN" || tx.type == "PAYMENT_OUT"
                                                val suffix = if (isPayment) " (سداد)" else ""
                                                TableCell(
                                                    text = "${NumberFormat.getIntegerInstance().format(tx.total)}$suffix",
                                                    weight = 1.5f,
                                                    textColor = if (isPayment) Color(0xFF2E7D32) else Color.Red
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        HorizontalDivider(thickness = 1.5.dp, color = Color.Black)
                                        Spacer(modifier = Modifier.height(6.dp))

                                        // 4. Summaries block
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val totalRequired = filteredTransactions.sumOf { tx ->
                                                if (tx.type == "SALE" || tx.type == "PURCHASE") tx.total else 0.0
                                            }
                                            val totalPaid = filteredTransactions.sumOf { tx ->
                                                if (tx.type == "PAYMENT_IN" || tx.type == "PAYMENT_OUT" || tx.type == "SALE" || tx.type == "PURCHASE") tx.paidAmount else 0.0
                                            }

                                            Column(horizontalAlignment = Alignment.Start) {
                                                Text("إجمالي الفواتير الآجلة: ${NumberFormat.getIntegerInstance().format(totalRequired)} ${acc.currency}", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                Text("إجمالي المسدد نقداً: ${NumberFormat.getIntegerInstance().format(totalPaid)} ${acc.currency}", fontSize = 10.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                            }

                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEEEE)),
                                                border = BorderStroke(1.dp, Color.Black),
                                                shape = RoundedCornerShape(2.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text("صافي الرصيد النهائي المتبقي", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                    Text(
                                                        text = "${NumberFormat.getIntegerInstance().format(detail.netBalance)} ${acc.currency}",
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (acc.type == "CUSTOMER_DEBTOR") Color.Red else Color(0xFF2E7D32)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(24.dp))
                                        
                                        // Authorizations and Signatures
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("توقيع المستلم: _________________", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                                            Text("ختم المؤسسة والمدير: _________________", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
                                        }
                                        
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Account operations search & filter
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = txSearchQuery,
                                    onValueChange = { txSearchQuery = it },
                                    placeholder = { Text("بحث في القيود...", fontSize = 12.sp) },
                                    modifier = Modifier.weight(1.0f),
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                )

                                // Filters Buttons
                                FilterChip(
                                    selected = txTypeFilter == "ALL",
                                    onClick = { txTypeFilter = "ALL" },
                                    label = { Text("الجميع", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = txTypeFilter == "SALE",
                                    onClick = { txTypeFilter = "SALE" },
                                    label = { Text("فواتير فقط", fontSize = 10.sp) }
                                )
                            }

                            // Inner list for Statements
                            if (filteredTransactions.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1.0f)
                                        .fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "لا توجد قيود للمعالجة حالياً لهذا الحساب.", color = Color.Gray, fontSize = 12.sp)
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .weight(1.0f)
                                        .fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(filteredTransactions) { tx ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(0.5.dp, Color.LightGray)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                                                    Text(text = df.format(Date(tx.date)), fontSize = 10.sp, color = Color.Gray)

                                                    val txLabel = when (tx.type) {
                                                        "SALE" -> "فاتورة بيع آجل 🧾"
                                                        "PAYMENT_IN" -> "سند قبض سداد 💵"
                                                        "PURCHASE" -> "فاتورة شراء آجل 📦"
                                                        "PAYMENT_OUT" -> "سند صرف سداد 💸"
                                                        else -> "قيد مالي"
                                                    }
                                                    Text(text = txLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(text = tx.statement, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Right, modifier = Modifier.fillMaxWidth())

                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceAround
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text("الإجمالي", fontSize = 9.sp, color = Color.Gray)
                                                        Text("${tx.total} ${tx.currency}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text("المدفوع نقداً", fontSize = 9.sp, color = Color.Gray)
                                                        Text("${tx.paidAmount} ${tx.currency}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                                    }
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Text("المتبقي الآجل", fontSize = 9.sp, color = Color.Gray)
                                                        Text("${tx.debtAmount} ${tx.currency}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                                    }
                                                }

                                                // Employee role protection deletion
                                                if (currentRole == "ADMIN") {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.Start
                                                    ) {
                                                        IconButton(
                                                            onClick = {
                                                                viewModel.deleteTransaction(tx.id) { success ->
                                                                    if (!success) {
                                                                        Toast.makeText(context, "فشل! لست مخولاً بحذف المستند المالي.", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                }
                                                            },
                                                            modifier = Modifier.size(24.dp)
                                                        ) {
                                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Dangerous Admin Actions (Delete complete Account)
                    if (currentRole == "ADMIN") {
                        Button(
                            onClick = {
                                viewModel.deleteAccount(acc.id) { success ->
                                    if (success) {
                                        selectedAccountForDetail = null
                                        Toast.makeText(context, "تم حذف الحساب بالكامل.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "فشل! الموظف ليس لديه صلاحية الحذف.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حذف هذا الحساب بالكامل وكافة قيوده", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAccountForDetail = null }) {
                    Text("إغلاق كشف الحساب")
                }
            }
        )
    }
}

@Composable
fun AccountItemCard(
    item: AccountWithBalance,
    onClick: () -> Unit
) {
    val yerFormatter = NumberFormat.getIntegerInstance()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("account_item_card_${item.account.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (item.account.status == "STRUGGLING") BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Currency and amount stats on left
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                val balanceColor = if (item.account.type == "CUSTOMER_DEBTOR") MaterialTheme.colorScheme.error else Color(0xFF2E7D32)
                Text(
                    text = "${yerFormatter.format(item.netBalance)} ${item.account.currency}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = balanceColor
                )
                
                val typeLabel = if (item.account.type == "CUSTOMER_DEBTOR") "مدين (مستحق لنا)" else "دائن (مستحق له)"
                Text(
                    text = typeLabel,
                    fontSize = 10.sp,
                    color = Color.Gray
                )

                // Transaction counts
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(text = "${item.transactionsCount} فواتير", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                }
            }

            // Name and tags on right
            Column(
                modifier = Modifier.weight(1.0f).padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    when (item.account.status) {
                        "VIP" -> {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFFEF3C7))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("VIP ⭐", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                            }
                        }
                        "STRUGGLING" -> {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFFEE2E2))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("متعثر ⚠️", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFECFDF5))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("نشط", fontSize = 9.sp, color = Color(0xFF059669))
                            }
                        }
                    }

                    Text(
                        text = item.account.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "الهاتف: ${item.account.phone}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Right
                )

                if (item.account.notes.isNotEmpty()) {
                    Text(
                        text = item.account.notes,
                        fontSize = 10.sp,
                        color = Color.Gray.copy(alpha = 0.8f),
                        maxLines = 1,
                        textAlign = TextAlign.Right
                    )
                }
            }

            // Interactive chevron
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = "Details",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float,
    isHeader: Boolean = false,
    textColor: Color = Color.Black
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .border(0.5.dp, Color.Black)
            .padding(vertical = 6.dp, horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (isHeader) 10.sp else 9.sp,
            fontWeight = if (isHeader) FontWeight.Black else FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
