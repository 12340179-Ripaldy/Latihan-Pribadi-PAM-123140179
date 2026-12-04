package id.ac.itera.laporkampus.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

const val GEMINI_MODEL = "gemini-2.5-flash-lite"
const val URL_GEMINI =
    "https://generativelanguage.googleapis.com/v1beta/models/$GEMINI_MODEL:generateContent"

private val jsonSaran = Json { ignoreUnknownKeys = true }

class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String,
    private val endpoint: String = URL_GEMINI,
) : AsistenLaporan {

    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (kunci.isBlank()) {
            return Result.failure(IllegalStateException("Kunci API Gemini belum dikonfigurasi"))
        }
        return try {
            val response = client.post(endpoint) {
                parameter("key", kunci)
                contentType(ContentType.Application.Json)
                setBody(permintaan(susunPrompt(isi)))
            }
            if (!response.status.isSuccess()) {
                return Result.failure(IllegalStateException("HTTP ${response.status.value}"))
            }
            val jawab: GeminiResponse = response.body()
            val teks = jawab.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: return Result.failure(IllegalStateException("Gemini tidak memberi jawaban"))
            Result.success(jsonSaran.decodeFromString<SaranLaporan>(teks))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun permintaan(prompt: String): GeminiRequest = GeminiRequest(
        contents = listOf(Content(parts = listOf(Part(prompt)))),
        generationConfig = GenerationConfig(
            responseMimeType = "application/json",
            responseSchema = SKEMA_SARAN,
        ),
    )
}
