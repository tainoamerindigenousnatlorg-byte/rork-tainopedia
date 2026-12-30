package app.rork.d609zls1lwp1q8x7tivy3.data

import app.rork.d609zls1lwp1q8x7tivy3.Config
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import kotlinx.serialization.json.add

sealed interface SubmitResult {
    data class Accepted(val reference: String) : SubmitResult

    /** [code] is one of the database's plain answers, or "offline" when no answer arrived. */
    data class Refused(val code: String, val field: String? = null) : SubmitResult
}

data class Contribution(
    val type: SubmissionType,
    val values: Map<String, String>,
    val relatedId: String?,
    val language: String,
    /** Stays the same while the same entry is retried, so a lost answer never stores it twice. */
    val clientKey: String,
)

/** Reaches only the two public database functions. The key it uses is the public one and opens no table. */
class SubmissionService {
    private val client = HttpClient(Android) { install(HttpTimeout) { requestTimeoutMillis = 25_000; connectTimeoutMillis = 15_000; socketTimeoutMillis = 25_000 } }

    /** "open", "testing" or "closed"; null when it cannot be reached. */
    suspend fun mode(): String? = call("intake_mode", JsonObject(emptyMap()))?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }

    /** Call only after the person agreed to share: consent is always sent as given. */
    suspend fun submit(contribution: Contribution): SubmitResult {
        val answer = call("submit_contribution", buildJsonObject { put("payload", contribution.toJson()) }) as? JsonObject ?: return SubmitResult.Refused("offline")
        val reference = answer["reference"]?.jsonPrimitive?.contentOrNull
        if (answer["ok"]?.jsonPrimitive?.booleanOrNull == true && reference != null) return SubmitResult.Accepted(reference)
        return SubmitResult.Refused(answer["code"]?.jsonPrimitive?.contentOrNull ?: "server", answer["field"]?.jsonPrimitive?.contentOrNull)
    }

    private suspend fun call(function: String, body: JsonObject): JsonElement? = try {
        val response = client.post("${Config.EXPO_PUBLIC_SUPABASE_URL}/rest/v1/rpc/$function") {
            header("apikey", Config.EXPO_PUBLIC_SUPABASE_ANON_KEY)
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }
        if (response.status.isSuccess()) Json.parseToJsonElement(response.bodyAsText()) else null
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }
}

private fun Contribution.toJson(): JsonObject = buildJsonObject {
    put("category", type.code)
    put("client_key", clientKey)
    put("language", language)
    put("consent", true)
    relatedId?.let { put("related_id", it) }
    val filled = type.fields.mapNotNull { field -> values[field.key]?.trim()?.takeIf { it.isNotEmpty() }?.let { field to it } }
    filled.filter { !it.first.isDetail }.forEach { (field, value) ->
        when (field.input) {
            FieldInput.LINKS -> putJsonArray(field.key) { value.asLinks().forEach { add(it) } }
            FieldInput.LINK -> put(field.key, value.asLink())
            else -> put(field.key, value)
        }
    }
    putJsonObject("details") { filled.filter { it.first.isDetail }.forEach { (field, value) -> put(field.key, value) } }
}
