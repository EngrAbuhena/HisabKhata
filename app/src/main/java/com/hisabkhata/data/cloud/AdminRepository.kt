package com.hisabkhata.data.cloud

import com.hisabkhata.BuildConfig
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

data class AdminProfile(
    val userId: String,
    val displayName: String,
    val role: String,
    val status: String,
    val createdAt: String
)

data class AdminPublicNote(
    val id: String,
    val title: String,
    val body: String,
    val authorDisplayName: String?,
    val updatedAt: String
)

data class AdminEvent(
    val id: String,
    val action: String,
    val createdAt: String
)

@Singleton
class AdminRepository @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth,
    private val session: CloudSession
) {
    suspend fun fetchMyRole(): String? {
        val uid = session.currentUserId() ?: return null
        return runCatching {
            postgrest["profiles"]
                .select(Columns.list("role")) {
                    filter { eq("user_id", uid) }
                }
                .decodeList<JsonObject>()
                .firstOrNull()
                ?.str("role")
        }.getOrNull()
    }

    suspend fun fetchProfiles(): List<AdminProfile> =
        postgrest["profiles"]
            .select(Columns.list("user_id", "display_name", "role", "status", "created_at")) {
                order("created_at", Order.DESCENDING)
            }
            .decodeList<JsonObject>()
            .mapNotNull { row ->
                val uid = row.str("user_id") ?: return@mapNotNull null
                AdminProfile(
                    userId = uid,
                    displayName = row.str("display_name")?.takeIf { it.isNotBlank() } ?: uid.take(8),
                    role = row.str("role") ?: "user",
                    status = row.str("status") ?: "active",
                    createdAt = row.str("created_at") ?: ""
                )
            }

    suspend fun setUserStatus(userId: String, active: Boolean) {
        val body = buildJsonObject {
            put("status", JsonPrimitive(if (active) "active" else "disabled"))
        }
        postgrest["profiles"].update(body) {
            filter { eq("user_id", userId) }
        }
    }

    suspend fun setUserRole(userId: String, role: String) {
        val body = buildJsonObject {
            put("role", JsonPrimitive(role))
        }
        postgrest["profiles"].update(body) {
            filter { eq("user_id", userId) }
        }
    }

    suspend fun fetchPublicNotes(): List<AdminPublicNote> =
        postgrest["notes_feed"]
            .select(Columns.list("id", "title", "body", "is_public", "author_display_name", "updated_at")) {
                filter { eq("is_public", true) }
                order("updated_at", Order.DESCENDING)
            }
            .decodeList<JsonObject>()
            .mapNotNull { row ->
                val id = row.str("id") ?: return@mapNotNull null
                AdminPublicNote(
                    id = id,
                    title = row.str("title") ?: "",
                    body = row.str("body") ?: "",
                    authorDisplayName = row.str("author_display_name"),
                    updatedAt = row.str("updated_at") ?: ""
                )
            }

    suspend fun fetchAccountEvents(): List<AdminEvent> =
        runCatching {
            postgrest["account_events"]
                .select(Columns.list("id", "action", "created_at")) {
                    order("created_at", Order.DESCENDING)
                    limit(50)
                }
                .decodeList<JsonObject>()
                .mapNotNull { row ->
                    val id = row.str("id") ?: return@mapNotNull null
                    AdminEvent(
                        id = id,
                        action = row.str("action") ?: "",
                        createdAt = row.str("created_at") ?: ""
                    )
                }
        }.getOrDefault(emptyList())

    suspend fun createUser(email: String, password: String, displayName: String, role: String) {
        val token = auth.currentAccessTokenOrNull() ?: error("Not signed in")
        withContext(Dispatchers.IO) {
            val url = java.net.URL("${BuildConfig.SUPABASE_URL}/functions/v1/quick-handler")
            val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                setRequestProperty("Authorization", "Bearer $token")
            }
            val payload = buildJsonObject {
                put("email", JsonPrimitive(email.trim()))
                put("password", JsonPrimitive(password))
                put("display_name", JsonPrimitive(displayName.trim()))
                put("role", JsonPrimitive(role))
            }.toString()
            conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            if (code !in 200..299) {
                val errBody = runCatching { conn.errorStream?.bufferedReader()?.readText() }.getOrNull()
                error(errBody?.takeIf { it.isNotBlank() } ?: "Create user failed (HTTP $code)")
            }
        }
    }

    private fun JsonObject.str(key: String): String? =
        get(key)?.let { if (it is JsonNull) null else runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }
}
