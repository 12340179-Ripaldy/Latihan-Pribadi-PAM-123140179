package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.ai.AsistenGagal
import id.ac.itera.laporkampus.ai.AsistenPalsu
import id.ac.itera.laporkampus.ai.GEDUNG
import id.ac.itera.laporkampus.ai.KATEGORI
import id.ac.itera.laporkampus.ai.SKEMA_SARAN
import id.ac.itera.laporkampus.ai.SaranLaporan
import id.ac.itera.laporkampus.ai.susunPrompt
import id.ac.itera.laporkampus.ui.AsistenUiState
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AiP9Test {

    @Test
    fun susunPromptMemuatEmpatBagianDanInputDiAkhir() {
        val deskripsi = "AC di GKU 1 R201 netes terus ke meja dosen"
        val prompt = susunPrompt(deskripsi)

        assertTrue(prompt.contains("admin fasilitas kampus ITERA"))
        GEDUNG.forEach { assertTrue(prompt.contains(it)) }
        KATEGORI.forEach { assertTrue(prompt.contains(it)) }
        assertTrue(prompt.contains("JSON sesuai skema"))
        assertTrue(prompt.contains("Contoh:"))
        assertTrue(prompt.endsWith("Deskripsi pelapor: $deskripsi"))
    }

    @Test
    fun skemaDanSaranLaporanTerserialisasiDenganBenar() {
        val json = Json { ignoreUnknownKeys = true }
        val skemaJson = json.encodeToString(SKEMA_SARAN)
        assertTrue(skemaJson.contains("\"type\":\"OBJECT\""))
        assertTrue(skemaJson.contains("\"kategori\""))
        assertTrue(skemaJson.contains("\"urgensi\""))

        val hasil = json.decodeFromString<SaranLaporan>(
            """{"kategori":"AC","gedung":"GKU 1","urgensi":"Tinggi","alasan":"Lantai licin membahayakan"}"""
        )
        assertEquals("AC", hasil.kategori)
        assertEquals("GKU 1", hasil.gedung)
        assertEquals("Tinggi", hasil.urgensi)
    }

    @Test
    fun asistenPalsuDanAsistenGagalMenghasilkanResultSesuaiKontrak() {
        runBlocking {
            val palsu = AsistenPalsu(jedaMs = 0L)
            val sukses = palsu.sarankan("AC di GKU 1 netes bikin lantai licin")
            assertTrue(sukses.isSuccess)
            assertEquals("AC", sukses.getOrThrow().kategori)
            assertEquals("Tinggi", sukses.getOrThrow().urgensi)

            val gagal = AsistenGagal("Kuota habis")
            val hasilGagal = gagal.sarankan("Lampu rusak")
            assertTrue(hasilGagal.isFailure)
            val stateGagal: AsistenUiState = hasilGagal.fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal("Saran AI belum bisa dibuat.") },
            )
            assertIs<AsistenUiState.Gagal>(stateGagal)
        }
    }
}
