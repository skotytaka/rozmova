package app.rozmova.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

private val json = Json { ignoreUnknownKeys = true }

private fun parse(text: String): JsonElement =
    runCatching { json.parseToJsonElement(text) }.getOrElse {
        throw AiException(AiException.Kind.BAD_RESPONSE, "Unreadable response")
    }

private fun JsonElement.path(vararg keys: Any): JsonElement? {
    var node: JsonElement? = this
    for (key in keys) {
        node = when (key) {
            is String -> (node as? JsonObject)?.get(key)
            is Int -> (node as? JsonArray)?.getOrNull(key)
            else -> null
        }
    }
    return node
}

private fun JsonElement?.text(): String? = runCatching { this?.jsonPrimitive?.content }.getOrNull()

/** Google Gemini, generateContent API with native JSON output. */
class GeminiClient(private val key: String, private val model: String) : AiClient {
    private val base = "https://generativelanguage.googleapis.com/v1beta"
    private val headers get() = mapOf("x-goog-api-key" to key)

    override suspend fun complete(system: String, user: String): String {
        val body = buildJsonObject {
            putJsonObject("systemInstruction") { putJsonArray("parts") { addJsonObject { put("text", system) } } }
            putJsonArray("contents") {
                addJsonObject {
                    put("role", "user")
                    putJsonArray("parts") { addJsonObject { put("text", user) } }
                }
            }
            putJsonObject("generationConfig") { put("responseMimeType", "application/json") }
        }
        val response = parse(Http.post("$base/models/$model:generateContent", headers, body.toString()))
        return response.path("candidates", 0, "content", "parts", 0, "text").text()
            ?: throw AiException(AiException.Kind.BAD_RESPONSE, "Empty answer")
    }

    override suspend fun listModels(): List<String> {
        val response = parse(Http.get("$base/models?pageSize=200", headers))
        return response.path("models")?.jsonArray.orEmpty()
            .filter { m -> m.path("supportedGenerationMethods")?.jsonArray?.any { it.text() == "generateContent" } == true }
            .mapNotNull { it.path("name").text()?.removePrefix("models/") }
    }
}

/** OpenAI's Chat Completions API. xAI and DeepSeek speak the same dialect. */
class OpenAiCompatibleClient(
    private val baseUrl: String,
    private val key: String,
    private val model: String,
) : AiClient {
    private val headers get() = mapOf("Authorization" to "Bearer $key")

    override suspend fun complete(system: String, user: String): String {
        val body = buildJsonObject {
            put("model", model)
            putJsonArray("messages") {
                addJsonObject { put("role", "system"); put("content", system) }
                addJsonObject { put("role", "user"); put("content", user) }
            }
            putJsonObject("response_format") { put("type", "json_object") }
        }
        val response = parse(Http.post("$baseUrl/chat/completions", headers, body.toString()))
        return response.path("choices", 0, "message", "content").text()
            ?: throw AiException(AiException.Kind.BAD_RESPONSE, "Empty answer")
    }

    override suspend fun listModels(): List<String> {
        val response = parse(Http.get("$baseUrl/models", headers))
        return response.path("data")?.jsonArray.orEmpty().mapNotNull { it.path("id").text() }
    }
}

/** Anthropic Messages API. */
class AnthropicClient(private val key: String, private val model: String) : AiClient {
    private val base = "https://api.anthropic.com/v1"
    private val headers get() = mapOf("x-api-key" to key, "anthropic-version" to "2023-06-01")

    override suspend fun complete(system: String, user: String): String {
        val body = buildJsonObject {
            put("model", model)
            put("max_tokens", 1200)
            put("system", system)
            putJsonArray("messages") {
                addJsonObject { put("role", "user"); put("content", user) }
            }
        }
        val response = parse(Http.post("$base/messages", headers, body.toString()))
        val blocks = response.path("content")?.jsonArray.orEmpty()
        return blocks.firstOrNull { it.path("type").text() == "text" }?.path("text").text()
            ?: throw AiException(AiException.Kind.BAD_RESPONSE, "Empty answer")
    }

    override suspend fun listModels(): List<String> {
        val response = parse(Http.get("$base/models?limit=100", headers))
        return response.path("data")?.jsonArray.orEmpty().mapNotNull { it.path("id").text() }
    }
}

fun AiProvider.client(key: String, model: String): AiClient = when (this) {
    AiProvider.GEMINI -> GeminiClient(key, model)
    AiProvider.OPENAI -> OpenAiCompatibleClient("https://api.openai.com/v1", key, model)
    AiProvider.GROK -> OpenAiCompatibleClient("https://api.x.ai/v1", key, model)
    AiProvider.DEEPSEEK -> OpenAiCompatibleClient("https://api.deepseek.com", key, model)
    AiProvider.ANTHROPIC -> AnthropicClient(key, model)
}

private fun JsonArray?.orEmpty(): List<JsonElement> = this ?: emptyList()
