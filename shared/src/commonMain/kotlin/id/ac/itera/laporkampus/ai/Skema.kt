package id.ac.itera.laporkampus.ai

import kotlinx.serialization.Serializable

@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null,
)

val SKEMA_SARAN = Skema(
    type = "OBJECT",
    properties = mapOf(
        "kategori" to Skema(type = "STRING", enum = KATEGORI),
        "gedung" to Skema(type = "STRING", enum = GEDUNG),
        "urgensi" to Skema(type = "STRING", enum = URGENSI),
        "alasan" to Skema(type = "STRING"),
    ),
    required = listOf("kategori", "gedung", "urgensi"),
)
