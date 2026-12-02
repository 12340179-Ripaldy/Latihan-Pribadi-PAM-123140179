package id.ac.itera.laporkampus.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import id.ac.itera.laporkampus.model.label

@Composable
fun LabelStatus(status: StatusLaporan) {
    val warnaLatar = when (status) {
        StatusLaporan.Baru -> Color(0xFFF6EDCF)
        is StatusLaporan.Diproses -> Color(0xFFD6E4FF)
        is StatusLaporan.Selesai -> Color(0xFFD8F3DC)
        is StatusLaporan.Ditolak -> Color(0xFFFFD6D6)
    }
    Text(
        text = status.label(),
        modifier = Modifier
            .padding(8.dp)
            .background(warnaLatar, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

@Composable
fun FotoAtauKosong(urlFoto: String?) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (urlFoto.isNullOrBlank()) "Belum ada foto" else "Foto: $urlFoto",
            color = Color.DarkGray
        )
    }
}

@Composable
fun FotoLaporan(laporan: Laporan) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        // Coba tukar 2 baris ini untuk mengamati Soal 3:
        // Jika LabelStatus ditaruh di atas FotoAtauKosong, label akan tertutup kotak abu-abu!
        FotoAtauKosong(laporan.urlFoto)
        LabelStatus(laporan.status)
    }
}

@Composable
fun DemoUrutanModifier() {
    // Pembuktian Soal 4: padding(16.dp) -> background -> padding(8.dp)
    Text(
        text = "Diproses",
        modifier = Modifier
            .padding(16.dp)
            .background(Color(0xFFF6EDCF))
            .padding(8.dp)
    )
}