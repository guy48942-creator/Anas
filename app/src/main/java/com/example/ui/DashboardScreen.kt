package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    onNavigateToAccounts: () -> Unit,
    onNavigateToOperations: () -> Unit,
    onSelectAccount: (Int) -> Unit
) {
    val accountsWithBal by viewModel.accountsWithBalances.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val usdRate by viewModel.usdToYerRate.collectAsState()
    val sarRate by viewModel.sarToYerRate.collectAsState()

    // Base format for Currency
    val yerFormatter = NumberFormat.getIntegerInstance(Locale("ar", "YE"))

    // Total calculations converting to Base YER
    val totalCustomerDebtsYer = accountsWithBal.filter { it.account.type == "CUSTOMER_DEBTOR" }.sumOf {
        val multiplier = when (it.account.currency) {
            "USD" -> usdRate
            "SAR" -> sarRate
            else -> 1.0
        }
        it.netBalance * multiplier
    }

    val totalSupplierCreditsYer = accountsWithBal.filter { it.account.type == "SUPPLIER_CREDITOR" }.sumOf {
        val multiplier = when (it.account.currency) {
            "USD" -> usdRate
            "SAR" -> sarRate
            else -> 1.0
        }
        it.netBalance * multiplier
    }

    // Filter credit violators (Computed balance > Account creditLimit)
    val violators = accountsWithBal.filter {
        val debt = it.totalDebt
        debt > 0 && debt > it.account.creditLimit
    }

    // Periodical totals (SALE Transactions in last day, week, month, year)
    val currentTime = System.currentTimeMillis()
    val oneDayMs = 24 * 60 * 60 * 1000L
    val oneWeekMs = 7 * oneDayMs
    val oneMonthMs = 30 * oneDayMs
    val oneYearMs = 365 * oneDayMs

    val dailySalesYer = transactions.filter { it.type == "SALE" && (currentTime - it.date) <= oneDayMs }.sumOf {
        val multiplier = when (it.currency) {
            "USD" -> usdRate
            "SAR" -> sarRate
            else -> 1.0
        }
        it.total * multiplier
    }

    val weeklySalesYer = transactions.filter { it.type == "SALE" && (currentTime - it.date) <= oneWeekMs }.sumOf {
        val multiplier = when (it.currency) {
            "USD" -> usdRate
            "SAR" -> sarRate
            else -> 1.0
        }
        it.total * multiplier
    }

    val monthlySalesYer = transactions.filter { it.type == "SALE" && (currentTime - it.date) <= oneMonthMs }.sumOf {
        val multiplier = when (it.currency) {
            "USD" -> usdRate
            "SAR" -> sarRate
            else -> 1.0
        }
        it.total * multiplier
    }

    val yearlySalesYer = transactions.filter { it.type == "SALE" && (currentTime - it.date) <= oneYearMs }.sumOf {
        val multiplier = when (it.currency) {
            "USD" -> usdRate
            "SAR" -> sarRate
            else -> 1.0
        }
        it.total * multiplier
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("dashboard_screen"),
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
                        text = "المحاسب الشامل برو",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Badge(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = "Offline-First",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "لوحة القيادة والمؤشرات المالية الذكية",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // --- Welcome Card with Net Balance ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الصافي العام الحالي للمنشأة",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = "Net icon",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            
                            val netCenter = totalCustomerDebtsYer - totalSupplierCreditsYer
                            Text(
                                text = "${yerFormatter.format(netCenter)} ر.ي",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (netCenter >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Text(
                                text = "مجموع ديون العملاء ناقصاً مستحقات الموردين بالعملة المحلية",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // --- Two Core Summaries: Creditors vs Debtors ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Debtors Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowDownward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "مستحقاتنا لدى العملاء",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${yerFormatter.format(totalCustomerDebtsYer)} YER",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "مدينون",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Creditors Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "مستحقات الموردين علينا",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${yerFormatter.format(totalSupplierCreditsYer)} YER",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "دائنون",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // --- Multi-Currency Volatile Market rates widget ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "أسعار صرف العملات المعتمدة (التحويل للريال)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = "Exchange",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "$1 دولار = ", fontSize = 12.sp)
                                Text(text = "${usdRate.toInt()} ر.ي", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "1 ريال سعودي = ", fontSize = 12.sp)
                                Text(text = "${sarRate.toInt()} ر.ي", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }

            // --- Periodical Stats Widgets ---
            item {
                Text(
                    text = "مبيعات المنشأة الآجلة عبر الفترات الزمنية",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PeriodStatWidget(title = "مبيعات اليوم", value = "${yerFormatter.format(dailySalesYer)} ر.ي")
                    PeriodStatWidget(title = "مبيعات الأسبوع", value = "${yerFormatter.format(weeklySalesYer)} ر.ي")
                    PeriodStatWidget(title = "مبيعات الشهر", value = "${yerFormatter.format(monthlySalesYer)} ر.ي")
                    PeriodStatWidget(title = "مبيعات السنة", value = "${yerFormatter.format(yearlySalesYer)} ر.ي")
                }
            }

            // --- Credit Limit Violation Alerts Section ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تنبيهات تجاوز الحد الائتماني ⚠️",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (violators.isNotEmpty()) {
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text(text = "${violators.size}", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
            }

            if (violators.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Safe",
                                tint = Color(0xFF2E7D32)
                            )
                            Text(
                                text = "ممتاز! لا يوجد أي عملاء متجاوزين للسقف الائتماني المعتمد.",
                                fontSize = 12.sp,
                                color = Color(0xFF1B5E20)
                            )
                        }
                    }
                }
            } else {
                items(violators) { violator ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectAccount(violator.account.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Limit crossed",
                                tint = MaterialTheme.colorScheme.error
                            )
                            
                            Column(
                                modifier = Modifier.weight(1.0f).padding(horizontal = 12.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = violator.account.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Right
                                )
                                Text(
                                    text = "رصيد الدين: ${yerFormatter.format(violator.totalDebt)} ${violator.account.currency}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "الحد الأقصى المسموح: ${yerFormatter.format(violator.account.creditLimit)} ${violator.account.currency}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            
                            IconButton(onClick = { onSelectAccount(violator.account.id) }) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "See calculations",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // --- Quick Actions Floating Indicators ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "الوصول السريع للعمليات والمبيعات",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Button(
                                onClick = onNavigateToOperations,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إدخال قيد جديد", fontSize = 12.sp)
                            }

                            Button(
                                onClick = onNavigateToAccounts,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إدارة الحسابات", fontSize = 12.sp, color = Color.Black)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PeriodStatWidget(title: String, value: String) {
    Card(
        modifier = Modifier.width(130.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
