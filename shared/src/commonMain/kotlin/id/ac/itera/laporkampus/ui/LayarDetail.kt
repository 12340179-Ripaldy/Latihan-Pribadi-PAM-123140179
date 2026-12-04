package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label

@Composable
fun LayarDetail(
    id: Int,
    kembali: () -> Unit,
    vm: DetailViewModel = viewModel(key = "detail-$id") { DetailViewModel(id) },
) {
    val state by vm.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedButton(onClick = kembali) {
            Text("< Kembali")
        }

        when (val s = state) {
            DetailUiState.Memuat -> {
                CircularProgressIndicator()
                Text("Memuat detail laporan #$id...")
            }

            DetailUiState.TidakDitemukan -> {
                Text(
                    "Laporan #$id tidak ditemukan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                )
                Text("ID laporan tidak tersedia di penyimpanan saat ini.")
            }

            is DetailUiState.Berhasil -> {
                val laporan = s.laporan
                Text(
                    text = "#${laporan.id} ${laporan.judul}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text("Lokasi: ${laporan.lokasi}")
                Text("Deskripsi: ${laporan.deskripsi}")
                Text(
                    text = "Status: ${laporan.status.label()}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { vm.ubahStatus(StatusLaporan.Diproses("Pak Joko")) }) {
                        Text("Tandai Diproses")
                    }
                    OutlinedButton(onClick = { vm.ubahStatus(StatusLaporan.Selesai("Selesai diperbaiki")) }) {
                        Text("Tandai Selesai")
                    }
                }
            }
        }
    }
}
