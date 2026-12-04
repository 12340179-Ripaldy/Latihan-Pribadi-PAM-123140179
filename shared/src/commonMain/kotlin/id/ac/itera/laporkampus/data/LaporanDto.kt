package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.serialization.Serializable

@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val deskripsi: String = "",
    val status: String = "Baru",
    val petugas: String? = null,
    val catatan: String? = null,
)

@Serializable
data class LaporanBaruDto(
    val judul: String,
    val lokasi: String,
    val deskripsi: String = "",
)

fun LaporanDto.keLaporan(): Laporan = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    deskripsi = deskripsi,
    urlFoto = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    },
)
