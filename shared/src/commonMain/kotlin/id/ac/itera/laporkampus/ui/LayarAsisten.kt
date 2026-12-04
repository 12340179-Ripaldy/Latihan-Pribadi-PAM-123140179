package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.ai.SaranLaporan
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LayarAsisten(
    vm: AsistenViewModel = koinViewModel(),
    onPakaiSaran: (SaranLaporan, String) -> Unit = { _, _ -> },
) {
    val state by vm.ui.collectAsState()
    var deskripsi by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Asisten Laporan AI", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Tulis deskripsi kerusakan saja (jangan sertakan NIM, nomor HP, atau data pribadi).",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
        )

        OutlinedTextField(
            value = deskripsi,
            onValueChange = { deskripsi = it },
            label = { Text("Deskripsi kerusakan") },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { vm.minta(deskripsi) },
            enabled = state !is AsistenUiState.Memuat && deskripsi.isNotBlank(),
        ) {
            Text(if (state is AsistenUiState.Memuat) "Meminta saran..." else "Minta saran")
        }

        when (val s = state) {
            AsistenUiState.Kosong -> {
                Text("Belum ada saran. Tekan Minta saran untuk mendapatkan rekomendasi kategori, gedung, dan urgensi.")
            }

            AsistenUiState.Memuat -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator()
                    Text("Menyusun saran dari AI...")
                }
            }

            is AsistenUiState.Saran -> {
                KartuSaran(
                    saran = s.isi,
                    onPakai = { terkoreksi -> onPakaiSaran(terkoreksi, deskripsi) },
                    onAbaikan = vm::abaikan,
                )
            }

            is AsistenUiState.Gagal -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.pesan, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = { vm.minta(deskripsi) }) {
                        Text("Coba lagi")
                    }
                }
            }
        }
    }
}

@Composable
fun KartuSaran(
    saran: SaranLaporan,
    onPakai: (SaranLaporan) -> Unit,
    onAbaikan: () -> Unit,
) {
    var kategori by remember(saran) { mutableStateOf(saran.kategori) }
    var gedung by remember(saran) { mutableStateOf(saran.gedung) }
    var urgensi by remember(saran) { mutableStateOf(saran.urgensi) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Saran AI (dapat diubah sebelum dipakai)", style = MaterialTheme.typography.labelLarge)
            OutlinedTextField(
                value = kategori,
                onValueChange = { kategori = it },
                label = { Text("Kategori") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = gedung,
                onValueChange = { gedung = it },
                label = { Text("Gedung") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = urgensi,
                onValueChange = { urgensi = it },
                label = { Text("Urgensi") },
                modifier = Modifier.fillMaxWidth(),
            )
            if (saran.alasan.isNotBlank()) {
                Text("Alasan: ${saran.alasan}", style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAbaikan) {
                    Text("Abaikan")
                }
                Button(
                    onClick = {
                        onPakai(
                            saran.copy(
                                kategori = kategori.trim(),
                                gedung = gedung.trim(),
                                urgensi = urgensi.trim(),
                            )
                        )
                    }
                ) {
                    Text("Pakai")
                }
            }
        }
    }
}
