package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AiHelperScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiResponse by viewModel.aiResponse.collectAsState()

    var userCustomMessage by remember { mutableStateOf("") }

    // Fast audit queries shortcut helpers
    val quickPrompts = listOf(
        "قدّم لي تحليلاً شاملاً لحالة ديون العملاء والمخاطر ⚠️",
        "اقترح عليّ خطة سداد استراتيجية لتحسين السيولة النقدية 💵",
        "احسب لي جرد دائنية الموردين الإجمالية وخطط السداد المقترحة 📦",
        "أعطني ملخصاً محاسبياً للوضع المالي العام للمنشأة حالياً 📊"
    )

    Scaffold(
        modifier = Modifier.fillMaxSize().testTag("ai_helper_screen"),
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
                        text = "مستشار المحاسب برو (الذكاء الاصطناعي)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "AI thinking",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "تحليلات تنبؤية وتفكير عميق (Gemini 3.1 Pro Thinking HIGH)",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(14.dp)
        ) {
            
            // --- TOP INTRO PANEL ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "يقوم الذكاء الاصطناعي بفحص حساباتك وعملياتك اليومية آلياً لتقديم توصيات استراتيجية دقيقة وحلول تعسر الديون بالتفكير المتعمق الصارم.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1.0f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // --- INTERACTIVE PROMPT INPUT WORKFLOW ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = userCustomMessage,
                    onValueChange = { userCustomMessage = it },
                    placeholder = { Text("اطرح سؤالاً محاسبياً مخصصاً أو اطلب تحليلاً معيّناً...") },
                    modifier = Modifier.fillMaxWidth().testTag("ai_custom_query_input"),
                    trailingIcon = {
                        if (userCustomMessage.trim().isNotEmpty() && !isAiLoading) {
                            IconButton(onClick = {
                                viewModel.askAiAssistant(userCustomMessage)
                                userCustomMessage = ""
                            }) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                // Prompt Shortcuts (Horizontal scroll)
                Text("تحليلات محاسبية سريعة ومقترحة بكبسة زر:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPrompts.forEach { query ->
                        Button(
                            onClick = {
                                if (!isAiLoading) {
                                    viewModel.askAiAssistant(query)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            enabled = !isAiLoading
                        ) {
                            Text(query, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- OUTPUT RESPONSE CANVAS ---
            Card(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    if (isAiLoading) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(50.dp)
                            )
                            Text(
                                text = "يجري الآن تفكير وتحليل عميق في البيانات المالية... 🧠🌱",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "يتلقى النموذج حساباتك ويراجع السقوف الائتمانية ليصيغ لك أفضل خطة محاسبية.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else if (aiResponse.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ModelTraining,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                modifier = Modifier.size(60.dp)
                            )
                            Text(
                                text = "مستعد لتحليل وضع المنشأة!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Text(
                                text = "اختر أحد الأزرار المقترحة بالأعلى لاستدعاء المستشار المالي الفوري.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        // Response Canvas with details scrolling
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, aiResponse)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة تقرير الذكاء الاصطناعي"))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("مشاركة التوصيات", fontSize = 9.sp, color = Color.Black)
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("مخرجات التفكير المحاسبي المتعمق", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(14.dp))
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))

                            Box(
                                modifier = Modifier
                                    .weight(1.0f)
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = aiResponse,
                                    fontSize = 13.sp,
                                    lineHeight = 22.sp,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth().testTag("ai_response_text_canvas")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
