package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FormLaporanScreen(
    vm: FormLaporanViewModel = viewModel { FormLaporanViewModel() },
    onKembali: () -> Unit = {},
    selesai: () -> Unit = onKembali,
) {
    val state by vm.uiState.collectAsState()

    LaunchedEffect(state.pesan) {
        if (state.pesan == "Laporan terkirim") {
            selesai()
        }
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Laporan Baru", style = MaterialTheme.typography.headlineSmall)

        if (state.adaDraf) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Draf tersimpan otomatis",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(onClick = vm::hapusDraf) {
                    Text("Hapus draf")
                }
            }
        }

        KolomTeks("Judul", state.judul, vm::ubahJudul)
        state.errorJudul?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        KolomTeks("Lokasi", state.lokasi, vm::ubahLokasi)
        KolomTeks("Deskripsi", state.deskripsi, vm::ubahDeskripsi)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onKembali) {
                Text("Kembali")
            }
            Button(
                onClick = { vm.kirim() },
                enabled = state.bisaKirim,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.sedangMengirim) "Mengirim..." else "Kirim")
            }
        }

        state.pesan?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
    }
}
