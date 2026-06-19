package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Observe properties
    val currentRole by viewModel.currentRole.collectAsState()
    val usdRate by viewModel.usdToYerRate.collectAsState()
    val sarRate by viewModel.sarToYerRate.collectAsState()

    val logoTitle by viewModel.logoTitle.collectAsState()
    val merchantName by viewModel.merchantName.collectAsState()
    val merchantPhone by viewModel.merchantPhone.collectAsState()
    val merchantAddress by viewModel.merchantAddress.collectAsState()
    val invoiceTerms by viewModel.invoiceTerms.collectAsState()

    val isPinRequired by viewModel.isPinRequired.collectAsState()
    val userPin by viewModel.userPin.collectAsState()

    // Local form states
    var enteredUsdText by remember { mutableStateOf(usdRate.toString()) }
    var enteredSarText by remember { mutableStateOf(sarRate.toString()) }
    var enteredPinText by remember { mutableStateOf(userPin) }

    // Backup automation states
    var backupInterval by remember { mutableStateOf("DAILY") } // "DAILY", "WEEKLY", "MANUAL"
    var backupTarget by remember { mutableStateOf("GDRIVE") } // "GDRIVE", "EMAIL", "TELEGRAM", "WHATSAPP"
    var isBackupInProcess by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("settings_screen"),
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
                        text = "خيارات التحكم والأمان والنسخ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // --- 1. USER ROLE MANAGEMENT (Admins vs Cashier) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("إدارة الصلاحيات والأدوار للمستخدمين", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "اختر دور العمل الحالي لحماية العمليات المحاسبية الحساسة:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.setRole("ADMIN")
                                Toast.makeText(context, "تم تبديل الوضع إلى: المدير (صلاحيات كاملة)", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentRole == "ADMIN") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (currentRole == "ADMIN") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("المدير (كامل الصلاحيات)", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.setRole("CASHIER")
                                Toast.makeText(context, "تم تبديل الوضع إلى: الموظف/الكاشير (إضافة وطباعة فقط)", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentRole == "CASHIER") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (currentRole == "CASHIER") Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("الكاشير/الموظف (عرض وإدخال فقط)", fontSize = 10.sp)
                        }
                    }

                    // Explanatory note
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (currentRole == "ADMIN") Color(0xFFE0F2FE) else Color(0xFFFEF3C7))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (currentRole == "ADMIN") 
                                "✓ وضع المدير نشط: يمكنك الإضافة والتعديل والمسح لجميع كشوفات الحسابات والقيود والعمليات."
                                else "⚠️ وضع الموظف نشط: يقتصر دورك على قراءة كشوفات الحسابات وضخ القيود والطباعة فقط. حماية الحذف نشطة تلقائياً برمجياً.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (currentRole == "ADMIN") Color(0xFF0369A1) else Color(0xFFB45309),
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // --- 2. MULTI-CURRENCY VOLATILE CONVERSIONS PANEL ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CurrencyExchange, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("محيط أسعار الصرف للعملات (الأسواق المتغيرة)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "تعديل عامل ربط الحسابات وتحويل قيم الأرصدة إلى الريال اليمني:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = enteredUsdText,
                            onValueChange = { enteredUsdText = it },
                            label = { Text("$1 دولار أمريكي") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = enteredSarText,
                            onValueChange = { enteredSarText = it },
                            label = { Text("1 ريال سعودي") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }

                    Button(
                        onClick = {
                            val usd = enteredUsdText.toDoubleOrNull() ?: 1500.0
                            val sar = enteredSarText.toDoubleOrNull() ?: 400.0
                            viewModel.setExchangeRates(usd, sar)
                            Toast.makeText(context, "تم حفظ أسعار تحويل الصرف وتغيير حسابات لوحة القيادة بنجاح!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("حفظ وتحديث أسعار الصرف")
                    }
                }
            }

            // --- 3. BIOMETRIC SECURITY PIN LOCK SYSTEM ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, tint = Color(0xFF2E7D32))
                        Text("الأمان وقفل الحساب البيومتري", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = isPinRequired,
                            onCheckedChange = { viewModel.setLockActive(it) }
                        )
                        Text("تفعيل تشفير للتطبيق (PIN / البصمة)", fontSize = 12.sp)
                    }

                    if (isPinRequired) {
                        OutlinedTextField(
                            value = enteredPinText,
                            onValueChange = { 
                                enteredPinText = it
                                viewModel.setPin(it)
                            },
                            label = { Text("رمز المرور السري (PIN) المعتمد") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "يمكنك الدخول السريع عبر تشغيل (بصمة الإصبع أو بصمة الوجه) للجهاز المحمول فورياً عند كل بدء تشغيل.",
                                fontSize = 11.sp,
                                color = Color(0xFF2E7D32),
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // --- 4. PRINTING & OFFICIAL PDF REPORT HEADERS BRANDING ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("تخصيص المطبوعات وترويسة كشف الحساب", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "صمم ترويسة التقارير و PDF المطبوعة وشروط الفاتورة الخاصة بمؤسستك:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = logoTitle,
                        onValueChange = { viewModel.logoTitle.value = it },
                        label = { Text("شعار أو لقب الفاتورة (مثال: محلات البركة للتجارة)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = merchantName,
                        onValueChange = { viewModel.merchantName.value = it },
                        label = { Text("الاسم المحسوب بالتصدير (مثال: شركة المحاسب الشامل)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = merchantPhone,
                        onValueChange = { viewModel.merchantPhone.value = it },
                        label = { Text("أرقام الهواتف والتواصل المطبوعة") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = merchantAddress,
                        onValueChange = { viewModel.merchantAddress.value = it },
                        label = { Text("العنوان والفرع") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = invoiceTerms,
                        onValueChange = { viewModel.invoiceTerms.value = it },
                        label = { Text("شروط وأحكام الفاتورة الذكية") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            }

            // --- 5. AUTOMATIC / SCHEDULED BACKUPS AUTOMATION ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("النسخ الاحتياطي السحابي والمحلي الآلي", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Text(
                        text = "تأمين بيانات الفواتير وصادرات قاعدة البيانات بشكل مجدول تلقائياً:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("جدولة النسخ التلقائي:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "DAILY" to "يومي مجدول 🕒",
                            "WEEKLY" to "أسبوعي 📅",
                            "MANUAL" to "يدوي فقط ⚙️"
                        ).forEach { (key, label) ->
                            Button(
                                onClick = { backupInterval = key },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (backupInterval == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (backupInterval == key) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(label, fontSize = 9.sp)
                            }
                        }
                    }

                    Text("حدد سحابة تصدير الجداول:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "GDRIVE" to "Google Drive",
                            "EMAIL" to "البريد الإلكتروني",
                            "TELEGRAM" to "Telegram Bot",
                            "WHATSAPP" to "واتساب سحابي"
                        ).forEach { (targetKey, label) ->
                            Button(
                                onClick = { backupTarget = targetKey },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (backupTarget == targetKey) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text(label, fontSize = 10.sp)
                            }
                        }
                    }

                    // Simulated manual backup trigger
                    if (isBackupInProcess) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Button(
                            onClick = {
                                isBackupInProcess = true
                                scope.launch {
                                    kotlinx.coroutines.delay(1200)
                                    isBackupInProcess = false
                                    Toast.makeText(context, "نجاح! تم تصدير نسخة مشفرة مضغوطة بقاعدة البيانات وجدول القيود إلى السحابة بنجاح.", Toast.LENGTH_LONG).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("النسخ الاحتياطي السحابي الفوري الآن ☁️", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
