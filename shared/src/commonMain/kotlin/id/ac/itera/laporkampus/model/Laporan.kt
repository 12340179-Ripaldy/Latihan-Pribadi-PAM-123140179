package id.ac.itera.laporkampus.model

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val deskripsi: String,
    val urlFoto: String? = null,
    val status: StatusLaporan = StatusLaporan.Baru
)

fun Laporan.ringkas(): String =
    "#$id $judul ($lokasi) - ${status.label()}"

fun Laporan.adaFoto(): Boolean = !urlFoto.isNullOrBlank()