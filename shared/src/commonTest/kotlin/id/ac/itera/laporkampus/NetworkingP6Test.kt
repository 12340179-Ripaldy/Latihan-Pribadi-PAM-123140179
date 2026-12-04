package id.ac.itera.laporkampus

import id.ac.itera.laporkampus.data.LaporanDto
import id.ac.itera.laporkampus.data.artiStatus
import id.ac.itera.laporkampus.data.keLaporan
import id.ac.itera.laporkampus.data.pesanUntuk
import id.ac.itera.laporkampus.handson.HandsonUiState
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.ui.DaftarUiState
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class NetworkingP6Test {

    @Test
    fun artiStatusMenanganiCabang3xxTermasuk301() {
        assertTrue(artiStatus(200).contains("Berhasil"))
        assertTrue(artiStatus(301).contains("Redirect"))
        assertTrue(artiStatus(404).contains("klien"))
        assertTrue(artiStatus(500).contains("server"))
    }

    @Test
    fun ignoreUnknownKeysMencegahCrashSaatAdaKunciTambahan() {
        val jsonDenganFieldTambahan = """
            {
              "id": 7,
              "judul": "AC mati",
              "lokasi": "GKU 1 R201",
              "status": "Diproses",
              "petugas": "Pak Joko",
              "dibuatPada": "2026-10-05"
            }
        """.trimIndent()

        val error = assertFailsWith<SerializationException> {
            Json.decodeFromString<LaporanDto>(jsonDenganFieldTambahan)
        }
        assertTrue(error.message.orEmpty().contains("dibuatPada"))

        val dto = Json { ignoreUnknownKeys = true }.decodeFromString<LaporanDto>(jsonDenganFieldTambahan)
        val laporan = dto.keLaporan()
        assertEquals(7, laporan.id)
        assertIs<StatusLaporan.Diproses>(laporan.status)
    }

    @Test
    fun pesanUntukDanSealedInterfaceStateBerjalanBenar() {
        assertEquals("Tidak bisa terhubung. Periksa internet.", pesanUntuk(IllegalStateException("offline")))
        val kosong: DaftarUiState = DaftarUiState.Kosong
        assertIs<DaftarUiState.Kosong>(kosong)
        val loading: HandsonUiState = HandsonUiState.Loading
        assertIs<HandsonUiState.Loading>(loading)
    }
}
