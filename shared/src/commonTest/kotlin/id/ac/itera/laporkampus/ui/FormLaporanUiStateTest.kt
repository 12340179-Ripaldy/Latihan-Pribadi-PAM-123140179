package id.ac.itera.laporkampus.ui

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FormLaporanUiStateTest {

    @Test
    fun formKosongTidakBisaDikirim() {
        val state = FormLaporanUiState()
        val hasil = state.bisaKirim
        assertFalse(hasil)
    }

    @Test
    fun judulDanLokasiTerisiBisaDikirim() {
        val state = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 1 R201")
        val hasil = state.bisaKirim
        assertTrue(hasil)
    }

    @Test
    fun judulHanyaSpasiTidakBisaDikirim() {
        val state = FormLaporanUiState(judul = "   ", lokasi = "GKU 1 R201")
        val hasil = state.bisaKirim
        assertFalse(hasil)
    }

    @Test
    fun sedangMengirimTidakBisaLagi() {
        val state = FormLaporanUiState(
            judul = "AC mati",
            lokasi = "GKU 1 R201",
            sedangMengirim = true,
        )
        val hasil = state.bisaKirim
        assertFalse(hasil)
    }

    @Test
    fun judulKurangDariTigaHurufMenampilkanErrorDanTidakBisaDikirim() {
        val state = FormLaporanUiState(judul = "AC", lokasi = "GKU 1 R201")
        assertNotNull(state.errorJudul)
        assertFalse(state.bisaKirim)
    }
}
