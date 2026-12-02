package id.ac.itera.laporkampus

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import id.ac.itera.laporkampus.data.PenyimpananLaporan
import id.ac.itera.laporkampus.ui.FormLaporanScreen
import id.ac.itera.laporkampus.ui.LayarUtama

@Composable
@Preview
fun App() {
    MaterialTheme {
        var tampilForm by remember { mutableStateOf(false) }
        val daftar by PenyimpananLaporan.daftar.collectAsState()

        if (tampilForm) {
            FormLaporanScreen(onKembali = { tampilForm = false })
        } else {
            Column {
                Button(
                    onClick = { tampilForm = true },
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp)
                ) {
                    Text("+ Buat Laporan")
                }
                LayarUtama(semua = daftar)
            }
        }
    }
}