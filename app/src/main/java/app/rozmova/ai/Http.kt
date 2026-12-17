package app.rozmova.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Tiny JSON-over-HTTPS helper. HttpURLConnection keeps the APK free of an HTTP library. */
internal object Http {

    private const val TIMEOUT_MS = 30_000
    private val retryDelays = longArrayOf(1_000, 2_500)

    suspend fun post(url: String, headers: Map<String, String>, body: String): String =
        request("POST", url, headers, body)

    suspend fun get(url: String, headers: Map<String, String>): String =
        request("GET", url, headers, null)

    private suspend fun request(method: String, url: String, headers: Map<String, String>, body: String?): String {
        var attempt = 0
        while (true) {
            try {
                return withContext(Dispatchers.IO) { once(method, url, headers, body) }
            } catch (e: AiException) {
                val retryable = e.kind == AiException.Kind.RATE_LIMIT || e.kind == AiException.Kind.NETWORK
                if (!retryable || attempt >= retryDelays.size) throw e
                delay(retryDelays[attempt++])
            }
        }
    }

    private fun once(method: String, url: String, headers: Map<String, String>, body: String?): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        try {
            body?.let { connection.outputStream.use { out -> out.write(it.encodeToByteArray()) } }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            return when {
                code in 200..299 -> text
                code == 401 || code == 403 -> throw AiException(AiException.Kind.AUTH, "HTTP $code: ${text.take(200)}")
                code == 429 || code >= 500 -> throw AiException(AiException.Kind.RATE_LIMIT, "HTTP $code: ${text.take(200)}")
                else -> throw AiException(AiException.Kind.BAD_RESPONSE, "HTTP $code: ${text.take(300)}")
            }
        } catch (e: IOException) {
            throw AiException(AiException.Kind.NETWORK, e.message ?: "network error")
        } finally {
            connection.disconnect()
        }
    }
}
