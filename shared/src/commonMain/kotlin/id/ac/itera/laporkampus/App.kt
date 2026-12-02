package id.ac.itera.laporkampus


import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview


import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.ui.LayarDaftar
@Composable
@Preview
fun App() {
    MaterialTheme {
        val contoh = listOf(
            Laporan(1, "Proyektor mati", "GKU 1 R201", "Tidak menyala"),
            Laporan(2, "AC bocor", "GKU 2 R305", "Menetes", status = StatusLaporan.Diproses("Pak Budi")),
            Laporan(3, "Keran rusak", "Perpustakaan", "Patah", status = StatusLaporan.Selesai("Diganti"))
        )
        LayarDaftar(semua = contoh)
    }
}