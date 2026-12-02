package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

data class DetailLaporan(
    val laporan: Laporan,
    val riwayat: List<String>
)

suspend fun ambilLaporan(id: Int): Laporan {
    delay(1000)
    return Laporan(
        id = id,
        judul = "Proyektor mati",
        lokasi = "GKU 1 R201",
        deskripsi = "Proyektor tidak menyala saat disambungkan HDMI"
    )
}

suspend fun ambilRiwayat(id: Int): List<String> {
    delay(1500) // diubah dari 800 menjadi 1500 untuk percobaan Soal 1
    return listOf("Laporan #$id dibuat", "Menunggu verifikasi petugas")
}

suspend fun ambilRiwayat800(id: Int): List<String> {
    delay(800) // untuk demonstrasi pola async {}.await() satu baris (Soal 2)
    return listOf("Laporan #$id dibuat", "Menunggu verifikasi petugas")
}

suspend fun muatDetail(id: Int): DetailLaporan = withContext(Dispatchers.IO) {
    coroutineScope {
        val dLaporan = async { ambilLaporan(id) }
        val dRiwayat = async { ambilRiwayat(id) }
        DetailLaporan(dLaporan.await(), dRiwayat.await())
    }
}