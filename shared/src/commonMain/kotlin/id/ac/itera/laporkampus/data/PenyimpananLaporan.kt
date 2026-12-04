package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(
        listOf(
            Laporan(1, "Proyektor mati", "GKU 1 R201", "Tidak menyala"),
            Laporan(2, "AC bocor", "GKU 2 R305", "Menetes", status = StatusLaporan.Diproses("Pak Budi")),
            Laporan(3, "Keran rusak", "Perpustakaan", "Patah", status = StatusLaporan.Selesai("Diganti"))
        )
    )
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun pantau(id: Int): Flow<Laporan?> =
        daftar.map { semua -> semua.find { it.id == id } }

    fun tambah(judul: String, lokasi: String, deskripsi: String) {
        _daftar.update { lama ->
            val idBaru = (lama.maxOfOrNull { it.id } ?: 0) + 1
            listOf(
                Laporan(
                    id = idBaru,
                    judul = judul.trim(),
                    lokasi = lokasi.trim(),
                    deskripsi = deskripsi.trim(),
                    status = StatusLaporan.Baru
                )
            ) + lama
        }
    }

    fun ubahStatus(id: Int, statusBaru: StatusLaporan) {
        _daftar.update { lama ->
            lama.map { item ->
                if (item.id == id) item.copy(status = statusBaru) else item
            }
        }
    }
}
