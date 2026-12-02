package id.ac.itera.laporkampus


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import id.ac.itera.laporkampus.ui.LayarUtama
import id.ac.itera.laporkampus.ui.buat200Laporan
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.ui.LayarDaftar
@Composable
@Preview
fun App() {
    MaterialTheme {
        val semua200 = remember { buat200Laporan() }
        LayarUtama(semua = semua200)
    }
}