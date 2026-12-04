package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DaftarScreen(
    vm: DaftarViewModel = koinViewModel(),
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
) {
    val state by vm.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(onClick = bukaForm) {
                Text("+ Buat Laporan")
            }
            OutlinedButton(onClick = { vm.muat() }) {
                Text("Segarkan")
            }
        }

        when (val s = state) {
            DaftarUiState.Memuat -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator()
                        Text("Memuat laporan...")
                    }
                }
            }

            DaftarUiState.Kosong -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Belum ada laporan.", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = bukaForm) {
                            Text("Buat Laporan Pertama")
                        }
                    }
                }
            }

            is DaftarUiState.Berhasil -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    s.pesanOffline?.let { pesan ->
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Mode offline: $pesan Data tersimpan tetap ditampilkan.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(onClick = { vm.muat() }) {
                                Text("Coba lagi")
                            }
                        }
                    }
                    LayarUtama(
                        semua = s.laporan,
                        onPilihLaporan = bukaDetail,
                    )
                }
            }

            is DaftarUiState.Gagal -> {
                PesanGagal(pesan = s.pesan, onCobaLagi = vm::muat)
            }
        }
    }
}

@Composable
fun PesanGagal(
    pesan: String,
    onCobaLagi: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(pesan, color = MaterialTheme.colorScheme.error)
            Button(onClick = onCobaLagi) {
                Text("Coba lagi")
            }
        }
    }
}
