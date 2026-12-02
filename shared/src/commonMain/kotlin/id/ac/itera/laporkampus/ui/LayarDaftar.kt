package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.itera.laporkampus.model.Laporan

@Composable
fun LayarDaftar(semua: List<Laporan>) {
    var mode by remember { mutableStateOf("spacedBy") }
    val arrangement = when (mode) {
        "SpaceBetween" -> Arrangement.SpaceBetween
        "Center" -> Arrangement.Center
        else -> Arrangement.spacedBy(12.dp)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Tombol cepat untuk melihat dan screenshot 3 jenis arrangement sekaligus!
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { mode = "spacedBy" }) { Text("spacedBy") }
            Button(onClick = { mode = "SpaceBetween" }) { Text("SpaceBetween") }
            Button(onClick = { mode = "Center" }) { Text("Center") }
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
            verticalArrangement = arrangement
        ) {
            Text("LaporKampus ($mode)", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("${semua.size} laporan aktif", color = Color.Gray)

            semua.take(2).forEach { laporan ->
                Card(elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        FotoLaporan(laporan)
                        Text(laporan.judul, fontWeight = FontWeight.Bold)
                        BarisLokasi(lokasi = laporan.lokasi, waktu = "08.10")
                    }
                }
            }

            DemoUrutanModifier()
        }
    }
}