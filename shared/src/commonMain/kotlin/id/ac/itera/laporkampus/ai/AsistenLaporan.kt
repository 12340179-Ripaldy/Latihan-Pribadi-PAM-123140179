package id.ac.itera.laporkampus.ai

import kotlinx.coroutines.delay

interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

class AsistenPalsu(
    private val jedaMs: Long = 300L,
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> = runCatching {
        if (jedaMs > 0L) delay(jedaMs)
        val teks = isi.lowercase()
        val kategori = when {
            "ac" in teks || "dingin" in teks -> "AC"
            "lampu" in teks || "stopkontak" in teks || "listrik" in teks -> "Listrik"
            "keran" in teks || "air" in teks || "wastafel" in teks -> "Air"
            "sampah" in teks || "kotor" in teks -> "Kebersihan"
            "kursi" in teks || "plafon" in teks || "pintu" in teks -> "Bangunan"
            else -> "Lainnya"
        }
        val gedung = GEDUNG.firstOrNull { it.lowercase() in teks } ?: "GKU 1"
        val urgensi = when {
            "gosong" in teks || "licin" in teks || "bahaya" in teks -> "Tinggi"
            "bocor" in teks || "mati" in teks -> "Sedang"
            else -> "Rendah"
        }
        SaranLaporan(
            kategori = kategori,
            gedung = gedung,
            urgensi = urgensi,
            alasan = "Saran simulasi berdasarkan kata kunci deskripsi.",
        )
    }
}

class AsistenGagal(
    private val pesan: String = "Layanan AI sedang tidak tersedia",
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> =
        Result.failure(IllegalStateException(pesan))
}
