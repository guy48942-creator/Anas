package com.example.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiApiClient {
    private const val MODEL_NAME = "gemini-3.1-pro-preview"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    private val client = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeFinancials(
        accountsDataJson: String,
        transactionsDataJson: String,
        userMessage: String = ""
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "خطأ: لم يتم ضبط مفتاح Gemini API. يرجى إضافته في لوحة أسرار AI Studio (Secrets Panel) لتفعيل الذكاء الاصطناعي."
        }

        val systemPrompt = """
            أنت خبير مالي ومحاسبي متميز مدمج في نظام "المحاسب الشامل برو".
            مهمتك هي تحليل البيانات المالية المقدمة (حسابات وعمليات قيود البائع) وتقديم:
            1. تحليل فوري وموجز للوضع المالي الحالي (الديون، الأرصدة، السيولة).
            2. كشف العملاء الأكثر خطورة في تجاوز الحد الائتماني والعملاء الملتزمين.
            3. توصيات ذكية للغاية وسريعة لزيادة المبيعات وتحسين سداد الديون.
            
            سيكون هناك بيانات بصيغة JSON تفصيلية للحسابات والعمليات الحالية.
            يجب أن تكون إجابتك باللغة العربية المحاسبية الفخمة، واضحة، ومنظمة في نقاط مباشرة.
            تجنب الكلمات الإنشائية الطويلة، واهتم بالأرقام والتحليل الاستراتيجي.
        """.trimIndent()

        val fullPrompt = """
            البيانات المستردة من قاعدة البيانات المحلية:
            
            الحسابات (Accounts):
            $accountsDataJson
            
            العمليات (Transactions):
            $transactionsDataJson
            
            سؤال واستفسار المستخدم (إن وُجد):
            $userMessage
            
            الرجاء تقديم تحليل مالي احترافي وتوصيات عملية بناءً على هذه البيانات.
        """.trimIndent()

        try {
            // Build Request Body using native org.json
            val contentsArray = JSONArray().apply {
                // System message (can be treated as first element or systems instructions)
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "$systemPrompt\n\n$fullPrompt")
                        })
                    })
                })
            }

            // Configuration
            val generationConfig = JSONObject().apply {
                put("thinkingConfig", JSONObject().apply {
                    put("thinkingLevel", "HIGH") // Set thinkingLevel to HIGH
                })
                // No maxOutputTokens is set as mandated
            }

            val requestBodyJson = JSONObject().apply {
                put("contents", contentsArray)
                put("generationConfig", generationConfig)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = requestBodyJson.toString().toRequestBody(mediaType)

            val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext "خطأ في الاستجابة من الخادم (رموز الحالة ${response.code}): ${response.body?.string()}"
            }

            val responseBodyString = response.body?.string() ?: return@withContext "خطأ: استجابة فارغة من خادم الذكاء الاصطناعي."
            val jsonResponse = JSONObject(responseBodyString)
            
            // Extract response from candidate text
            val candidates = jsonResponse.optJSONArray("candidates")
            if (candidates == null || candidates.length() == 0) {
                return@withContext "لا توجد ترشيحات إجابة صادرة من النموذج. يرجى التحقق من مفتاح الحماية."
            }
            
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.optJSONObject("content")
            if (content == null) {
                return@withContext "استجابة فارغة المحتوى."
            }
            
            val parts = content.optJSONArray("parts")
            if (parts == null || parts.length() == 0) {
                return@withContext "الاستجابة لا تحتوى على أجزاء نصية."
            }

            // In model with thinking high, some parts might be thought or we accumulate all text parts
            val textBuilder = StringBuilder()
            for (i in 0 until parts.length()) {
                val part = parts.getJSONObject(i)
                val text = part.optString("text")
                if (text.isNotEmpty()) {
                    textBuilder.append(text)
                }
            }

            val result = textBuilder.toString()
            if (result.isEmpty()) "لم يتم العثور على أي نص في الإجابة." else result

        } catch (e: Exception) {
            "فشل في الاتصال بمستشار الذكاء الاصطناعي: ${e.message}"
        }
    }
}
