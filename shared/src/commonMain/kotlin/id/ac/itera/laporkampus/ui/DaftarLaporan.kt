package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan

fun buat200Laporan(): List<Laporan> {
    val hasil = mutableListOf<Laporan>()
    // Memakai fungsi ulangi (Soal 4) untuk membuat 200 data contoh
    ulangi(200) { i ->
        val status = when (i % 3) {
            0 -> StatusLaporan.Selesai("Selesai ditangani #$i")
            1 -> StatusLaporan.Baru
            else -> StatusLaporan.Diproses("Petugas #$i")
        }
        hasil.add(
            Laporan(
                id = i,
                judul = "Laporan Kerusakan #$i",
                lokasi = "GKU ${(i % 3) + 1} R${100 + i}",
                deskripsi = "Deskripsi laporan nomor $i",
                status = status
            )
        )
    }
    return hasil
}

@Composable
fun LayarUtama(
    semua: List<Laporan>,
    onPilihLaporan: (Int) -> Unit = {}
) {
    var pakaiLazy by remember { mutableStateOf(true) }
    var infoKlik by remember { mutableStateOf("Ketuk kartu untuk melihat aksi onKlik") }

    // Soal 2: Hanya laporan yang belum Selesai, terbaru di atas (id terbesar dulu)
    val aktifTerbaru = remember(semua) {
        semua
            .filter { it.status !is StatusLaporan.Selesai }
            .sortedByDescending { it.id }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("LaporKampus", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("${aktifTerbaru.size} laporan belum selesai (dari ${semua.size} total)", color = Color.Gray)
        Text(infoKlik, color = Color(0xFF1E56A0))

        // Contoh 3 cara pemakaian KartuLaporan (Soal 1)
        val contohPertama = aktifTerbaru.firstOrNull()
        if (contohPertama != null) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KartuLaporan(contohPertama)                                             // Cara 1: default
                KartuLaporan(contohPertama, ringkas = true)                             // Cara 2: ringkas
                KartuLaporan(contohPertama, onKlik = { infoKlik = "Diklik: #${contohPertama.id}" }) // Cara 3: onKlik
            }
        }

        // Toggle bandingkan LazyColumn vs Column + forEach pada 200 laporan (Soal 3)
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { pakaiLazy = true }) { Text("LazyColumn") }
            Button(onClick = { pakaiLazy = false }) { Text("Column + forEach") }
        }

        if (pakaiLazy) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(aktifTerbaru, key = { it.id }) { laporan ->
                    KartuLaporan(
                        laporan = laporan,
                        onKlik = {
                            infoKlik = "Memilih laporan #${laporan.id}: ${laporan.judul}"
                            onPilihLaporan(laporan.id)
                        }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                aktifTerbaru.forEach { laporan ->
                    KartuLaporan(
                        laporan = laporan,
                        onKlik = {
                            infoKlik = "Memilih laporan #${laporan.id}: ${laporan.judul}"
                            onPilihLaporan(laporan.id)
                        }
                    )
                }
            }
        }
    }
}