package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Account
import com.example.data.Transaction
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(viewModel: AppViewModel) {
    val accountsWithBal by viewModel.accountsWithBalances.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val context = LocalContext.current
    val currentRole by viewModel.currentRole.collectAsState()

    // Configuration headers for PDF customization
    val logoTitle by viewModel.logoTitle.collectAsState()
    val merchantName by viewModel.merchantName.collectAsState()
    val merchantPhone by viewModel.merchantPhone.collectAsState()
    val merchantAddress by viewModel.merchantAddress.collectAsState()
    val invoiceTerms by viewModel.invoiceTerms.collectAsState()

    // Form selection states
    var selectedAccount by remember { mutableStateOf<Account?>(null) }
    var selectedTxType by remember { mutableStateOf("SALE") } // "SALE", "PAYMENT_IN", "PURCHASE", "PAYMENT_OUT"
    var statement by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("1") }
    var priceText by remember { mutableStateOf("") }
    var discountText by remember { mutableStateOf("0") }
    var paidText by remember { mutableStateOf("") }

    // Dropdown search state
    var dropdownExpanded by remember { mutableStateOf(false) }
    var accountSearchQuery by remember { mutableStateOf("") }

    // Barcode scanner simulator dialog
    var isBarcodeScanning by remember { mutableStateOf(false) }

    // Export simulator dialog
    var isExportingReport by remember { mutableStateOf(false) }
    var exportReportType by remember { mutableStateOf("PDF") } // "PDF" or "EXCEL"
    var exportProgress by remember { mutableStateOf(0.0f) }

    // Auto-alert compiled template dialog
    var activeCreatedTransactionForAlert by remember { mutableStateOf<Transaction?>(null) }

    // Derived dynamic computations
    val amount = amountText.toDoubleOrNull() ?: 1.0
    val price = priceText.toDoubleOrNull() ?: 0.0
    val discount = discountText.toDoubleOrNull() ?: 0.0
    val calculatedTotal = maxOf(0.0, (amount * price) - discount)
    val paidAmount = if (paidText.trim().isEmpty()) {
        if (selectedTxType == "PAYMENT_IN" || selectedTxType == "PAYMENT_OUT") calculatedTotal else 0.0
    } else {
        paidText.toDoubleOrNull() ?: 0.0
    }
    val calculatedRemainder = maxOf(0.0, calculatedTotal - paidAmount)

    // Filter accounts for dropdown selection
    val filteredAccountsForSelection = accountsWithBal
        .map { it.account }
        .filter { it.name.contains(accountSearchQuery, ignoreCase = true) }

    // Launch simulation code scanning action helper
    fun handleCodeScanned(code: String) {
        isBarcodeScanning = false
        // Seed appropriate commercial goods based on simple simulated barcodes
        when (code) {
            "6901234567890" -> {
                statement = "كرتون زيت شيف ممتاز ماليزي (Barcode 6901)"
                priceText = "18500"
                amountText = "1"
            }
            "6908888777700" -> {
                statement = "كيس أرز بسمتي هندي البنت الراقية 10كج"
                priceText = "24000"
                amountText = "1"
            }
            else -> {
                statement = "منتج تجاري سريع $code"
                priceText = "3500"
                amountText = "1"
            }
        }
        Toast.makeText(context, "تم مسح المنتج ومطابقته بنجاح!", Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("transactions_screen"),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Spacer(modifier = Modifier.height(28.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "القيود اليومية والفوترة الآلية",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(
                        onClick = {
                            if (transactions.isNotEmpty()) {
                                exportReportType = "PDF"
                                isExportingReport = true
                            } else {
                                Toast.makeText(context, "لا توجد قيود لتصدير كشف حساب عام.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Export report PDF", tint = Color.White)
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
            // --- TOP PANEL: Recording Form ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .verticalScroll(rememberScrollState()),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "تسجيل قيد مالي أو مبيعات جديدة",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // 1. SELECT TRANSACTION TYPE
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "SALE" to "بيع آجل 🧾",
                            "PAYMENT_IN" to "قبض ثمن (سداد) 💵",
                            "PURCHASE" to "شراء آجل 📦",
                            "PAYMENT_OUT" to "صرف مبلغ (سداد) 💸"
                        ).forEach { (typeKey, label) ->
                            Button(
                                onClick = { 
                                    selectedTxType = typeKey 
                                    // Prepopulate statement default
                                    statement = when (typeKey) {
                                        "PAYMENT_IN" -> "سداد دفعة نقدية من الحساب"
                                        "PAYMENT_OUT" -> "سداد دفعة نقدية للمورد"
                                        else -> ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedTxType == typeKey) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (selectedTxType == typeKey) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text(label, fontSize = 11.sp)
                            }
                        }
                    }

                    // 2. ACCOUNT SELECTION DROPDOWN
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedAccount?.name ?: "اضغط لاختيار الجهة أو العميل...",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            label = { Text("العميل / المورد المرتبط") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )

                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            OutlinedTextField(
                                value = accountSearchQuery,
                                onValueChange = { accountSearchQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                placeholder = { Text("بحث عن جهة...") },
                                singleLine = true
                            )

                            filteredAccountsForSelection.forEach { acc ->
                                DropdownMenuItem(
                                    text = { 
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            val badgeLabel = if (acc.type == "CUSTOMER_DEBTOR") "عميل" else "مورد"
                                            Text(badgeLabel, fontSize = 11.sp, color = Color.Gray)
                                            Text("${acc.name} (${acc.currency})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    onClick = {
                                        selectedAccount = acc
                                        dropdownExpanded = false
                                        accountSearchQuery = ""
                                    }
                                )
                            }
                        }
                    }

                    // 3. BARCODE OR MANUAL INPUT FOR GOODS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = statement,
                            onValueChange = { statement = it },
                            label = { Text("البيان / تفصيل السلعة والخدمة") },
                            modifier = Modifier.weight(1.0f),
                            singleLine = true
                        )

                        // Barcode Scan simulation trigger
                        IconButton(
                            onClick = { isBarcodeScanning = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan barcode",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }

                    // 4. PRICE, QUANTITY, DISCOUNT IN ONE ROW
                    if (selectedTxType == "SALE" || selectedTxType == "PURCHASE") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { amountText = it },
                                label = { Text("الكمية") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = priceText,
                                onValueChange = { priceText = it },
                                label = { Text("سعر الوحدة") },
                                modifier = Modifier.weight(1.5f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = discountText,
                                onValueChange = { discountText = it },
                                label = { Text("الخصم") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                        }
                    } else {
                        // PAYMENT_IN or PAYMENT_OUT just receives absolute total
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text("المبلغ النقدي المسدد") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    // 5. SUMS + PARTIAL PAYMENT REGISTER INPUT (الـدفع الجزئي)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("إجمالي القيمة محسوباً:", fontSize = 12.sp, color = Color.Gray)
                                val currLabel = selectedAccount?.currency ?: "YER"
                                Text(
                                    text = "$calculatedTotal $currLabel",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Only show partial pay fields on actual sales & purchases
                            if (selectedTxType == "SALE" || selectedTxType == "PURCHASE") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = paidText,
                                        onValueChange = { paidText = it },
                                        placeholder = { Text("0.0") },
                                        label = { Text("المدفوع نقداً (الدفع الجزئي)") },
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true
                                    )

                                    Column(
                                        modifier = Modifier.weight(0.8f),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Text("الباقي (المرحل للآجل)", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                        Text(
                                            text = "$calculatedRemainder ${selectedAccount?.currency ?: "YER"}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // SUBMIT BUTTON
                    Button(
                        onClick = {
                            if (selectedAccount == null) {
                                Toast.makeText(context, "الرجاء اختيار العميل أو المورد المرتبط بالقيد أولاً.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (statement.trim().isEmpty()) {
                                Toast.makeText(context, "الرجاء إدخال تفاصيل البيان (الوصف).", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val checkedPrice = priceText.toDoubleOrNull() ?: 0.0
                            if (checkedPrice <= 0.0) {
                                Toast.makeText(context, "الرجاء إدخال السعر أو القيمة المالية الصحيحة.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            // Add Transaction
                            val acc = selectedAccount!!
                            val finalType = selectedTxType

                            viewModel.addTransaction(
                                accountId = acc.id,
                                statement = statement,
                                amount = if (finalType == "SALE" || finalType == "PURCHASE") amount else 1.0,
                                price = checkedPrice,
                                discount = if (finalType == "SALE" || finalType == "PURCHASE") discount else 0.0,
                                paid = paidAmount,
                                type = finalType,
                                currency = acc.currency
                            )

                            // Compile simulation alert item
                            val simulatedTx = Transaction(
                                accountId = acc.id,
                                statement = statement,
                                amount = if (finalType == "SALE" || finalType == "PURCHASE") amount else 1.0,
                                price = checkedPrice,
                                discount = if (finalType == "SALE" || finalType == "PURCHASE") discount else 0.0,
                                total = calculatedTotal,
                                paidAmount = paidAmount,
                                debtAmount = calculatedRemainder,
                                type = finalType,
                                currency = acc.currency
                            )

                            activeCreatedTransactionForAlert = simulatedTx

                            // Clear Form fields
                            statement = ""
                            priceText = ""
                            paidText = ""
                            discountText = "0"
                            amountText = "1"
                            dropdownExpanded = false

                            Toast.makeText(context, "تم حفظ المستند المحاسبي بنجاح!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("add_transaction_submit_btn")
                    ) {
                        Icon(imageVector = Icons.Default.SaveAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حفظ وترحيل القيد الحسابي 💾", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // --- BOTTOM DATA GRID: Historical Transactions Table ---
            Text(
                text = "جدول العمليات والقيود المرحلة 🧾",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("لا توجد قيود مسجلة، أدخل قيداً جديداً بالأعلى.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                // Table header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("صافي الآجل", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Left)
                    Text("المدفوع", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text("الإجمالي", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Text("البيان والجهة", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f), textAlign = TextAlign.Right)
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(transactions) { tx ->
                        val matchingAccount = accountsWithBal.find { it.account.id == tx.accountId }?.account
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .border(0.5.dp, Color.LightGray)
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Net debt columns
                            Text(
                                text = "${tx.debtAmount} ${tx.currency}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Left
                            )

                            // Cash columns
                            Text(
                                text = "${tx.paidAmount} ${tx.currency}",
                                fontSize = 11.sp,
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )

                            // Total columns
                            Text(
                                text = "${tx.total} ${tx.currency}",
                                fontSize = 11.sp,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )

                            // Label & details columns
                            Column(
                                modifier = Modifier.weight(2f),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = tx.statement,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Right,
                                    maxLines = 1
                                )
                                Text(
                                    text = matchingAccount?.name ?: "جهة غير معروفة",
                                    fontSize = 9.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Right
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DISPLAY: Automatic Alert Generation Dialog ---
    if (activeCreatedTransactionForAlert != null) {
        val alertTx = activeCreatedTransactionForAlert!!
        val matchingAcc = accountsWithBal.find { it.account.id == alertTx.accountId }

        if (matchingAcc != null) {
            val acc = matchingAcc.account
            // Automatically compile template text
            val alertTemplateText = """
                شعار المنشأة: $merchantName
                بتاريخ: ${SimpleDateFormat("yyyy/MM/dd").format(Date(alertTx.date))}
                عزيزنا العميل الموقر: ${acc.name}
                تم تقييد مستند مالي بنجاح في حسابكم لدىنا:
                البيان: ${alertTx.statement}
                إجمالي المتطلبات المالية: ${alertTx.total} ${alertTx.currency}
                المدفوع المسدد: ${alertTx.paidAmount} ${alertTx.currency}
                المتبقي (آجل بقيد حسابي): ${alertTx.debtAmount} ${acc.currency}
                رصيدكم الإجمالي المحدث حالياً هو: ${matchingAcc.netBalance} ${acc.currency}
                - تطبق شروط الفاتورة: $invoiceTerms
                نشكركم لحسن تعاملكم وأمانتكم.
            """.trimIndent()

            AlertDialog(
                onDismissRequest = { activeCreatedTransactionForAlert = null },
                title = {
                    Text(
                        text = "تم الحفظ الفوري! توليد إشعار فوري وتذكير سداد",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تم تسجيل القيد في قاعدة البيانات بنجاح. تفضل بمشاركة الفاتورة أو إشعار العميل المحدث عبر القنوات الفورية:", fontSize = 12.sp)
                        
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp).verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = alertTemplateText,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(10.dp),
                                textAlign = TextAlign.Right
                            )
                        }
                    }
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val u = "https://api.whatsapp.com/send?phone=${acc.phone}&text=${Uri.encode(alertTemplateText)}"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(u))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "الواتساب غير متوفر.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إرسال رسالة تذكير للعميل عبر WhatsApp", color = Color.White, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                try {
                                    // Launch standard SMS intent
                                    val smsUri = Uri.parse("smsto:${acc.phone}")
                                    val intent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
                                        putExtra("sms_body", alertTemplateText)
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "إرسال SMS غير مدعوم على هذا الجهاز.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Textsms, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إرسال رسالة SMS قصيرة فخمة", fontSize = 11.sp)
                        }

                        TextButton(
                            onClick = { activeCreatedTransactionForAlert = null },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("إغلاق الإشعار والعودة لقائمة العمليات", fontSize = 11.sp)
                        }
                    }
                }
            )
        }
    }

    // --- SIMULATION CAMERA DISPLAY: Barcode Scanner ---
    if (isBarcodeScanning) {
        AlertDialog(
            onDismissRequest = { isBarcodeScanning = false },
            title = {
                Text(
                    text = "قارئ الباركود والـ QR الذكي 📷",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("جاري تشغيل كاميرا الهاتف لمسح باركود السلعة...", fontSize = 11.sp, textAlign = TextAlign.Center)

                    // simulated scanner frame
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        // Moving scanning line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(Color.Red)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("وجه العدسة نحو رمز المنتج", color = Color.White, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        }
                    }

                    Text("اختر منتجاً تود فحصه ومحاكاته الآن:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { handleCodeScanned("6901234567890") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("علبة زيت طبخ ماليزي", fontSize = 10.sp)
                        }
                        
                        Button(
                            onClick = { handleCodeScanned("6908888777700") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("كيس أرز هندي", fontSize = 10.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { isBarcodeScanning = false }) {
                    Text("إلغاء وتشغيل يدوي")
                }
            }
        )
    }

    // --- SIMULATION DISPLAY: Official PDF / Excel Exporter progress dialog ---
    if (isExportingReport) {
        // Increment progress simulation
        LaunchedEffect(isExportingReport) {
            exportProgress = 0.0f
            while (exportProgress < 1.0f) {
                kotlinx.coroutines.delay(100)
                exportProgress += 0.05f
            }
            isExportingReport = false
            // launch sharing intent
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TITLE, "تصدير كشف حساب المحاسب الشامل برو")
                putExtra(Intent.EXTRA_TEXT, """
                    $logoTitle 
                    كشف حساب عام لجميع عمليات وعملاء $merchantName
                    الهاتف: $merchantPhone
                    العنوان: $merchantAddress
                    عدد المعاملات الإجمالية: ${transactions.size}
                    طُبع بنجاح ومزامن بالكامل من خلال تطبيق الهاتف نظام المحاسب الشامل برو.
                    - شروط الفاتورة: $invoiceTerms
                """.trimIndent())
            }
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة التقرير المحاسبي الرسمي"))
            Toast.makeText(context, "تم توليد وتصدير الكشف الحسابي الرسمي المخصص بنجاح!", Toast.LENGTH_SHORT).show()
        }

        AlertDialog(
            onDismissRequest = { isExportingReport = false },
            title = {
                Text(
                    text = "جاري تحضير وتصدير كشف PDF مع الترويسة المخصصة",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("ترويسة التصدير الفاخرة المعتمدة: $logoTitle", fontSize = 11.sp, textAlign = TextAlign.Center)
                    LinearProgressIndicator(
                        progress = { exportProgress },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(text = "نسبة الإنجاز: ${(exportProgress * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {}
        )
    }
}
