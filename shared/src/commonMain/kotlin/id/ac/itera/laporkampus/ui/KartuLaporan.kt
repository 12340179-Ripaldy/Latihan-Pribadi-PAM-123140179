package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan

@Composable
fun KartuLaporan(
    laporan: Laporan,
    ringkas: Boolean = false,
    catatan: String? = null,
    onKlik: () -> Unit = {}
) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onKlik() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (ringkas) 10.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("#${laporan.id} ${laporan.judul}", fontWeight = FontWeight.Bold)
                if (!ringkas) {
                    Text(laporan.lokasi, color = Color.Gray)
                    if (!catatan.isNullOrBlank()) {
                        Text(catatan, color = Color.DarkGray)
                    }
                }
            }
            LabelStatus(laporan.status)
        }
    }
}

// Soal 4: Fungsi ulangi versi sendiri yang menerima lambda (Int) -> Unit
fun ulangi(kali: Int, aksi: (Int) -> Unit) {
    for (i in 1..kali) {
        aksi(i)
    }
}
