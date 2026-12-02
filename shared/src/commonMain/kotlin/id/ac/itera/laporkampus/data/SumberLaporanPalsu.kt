package id.ac.itera.laporkampus.data

import id.ac.itera.laporkampus.model.Laporan
import id.ac.itera.laporkampus.model.StatusLaporan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

object SumberLaporanPalsu {

    fun pantauStatus(id: Int): Flow<StatusLaporan> = flow {
        emit(StatusLaporan.Baru)
        delay(500)
        emit(StatusLaporan.Diproses("Pak Budi (Laporan #$id)"))
        delay(500)
        emit(StatusLaporan.Selesai("Proyektor sudah diperbaiki"))
    }

    fun pantau(id: Int): Flow<Laporan> = flow {
        val awal = Laporan(
            id = id,
            judul = "Proyektor mati",
            lokasi = "GKU 1 R201",
            deskripsi = "Proyektor tidak menyala saat disambungkan HDMI",
            status = StatusLaporan.Baru
        )
        emit(awal)
        delay(500)
        emit(awal.copy(status = StatusLaporan.Diproses("Pak Budi")))
        delay(500)
        emit(awal.copy(status = StatusLaporan.Selesai("Kabel HDMI sudah diganti")))
    }
}