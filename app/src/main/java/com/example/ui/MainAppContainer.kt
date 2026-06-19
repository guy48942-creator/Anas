package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainAppContainer(viewModel: AppViewModel) {
    var selectedScreenIndex by remember { mutableIntStateOf(0) }
    val isAppLocked by viewModel.isAppLocked.collectAsState()
    val isPinRequired by viewModel.isPinRequired.collectAsState()
    val configuration = LocalConfiguration.current
    val isExpanded = configuration.screenWidthDp > 600

    // Force locking on start if PIN required is toggled true
    LaunchedEffect(Unit) {
        if (isPinRequired) {
            viewModel.lockApp()
        }
    }

    if (isAppLocked) {
        AppLockOverlay(viewModel = viewModel)
    } else {
        Scaffold(
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        modifier = Modifier.testTag("app_bottom_bar"),
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        listOf(
                            Triple("الرئيسية", Icons.Default.Dashboard, Icons.Outlined.Dashboard),
                            Triple("الحسابات", Icons.Default.People, Icons.Outlined.People),
                            Triple("القيود", Icons.Default.ReceiptLong, Icons.Outlined.ReceiptLong),
                            Triple("ذكاء مالي", Icons.Default.Psychology, Icons.Outlined.Psychology),
                            Triple("الإعدادات", Icons.Default.Settings, Icons.Outlined.Settings)
                        ).forEachIndexed { index, (label, filledIcon, outlinedIcon) ->
                            val isSelected = selectedScreenIndex == index
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedScreenIndex = index },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) filledIcon else outlinedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Adaptive Navigation Sidebar Drawer (on wider screen widths)
                if (isExpanded) {
                    Column(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                            .testTag("app_nav_sidebar")
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Sidebar Business Identity Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = com.example.R.drawable.img_business_logo),
                                contentDescription = "Business Logo",
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Column(
                                modifier = Modifier.weight(1.0f)
                            ) {
                                Text(
                                    text = "المحاسب الشامل برو",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "مؤسسة أبو أنس وإخوانه",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Custom Styled Sidebar navigation menu list
                        val menuItems = listOf(
                            Triple("لوحة الرئيسية", Icons.Default.Dashboard, Icons.Outlined.Dashboard),
                            Triple("سجل الحسابات", Icons.Default.People, Icons.Outlined.People),
                            Triple("القيود والعمليات", Icons.Default.ReceiptLong, Icons.Outlined.ReceiptLong),
                            Triple("المساعد الذكي AI", Icons.Default.Psychology, Icons.Outlined.Psychology),
                            Triple("إعدادات التقنية", Icons.Default.Settings, Icons.Outlined.Settings)
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            menuItems.forEachIndexed { index, (label, filledIcon, outlinedIcon) ->
                                val isSelected = selectedScreenIndex == index
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f) else Color.Transparent)
                                        .clickable { selectedScreenIndex = index }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) filledIcon else outlinedIcon,
                                        contentDescription = label,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Sidebar Secure Session Footer card element
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = "Security verified status",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    val role by viewModel.currentRole.collectAsState()
                                    val roleName = if (role == "ADMIN") "المدير العام (ADMIN)" else "موظف مبيعات (STAFF)"
                                    Text(
                                        text = roleName,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = "جلسة تشفير ثنائية آمنة",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Fluid, responsive Screen Content Box Container
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (isExpanded) 16.dp else 0.dp)
                            .widthIn(max = 1200.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        when (selectedScreenIndex) {
                            0 -> DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToAccounts = { selectedScreenIndex = 1 },
                                onNavigateToOperations = { selectedScreenIndex = 2 },
                                onSelectAccount = { accId ->
                                    selectedScreenIndex = 1
                                    java.lang.System.setProperty("ACTIVE_ACC_DETAIL", accId.toString())
                                }
                            )
                            1 -> {
                                val activeVal = java.lang.System.getProperty("ACTIVE_ACC_DETAIL")?.toIntOrNull()
                                if (activeVal != null && activeVal > 0) {
                                    java.lang.System.clearProperty("ACTIVE_ACC_DETAIL")
                                }
                                AccountsScreen(viewModel = viewModel, initialSelectedAccountId = activeVal)
                            }
                            2 -> TransactionsScreen(viewModel = viewModel)
                            3 -> AiHelperScreen(viewModel = viewModel)
                            4 -> SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

// --- Lock Screen Overlay System ---
@Composable
fun AppLockOverlay(viewModel: AppViewModel) {
    var codeString by remember { mutableStateOf("") }
    var pinFeedbackError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth().widthIn(max = 400.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Secure lock screen",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(60.dp)
            )

            Text(
                text = "نظام المحاسب الشامل برو مؤمن",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "الرجاء كشف رمز السري PIN أو تفعيل البصمة للدخول للبيانات المالية:",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            // Pin Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                for (i in 1..4) {
                    val active = codeString.length >= i
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) MaterialTheme.colorScheme.primary else Color.LightGray
                            )
                    )
                }
            }

            if (pinFeedbackError) {
                Text(
                    text = "رمز PIN خاطئ! الرجاء إعادة المحاولة.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Custom numerical grid keypad keys
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val gridLayout = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "🔓")
                )

                gridLayout.forEach { rowKeys ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowKeys.forEach { key ->
                            Button(
                                onClick = {
                                    pinFeedbackError = false
                                    when (key) {
                                        "C" -> {
                                            if (codeString.isNotEmpty()) {
                                                codeString = codeString.dropLast(1)
                                            }
                                        }
                                        "🔓" -> {
                                            // Bypass mock biometrics
                                            if (viewModel.submitPin("1234") || viewModel.submitPin(viewModel.userPin.value)) {
                                                // Unlocked via biometric
                                            } else {
                                                pinFeedbackError = true
                                            }
                                        }
                                        else -> {
                                            if (codeString.length < 4) {
                                                codeString += key
                                                if (codeString.length == 4) {
                                                    val success = viewModel.submitPin(codeString)
                                                    if (!success) {
                                                        codeString = ""
                                                        pinFeedbackError = true
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when (key) {
                                        "C" -> MaterialTheme.colorScheme.errorContainer
                                        "🔓" -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.primaryContainer
                                    },
                                    contentColor = Color.Black
                                ),
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                if (key == "🔓") {
                                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = "Biometric bypass", tint = Color.Black)
                                } else {
                                    Text(text = key, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
