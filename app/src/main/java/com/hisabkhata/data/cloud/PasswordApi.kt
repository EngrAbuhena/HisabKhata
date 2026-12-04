package com.hisabkhata.data.cloud

import com.hisabkhata.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*

object PasswordApi {
    suspend fun call(token: String, action: String, fields: Map<String, String> = emptyMap()): JsonObject = withContext(Dispatchers.IO) {
        val conn = java.net.URL("${BuildConfig.SUPABASE_URL}/functions/v1/account-password")
            .openConnection() as java.net.HttpURLConnection
        try {
            conn.requestMethod = "POST"
            conn.connectTimeout = 15000
            conn.readTimeout = 20000
            conn.doOutput = true
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            conn.setRequestProperty("Authorization", "Bearer $token")
            val body = buildJsonObject {
                put("action", JsonPrimitive(action))
                fields.forEach { (k, v) -> put(k, JsonPrimitive(v)) }
            }
            conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val text = (if (code in 200..299) conn.inputStream else conn.errorStream)?.bufferedReader()?.use { it.readText() }
            val result = text?.let { Json.parseToJsonElement(it).jsonObject }
            check(code in 200..299) { result?.get("error")?.jsonPrimitive?.content ?: "Account request failed ($code)" }
            result ?: error("Empty account response")
        } finally { conn.disconnect() }
    }
}
