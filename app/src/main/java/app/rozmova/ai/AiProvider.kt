package app.rozmova.ai

/**
 * Supported AI providers. Defaults can be overridden per provider in settings,
 * and "Load models" asks the provider for its current list, so the app keeps
 * working when model names change.
 */
enum class AiProvider(
    val id: String,
    val title: String,
    val defaultModel: String,
    val keyHint: String,
    val consoleUrl: String,
) {
    GEMINI("gemini", "Google Gemini", "gemini-3.8-flash", "AIza…", "https://aistudio.google.com/apikey"),
    OPENAI("openai", "OpenAI", "gpt-6-luna", "sk-…", "https://platform.openai.com/api-keys"),
    ANTHROPIC("anthropic", "Anthropic Claude", "claude-haiku-5-5", "sk-ant-…", "https://console.anthropic.com/settings/keys"),
    GROK("xai", "xAI Grok", "grok-4.3", "xai-…", "https://console.x.ai"),
    DEEPSEEK("deepseek", "DeepSeek", "deepseek-flash", "sk-…", "https://platform.deepseek.com/api_keys");

    companion object {
        fun byId(id: String?): AiProvider? = entries.firstOrNull { it.id == id }
    }
}

class AiException(val kind: Kind, message: String) : Exception(message) {
    enum class Kind { NO_KEY, AUTH, RATE_LIMIT, NETWORK, BAD_RESPONSE }
}

/** The minimum every provider has to offer: one prompt in, one JSON text out. */
interface AiClient {
    suspend fun complete(system: String, user: String): String
    suspend fun listModels(): List<String>
}
